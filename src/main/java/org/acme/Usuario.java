package org.acme;

import io.quarkus.hibernate.orm.panache.PanacheEntity;
import jakarta.persistence.Entity;
import jakarta.validation.constraints.Email;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.Size;
import org.eclipse.microprofile.openapi.annotations.media.Schema;

@Entity
@Schema(description = "Representa um usuário do sistema")
public class Usuario extends PanacheEntity {

    @NotBlank(message = "O nome não pode estar vazio")
    @Size(min = 3, message = "O nome deve ter pelo menos 3 caracteres")
    @Schema(example = "Andrei", description = "Nome completo do usuário")
    public String nome;

    @NotBlank(message = "O email é obrigatório")
    @Email(message = "O formato do email é inválido")
    @Schema(example = "andrei@email.com", description = "Endereço de email único")
    public String email;

    // --- CAMPO NOVO PARA SEGURANÇA ---
    @Schema(hidden = true) // Escondemos do Swagger para ninguém ver a chave dos outros
    public String apiKey;

    // Método necessário para o SecurityFilter encontrar o usuário pela chave
    public static Usuario findByApiKey(String key) {
        return find("apiKey", key).firstResult();
    }
}