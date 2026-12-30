package br.com.contraturno.aluno;

import jakarta.validation.constraints.Email;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.Size;

public record LoginDoAlunoRequisicao(
        @NotBlank(message = "Informe o e-mail.")
        @Email(message = "E-mail inválido.")
        @Size(max = 255, message = "Use até 255 caracteres.")
        String email,

        @NotBlank(message = "Informe a senha inicial.")
        @Size(min = 8, max = 72, message = "Use de 8 a 72 caracteres.")
        String senha
) {
}
