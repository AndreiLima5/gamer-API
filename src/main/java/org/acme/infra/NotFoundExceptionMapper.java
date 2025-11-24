package org.acme.infra;

import org.acme.dto.ErroResponse;
import jakarta.ws.rs.core.Response;
import jakarta.ws.rs.ext.ExceptionMapper;
import jakarta.ws.rs.ext.Provider;

@Provider
public class NotFoundExceptionMapper implements ExceptionMapper<RecursoNaoEncontradoException> {
    @Override
    public Response toResponse(RecursoNaoEncontradoException exception) {
        ErroResponse erro = new ErroResponse(
                "Recurso não encontrado",
                404,
                exception.getMessage(),
                null
        );
        return Response.status(Response.Status.NOT_FOUND).entity(erro).build();
    }
}