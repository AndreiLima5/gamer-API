package org.acme;

import io.quarkus.hibernate.orm.panache.PanacheEntity;
import jakarta.persistence.Entity;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.Pattern;
import org.eclipse.microprofile.openapi.annotations.media.Schema;

@Entity
@Schema(description = "Representa um jogo da coleção")
public class Jogo extends PanacheEntity {

    @NotBlank(message = "O título do jogo é obrigatório")
    @Schema(example = "God of War Ragnarok", description = "Título oficial do jogo")
    public String titulo;

    @NotBlank(message = "O gênero é obrigatório")
    @Schema(example = "Ação/Aventura", description = "Gênero principal")
    public String genero;

    @NotBlank(message = "Status é obrigatório")
    @Pattern(regexp = "JOGANDO|ZERADO|ABANDONADO|NAO_JOGADO", message = "Status deve ser: JOGANDO, ZERADO, ABANDONADO ou NAO_JOGADO")
    @Schema(example = "JOGANDO", description = "Status atual do progresso")
    public String status;
}