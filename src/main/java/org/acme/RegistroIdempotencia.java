package org.acme;

import io.quarkus.hibernate.orm.panache.PanacheEntity;
import jakarta.persistence.Column;
import jakarta.persistence.Entity;
import java.time.LocalDateTime;

@Entity
public class RegistroIdempotencia extends PanacheEntity {

    @Column(unique = true)
    public String chave; // O valor do header "Idempotency-Key"

    public int status;   // O status HTTP retornado (ex: 201)

    @Column(length = 4096) // Permite JSONs maiores
    public String corpoResposta; // O JSON que foi devolvido

    public LocalDateTime dataCriacao;

    public static RegistroIdempotencia findByChave(String chave) {
        return find("chave", chave).firstResult();
    }
}