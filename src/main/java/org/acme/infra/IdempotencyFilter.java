package org.acme.infra;

import org.acme.RegistroIdempotencia;
import jakarta.transaction.Transactional;
import jakarta.ws.rs.container.ContainerRequestContext;
import jakarta.ws.rs.container.ContainerRequestFilter;
import jakarta.ws.rs.container.ContainerResponseContext;
import jakarta.ws.rs.container.ContainerResponseFilter;
import jakarta.ws.rs.core.Response;
import jakarta.ws.rs.ext.Provider;
import java.io.IOException;
import java.time.LocalDateTime;

@Provider
public class IdempotencyFilter implements ContainerRequestFilter, ContainerResponseFilter {

    private static final String HEADER_KEY = "Idempotency-Key";

    // 1. Intercepta a Entrada (Request)
    @Override
    public void filter(ContainerRequestContext requestContext) throws IOException {
        // Só nos importamos com POST e se o header estiver presente
        if (!requestContext.getMethod().equalsIgnoreCase("POST")) return;

        String idempotencyKey = requestContext.getHeaderString(HEADER_KEY);
        if (idempotencyKey == null || idempotencyKey.isEmpty()) return;

        // Verifica no banco se já processamos essa chave
        RegistroIdempotencia registro = RegistroIdempotencia.findByChave(idempotencyKey);

        if (registro != null) {
            // SE ACHAR: Interrompe tudo e devolve a resposta salva anteriormente
            requestContext.abortWith(
                    Response.status(registro.status)
                            .entity(registro.corpoResposta)
                            .header(HEADER_KEY, idempotencyKey)
                            .header("X-Idempotency-Hit", "true") // Header de debug
                            .build()
            );
        }
    }

    // 2. Intercepta a Saída (Response)
    @Override
    @Transactional // Necessário para salvar no banco
    public void filter(ContainerRequestContext request, ContainerResponseContext response) throws IOException {
        if (!request.getMethod().equalsIgnoreCase("POST")) return;

        String idempotencyKey = request.getHeaderString(HEADER_KEY);
        if (idempotencyKey == null || idempotencyKey.isEmpty()) return;

        // Se deu sucesso (2xx) e ainda não temos salvo, vamos salvar
        if (response.getStatus() >= 200 && response.getStatus() < 300) {
            if (RegistroIdempotencia.findByChave(idempotencyKey) == null) {

                RegistroIdempotencia novo = new RegistroIdempotencia();
                novo.chave = idempotencyKey;
                novo.status = response.getStatus();
                novo.dataCriacao = LocalDateTime.now();

                // Nota: Capturar o corpo da resposta em filtros JAX-RS simples pode ser complexo
                // se for um objeto Java. Aqui assumimos que o Quarkus serializou.
                // Para fins didáticos, salvamos o objeto toString() ou null se vazio.
                if (response.getEntity() != null) {
                    // Em produção, usaríamos um Jackson ObjectMapper para converter o objeto em JSON string
                    // Aqui, vamos simplificar confiando no toString da entidade ou JSON gerado
                    try {
                        com.fasterxml.jackson.databind.ObjectMapper mapper = new com.fasterxml.jackson.databind.ObjectMapper();
                        novo.corpoResposta = mapper.writeValueAsString(response.getEntity());
                    } catch (Exception e) {
                        novo.corpoResposta = "{}";
                    }
                }

                novo.persist();
            }
        }
    }
}