package org.acme.dto;

import java.time.LocalDateTime;
import java.util.List;

public class ErroResponse {
    public String titulo;
    public int status;
    public String detalhe;
    public List<String> violacoes; // Lista de erros específicos (ex: "email inválido")
    public LocalDateTime dataHora;

    public ErroResponse(String titulo, int status, String detalhe, List<String> violacoes) {
        this.titulo = titulo;
        this.status = status;
        this.detalhe = detalhe;
        this.violacoes = violacoes;
        this.dataHora = LocalDateTime.now();
    }
}