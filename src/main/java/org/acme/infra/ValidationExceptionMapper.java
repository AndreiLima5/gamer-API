package org.acme.infra;

import org.acme.dto.ErroResponse;
import jakarta.validation.ConstraintViolation;
import jakarta.validation.ConstraintViolationException;
import jakarta.ws.rs.core.Response;
import jakarta.ws.rs.ext.ExceptionMapper;
import jakarta.ws.rs.ext.Provider;
import java.util.List;
import java.util.stream.Collectors;

@Provider // Avisa ao Quarkus que isso é um interceptador de erros
public class ValidationExceptionMapper implements ExceptionMapper<ConstraintViolationException> {

    @Override
    public Response toResponse(ConstraintViolationException exception) {
        // Pega todos os erros da lista (ex: "Nome vazio", "Email inválido")
        List<String> erros = exception.getConstraintViolations().stream()
                .map(ConstraintViolation::getMessage) // Pega só a mensagem amigável
                .collect(Collectors.toList());

        ErroResponse erro = new ErroResponse(
                "Erro de Validação",
                400,
                "Os dados enviados contêm erros. Verifique e tente novamente.",
                erros
        );

        return Response.status(Response.Status.BAD_REQUEST).entity(erro).build();
    }
}