package br.com.contraturno.aluno;

import jakarta.validation.constraints.NotNull;

public record AtivoRequisicao(@NotNull(message = "Informe true ou false.") Boolean ativo) {
}
