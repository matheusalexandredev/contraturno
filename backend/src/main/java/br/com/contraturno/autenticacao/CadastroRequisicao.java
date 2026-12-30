package br.com.contraturno.autenticacao;

import jakarta.validation.constraints.Email;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.Size;

public record CadastroRequisicao(
        @NotBlank(message = "Informe o nome.")
        @Size(max = 120, message = "Use até 120 caracteres.")
        String nome,

        @NotBlank(message = "Informe o e-mail.")
        @Email(message = "E-mail inválido.")
        @Size(max = 255, message = "Use até 255 caracteres.")
        String email,

        @NotBlank(message = "Informe a senha.")
        @Size(min = 8, max = 72, message = "Use de 8 a 72 caracteres.")
        String senha
) {
}
