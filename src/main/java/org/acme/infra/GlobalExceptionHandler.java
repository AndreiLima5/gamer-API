package org.acme.infra;

import org.acme.dto.ErroResponse;
import jakarta.ws.rs.core.Response;
import jakarta.ws.rs.ext.ExceptionMapper;
import jakarta.ws.rs.ext.Provider;
import java.io.PrintWriter;
import java.io.StringWriter;

@Provider
public class GlobalExceptionHandler implements ExceptionMapper<Exception> {

    @Override
    public Response toResponse(Exception exception) {
        // --- ESPIÃO DE ERROS ---
        System.out.println("\n\n🔥 ================== ERRO CAPTURADO ================== 🔥");
        System.out.println("MENSAGEM: " + exception.getMessage());
        System.out.println("ONDE ACONTECEU:");
        exception.printStackTrace(System.out); // Imprime o erro completo no console
        System.out.println("🔥 ==================================================== 🔥\n\n");
        // -----------------------

        ErroResponse erro = new ErroResponse(
                "Erro Interno do Servidor",
                500,
                "Ocorreu um erro inesperado: " + exception.getMessage(), // Mostra o erro no JSON para facilitar
                null
        );

        return Response.status(Response.Status.INTERNAL_SERVER_ERROR).entity(erro).build();
    }
}