package org.acme;

import org.acme.dto.ResponseDTO;
import org.acme.infra.ApiKeyRequired;
import jakarta.transaction.Transactional;
import jakarta.validation.Valid;
import jakarta.ws.rs.*;
import jakarta.ws.rs.core.MediaType;
import jakarta.ws.rs.core.Response;
import org.eclipse.microprofile.openapi.annotations.Operation;
import org.eclipse.microprofile.openapi.annotations.enums.ParameterIn;
import org.eclipse.microprofile.openapi.annotations.parameters.Parameter;
import org.eclipse.microprofile.openapi.annotations.responses.APIResponse;
import org.eclipse.microprofile.openapi.annotations.security.SecurityRequirement;
import org.eclipse.microprofile.openapi.annotations.tags.Tag;
import java.util.List;

@Path("/api/v1/jogos") // Versionamento via URL
@Produces(MediaType.APPLICATION_JSON)
@Consumes(MediaType.APPLICATION_JSON)
@Tag(name = "2. Jogos (V1)", description = "Catálogo de jogos. Suporta Idempotência.")
public class JogoResource {

    @GET
    @Operation(summary = "Listar jogos", description = "Lista pública de jogos.")
    public List<Jogo> listar() {
        return Jogo.listAll();
    }

    @GET
    @Path("/{id}")
    @Operation(summary = "Buscar jogo por ID")
    @APIResponse(responseCode = "200", description = "Jogo encontrado")
    @APIResponse(responseCode = "404", description = "Não encontrado")
    public Response buscar(@PathParam("id") Long id) {
        Jogo jogo = Jogo.findById(id);
        if (jogo == null) return Response.status(404).build();

        ResponseDTO<Jogo> resp = new ResponseDTO<>(jogo);
        resp.addLink("self", "/api/v1/jogos/" + id);
        return Response.ok(resp).build();
    }

    @POST
    @Transactional
    @ApiKeyRequired
    @SecurityRequirement(name = "apiKey") // Cadeado no Swagger
    @Operation(summary = "Adicionar jogo", description = "Suporta Idempotência para evitar duplicatas.")
    // Documenta o Header especial de Idempotência
    @Parameter(name = "Idempotency-Key", in = ParameterIn.HEADER, description = "Chave única da requisição (ex: UUID)", required = false)
    @APIResponse(responseCode = "201", description = "Jogo criado")
    @APIResponse(responseCode = "401", description = "API Key inválida")
    @APIResponse(responseCode = "429", description = "Rate Limit excedido")
    public Response criar(@Valid Jogo jogo) {
        jogo.id = null;
        jogo.persist();
        return Response.status(201).entity(jogo).build();
    }

    @PUT
    @Path("/{id}")
    @Transactional
    @ApiKeyRequired
    @SecurityRequirement(name = "apiKey")
    @Operation(summary = "Atualizar jogo")
    public Response atualizar(@PathParam("id") Long id, @Valid Jogo jogo) {
        Jogo entity = Jogo.findById(id);
        if (entity == null) return Response.status(404).build();
        entity.titulo = jogo.titulo;
        entity.genero = jogo.genero;
        entity.status = jogo.status;
        return Response.ok(entity).build();
    }

    @DELETE
    @Path("/{id}")
    @Transactional
    @ApiKeyRequired
    @SecurityRequirement(name = "apiKey")
    @Operation(summary = "Remover jogo")
    public Response deletar(@PathParam("id") Long id) {
        Jogo.deleteById(id);
        return Response.noContent().build();
    }
}