package org.acme.infra;

import jakarta.ws.rs.container.ContainerRequestContext;
import jakarta.ws.rs.container.ContainerRequestFilter;
import jakarta.ws.rs.container.ContainerResponseContext;
import jakarta.ws.rs.container.ContainerResponseFilter;
import jakarta.ws.rs.core.Response;
import jakarta.ws.rs.ext.Provider;
import io.vertx.core.http.HttpServerRequest; // Importante para pegar o IP
import jakarta.inject.Inject;
import java.io.IOException;
import java.time.Instant;
import java.util.Map;
import java.util.concurrent.ConcurrentHashMap;

@Provider
public class RateLimitFilter implements ContainerRequestFilter, ContainerResponseFilter {

    @Inject
    HttpServerRequest request; // Injetamos o request do Vert.x para pegar o IP real

    // Configuração: 10 requisições a cada 60 segundos
    private static final int MAX_TOKENS = 10;
    private static final long REFILL_TIME_SECONDS = 60;

    // Armazena os "baldes" por IP na memória (Thread Safe)
    private static final Map<String, TokenBucket> buckets = new ConcurrentHashMap<>();

    @Override
    public void filter(ContainerRequestContext ctx) throws IOException {
        String ip = request.remoteAddress().host(); // Pega o IP do cliente

        // Cria um balde para esse IP se não existir
        TokenBucket bucket = buckets.computeIfAbsent(ip, k -> new TokenBucket(MAX_TOKENS));

        if (bucket.tryConsume()) {
            // Se conseguiu consumir, deixa passar e anota no contexto para o ResponseFilter usar
            ctx.setProperty("rate-limit-bucket", bucket);
        } else {
            // Se não tem tokens, bloqueia com 429
            long tokensRestantes = 0;
            ctx.abortWith(Response.status(429) // Too Many Requests
                    .entity("{\"error\": \"Limite de requisições excedido. Tente novamente mais tarde.\"}")
                    .header("X-RateLimit-Limit", MAX_TOKENS)
                    .header("X-RateLimit-Remaining", tokensRestantes)
                    .header("Retry-After", REFILL_TIME_SECONDS)
                    .build());
        }
    }

    @Override
    public void filter(ContainerRequestContext requestContext, ContainerResponseContext responseContext) throws IOException {
        // Adiciona os headers informativos na resposta de sucesso também
        TokenBucket bucket = (TokenBucket) requestContext.getProperty("rate-limit-bucket");
        if (bucket != null) {
            responseContext.getHeaders().add("X-RateLimit-Limit", MAX_TOKENS);
            responseContext.getHeaders().add("X-RateLimit-Remaining", bucket.getTokens());
        }
    }

    // --- Classe Interna para Lógica do Balde ---
    private static class TokenBucket {
        private long tokens;
        private long lastRefillTimestamp;

        public TokenBucket(long tokens) {
            this.tokens = tokens;
            this.lastRefillTimestamp = Instant.now().getEpochSecond();
        }

        public synchronized boolean tryConsume() {
            refill(); // Tenta reabastecer baseado no tempo que passou
            if (tokens > 0) {
                tokens--;
                return true;
            }
            return false;
        }

        public synchronized long getTokens() {
            refill();
            return tokens;
        }

        private void refill() {
            long now = Instant.now().getEpochSecond();
            // Se passou 60 segundos desde a última vez, enche o balde
            if (now - lastRefillTimestamp > REFILL_TIME_SECONDS) {
                tokens = MAX_TOKENS;
                lastRefillTimestamp = now;
            }
        }
    }
}