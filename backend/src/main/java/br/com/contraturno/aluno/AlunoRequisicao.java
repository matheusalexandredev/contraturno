package br.com.contraturno.aluno;

import jakarta.validation.constraints.Email;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.Size;

public record AlunoRequisicao(
        @NotBlank(message = "Informe o nome.")
        @Size(max = 120, message = "Use até 120 caracteres.")
        String nome,

        @Email(message = "E-mail inválido.")
        @Size(max = 255, message = "Use até 255 caracteres.")
        String email,

        @Size(max = 20, message = "Use até 20 caracteres.")
        String telefone
) {
}
