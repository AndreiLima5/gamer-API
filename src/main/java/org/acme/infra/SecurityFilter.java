package org.acme.infra;

import org.acme.Usuario;
import jakarta.annotation.Priority;
import jakarta.ws.rs.Priorities;
import jakarta.ws.rs.container.ContainerRequestContext;
import jakarta.ws.rs.container.ContainerRequestFilter;
import jakarta.ws.rs.core.Response;
import jakarta.ws.rs.ext.Provider;
import java.io.IOException;
import java.util.Collections;

@Provider
@ApiKeyRequired // Liga este filtro à anotação
@Priority(Priorities.AUTHENTICATION) // Roda antes de tudo
public class SecurityFilter implements ContainerRequestFilter {

    private static final String HEADER_API_KEY = "X-API-KEY";

    @Override
    public void filter(ContainerRequestContext requestContext) throws IOException {
        String apiKey = requestContext.getHeaderString(HEADER_API_KEY);

        // 1. Verifica se o header existe
        if (apiKey == null || apiKey.isEmpty()) {
            abortar(requestContext, "Header X-API-KEY é obrigatório");
            return;
        }

        // 2. Verifica se a chave é válida no banco
        Usuario usuario = Usuario.findByApiKey(apiKey);
        if (usuario == null) {
            abortar(requestContext, "API Key inválida ou desconhecida");
            return;
        }

        // (Opcional) Poderíamos injetar o usuário no contexto aqui para saber quem é
    }

    private void abortar(ContainerRequestContext context, String mensagem) {
        context.abortWith(Response.status(Response.Status.UNAUTHORIZED)
                .entity(Collections.singletonMap("error", mensagem))
                .build());
    }
}