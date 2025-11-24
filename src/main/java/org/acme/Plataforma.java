package org.acme;

import io.quarkus.hibernate.orm.panache.PanacheEntity;
import jakarta.persistence.Entity;
import jakarta.validation.constraints.NotBlank;
import org.eclipse.microprofile.openapi.annotations.media.Schema;

@Entity
@Schema(description = "Plataforma ou Console de jogos")
public class Plataforma extends PanacheEntity {

    @NotBlank(message = "O nome da plataforma é obrigatório")
    @Schema(example = "PlayStation 5", description = "Nome do console ou plataforma")
    public String nome;

    @NotBlank(message = "O nome do fabricante é obrigatório")
    @Schema(example = "Sony", description = "Empresa fabricante")
    public String fabricante;
}