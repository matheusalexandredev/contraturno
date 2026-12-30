package br.com.contraturno.aula;

import jakarta.validation.constraints.NotNull;

public record StatusRequisicao(@NotNull(message = "Informe o status.") StatusAula status) {
}
