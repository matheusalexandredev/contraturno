package br.com.contraturno.autenticacao;

import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.Size;

public record TrocaDeSenhaRequisicao(
        @NotBlank(message = "Informe a senha atual.")
        String senhaAtual,

        @NotBlank(message = "Informe a nova senha.")
        @Size(min = 8, max = 72, message = "Use de 8 a 72 caracteres.")
        String novaSenha
) {
}
