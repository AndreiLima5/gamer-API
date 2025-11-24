package org.acme;

import org.acme.dto.ResponseDTO;
import org.acme.infra.ApiKeyRequired;
import jakarta.transaction.Transactional;
import jakarta.validation.Valid;
import jakarta.ws.rs.*;
import jakarta.ws.rs.core.MediaType;
import jakarta.ws.rs.core.Response;
import org.eclipse.microprofile.openapi.annotations.Operation;
import org.eclipse.microprofile.openapi.annotations.enums.SecuritySchemeType;
import org.eclipse.microprofile.openapi.annotations.enums.SecuritySchemeIn; // <--- CORREÇÃO AQUI (Era SecurityIn)
import org.eclipse.microprofile.openapi.annotations.responses.APIResponse;
import org.eclipse.microprofile.openapi.annotations.security.SecurityRequirement;
import org.eclipse.microprofile.openapi.annotations.security.SecurityScheme;
import org.eclipse.microprofile.openapi.annotations.tags.Tag;
import java.util.List;
import java.util.UUID;

@Path("/usuarios")
@Produces(MediaType.APPLICATION_JSON)
@Consumes(MediaType.APPLICATION_JSON)
@Tag(name = "1. Usuários", description = "Gerenciamento de usuários e acesso")
// CORREÇÃO ABAIXO: Usamos SecuritySchemeIn.HEADER
@SecurityScheme(
        securitySchemeName = "apiKey",
        type = SecuritySchemeType.APIKEY,
        apiKeyName = "X-API-KEY",
        in = SecuritySchemeIn.HEADER
)
public class UsuarioResource {

    @GET
    @Operation(summary = "Listar usuários", description = "Retorna a lista pública de usuários.")
    public List<Usuario> listar() {
        return Usuario.listAll();
    }

    @GET
    @Path("/{id}")
    @Operation(summary = "Buscar por ID")
    @APIResponse(responseCode = "200", description = "Usuário encontrado")
    @APIResponse(responseCode = "404", description = "Usuário não encontrado")
    public Response buscarPorId(@PathParam("id") Long id) {
        Usuario usuario = Usuario.findById(id);
        if (usuario == null) return Response.status(404).build();

        ResponseDTO<Usuario> response = new ResponseDTO<>(usuario);
        response.addLink("self", "/usuarios/" + id);
        response.addLink("update", "/usuarios/" + id);
        response.addLink("generate_key", "/usuarios/" + id + "/apikey");

        return Response.ok(response).build();
    }

    @POST
    @Transactional
    @Operation(summary = "Criar usuário (Público)", description = "Cria um usuário inicial. Não requer chave.")
    @APIResponse(responseCode = "201", description = "Criado com sucesso")
    @APIResponse(responseCode = "400", description = "Erro de validação")
    public Response criar(@Valid Usuario usuario) {
        usuario.id = null;
        usuario.persist();
        return Response.status(201).entity(usuario).build();
    }

    @POST
    @Path("/{id}/apikey")
    @Transactional
    @Operation(summary = "Gerar API Key", description = "Gera a chave de acesso para o usuário poder alterar dados.")
    @APIResponse(responseCode = "200", description = "Chave gerada com sucesso")
    public Response gerarApiKey(@PathParam("id") Long id) {
        Usuario entity = Usuario.findById(id);
        if (entity == null) return Response.status(404).build();
        entity.apiKey = UUID.randomUUID().toString();
        return Response.ok("{\"apiKey\": \"" + entity.apiKey + "\"}").build();
    }

    @PUT
    @Path("/{id}")
    @Transactional
    @ApiKeyRequired
    @SecurityRequirement(name = "apiKey")
    @Operation(summary = "Atualizar usuário", description = "Requer Header X-API-KEY")
    @APIResponse(responseCode = "401", description = "Não autorizado (Chave inválida ou ausente)")
    public Response atualizar(@PathParam("id") Long id, @Valid Usuario dados) {
        Usuario entity = Usuario.findById(id);
        if (entity == null) return Response.status(404).build();
        entity.nome = dados.nome;
        entity.email = dados.email;
        return Response.ok(entity).build();
    }

    @DELETE
    @Path("/{id}")
    @Transactional
    @ApiKeyRequired
    @SecurityRequirement(name = "apiKey")
    @Operation(summary = "Deletar usuário", description = "Requer Header X-API-KEY")
    public Response deletar(@PathParam("id") Long id) {
        boolean deletado = Usuario.deleteById(id);
        return deletado ? Response.noContent().build() : Response.status(404).build();
    }
}