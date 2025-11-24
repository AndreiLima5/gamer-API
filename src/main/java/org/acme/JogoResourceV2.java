package org.acme;

import jakarta.ws.rs.GET;
import jakarta.ws.rs.Path;
import jakarta.ws.rs.Produces;
import jakarta.ws.rs.core.MediaType;
import java.util.List;
import java.util.stream.Collectors;

// Define a rota como V2
@Path("/api/v2/jogos")
@Produces(MediaType.APPLICATION_JSON)
public class JogoResourceV2 {

    // Na V2, a listagem retorna os títulos em CAIXA ALTA
    @GET
    public List<Jogo> listar() {
        List<Jogo> jogos = Jogo.listAll();

        // Transformação simples para demonstrar a versão nova
        // (Em um caso real, você retornaria um DTO diferente)
        return jogos.stream().map(j -> {
            Jogo modificado = new Jogo();
            modificado.id = j.id;
            modificado.titulo = j.titulo.toUpperCase() + " [V2]"; // Marca visual
            modificado.genero = j.genero;
            modificado.status = j.status;
            return modificado;
        }).collect(Collectors.toList());
    }
}