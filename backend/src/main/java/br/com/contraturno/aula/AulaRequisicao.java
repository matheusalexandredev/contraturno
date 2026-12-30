package br.com.contraturno.aula;

import jakarta.validation.constraints.NotNull;
import jakarta.validation.constraints.Size;

import java.time.Instant;

// As datas chegam em UTC, como 2027-01-11T17:00:00Z (14h em São Paulo).
public record AulaRequisicao(
        @NotNull(message = "Escolha o aluno.")
        Long alunoId,

        @NotNull(message = "Informe o início.")
        Instant inicio,

        @NotNull(message = "Informe o fim.")
        Instant fim,

        @Size(max = 5000, message = "Use até 5000 caracteres.")
        String observacoes
) {
}
