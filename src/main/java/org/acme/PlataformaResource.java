package org.acme;

import org.acme.dto.ResponseDTO;
import org.acme.infra.ApiKeyRequired; // <--- Import da Proteção
import jakarta.transaction.Transactional;
import jakarta.validation.Valid;
import jakarta.ws.rs.*;
import jakarta.ws.rs.core.MediaType;
import jakarta.ws.rs.core.Response;
import org.eclipse.microprofile.openapi.annotations.Operation;
import org.eclipse.microprofile.openapi.annotations.responses.APIResponse;
import org.eclipse.microprofile.openapi.annotations.tags.Tag;
import java.util.List;

@Path("/plataformas")
@Produces(MediaType.APPLICATION_JSON)
@Consumes(MediaType.APPLICATION_JSON)
@Tag(name = "Plataformas", description = "Consoles e plataformas de jogos")
public class PlataformaResource {

    @GET
    @Operation(summary = "Listar plataformas")
    public List<Plataforma> listar() {
        return Plataforma.listAll();
    }

    @GET
    @Path("/{id}")
    @Operation(summary = "Buscar plataforma por ID")
    @APIResponse(responseCode = "200", description = "Plataforma encontrada")
    @APIResponse(responseCode = "404", description = "Não encontrada")
    public Response buscar(@PathParam("id") Long id) {
        Plataforma p = Plataforma.findById(id);
        if (p == null) return Response.status(404).build();

        ResponseDTO<Plataforma> resp = new ResponseDTO<>(p);
        resp.addLink("self", "/plataformas/" + id);
        resp.addLink("delete", "/plataformas/" + id);

        return Response.ok(resp).build();
    }

    @POST
    @Transactional
    @ApiKeyRequired // <--- PROTEGIDO
    @Operation(summary = "Cadastrar plataforma", description = "Requer API Key")
    @APIResponse(responseCode = "201", description = "Criada com sucesso")
    @APIResponse(responseCode = "401", description = "Não autorizado")
    public Response criar(@Valid Plataforma p) {
        p.id = null;
        p.persist();
        return Response.status(201).entity(p).build();
    }

    @PUT
    @Path("/{id}")
    @Transactional
    @ApiKeyRequired // <--- PROTEGIDO
    @Operation(summary = "Atualizar plataforma", description = "Requer API Key")
    public Response atualizar(@PathParam("id") Long id, @Valid Plataforma p) {
        Plataforma entity = Plataforma.findById(id);
        if (entity == null) return Response.status(404).build();

        entity.nome = p.nome;
        entity.fabricante = p.fabricante;
        return Response.ok(entity).build();
    }

    @DELETE
    @Path("/{id}")
    @Transactional
    @ApiKeyRequired // <--- PROTEGIDO
    @Operation(summary = "Deletar plataforma", description = "Requer API Key")
    public Response deletar(@PathParam("id") Long id) {
        Plataforma.deleteById(id);
        return Response.noContent().build();
    }

    @GET
    @Path("/fabricante/{nome}")
    @Operation(summary = "Buscar por Fabricante", description = "Ex: Sony, Nintendo")
    public List<Plataforma> porFabricante(@PathParam("nome") String nome) {
        return Plataforma.list("fabricante", nome);
    }
}