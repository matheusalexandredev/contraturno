import { Component, inject, signal } from '@angular/core';
import { AbstractControl, NonNullableFormBuilder, ReactiveFormsModule, ValidationErrors, Validators } from '@angular/forms';

import { lerErro, mostrarErrosNosCampos } from '../api/erro-da-api';
import { AutenticacaoService } from '../autenticacao/autenticacao-service';

// Validador do formulário inteiro, porque compara dois campos.
function senhasIguais(formulario: AbstractControl): ValidationErrors | null {
  const { novaSenha, confirmacao } = formulario.value;
  return novaSenha === confirmacao ? null : { senhasDiferentes: true };
}

@Component({
  selector: 'app-conta',
  imports: [ReactiveFormsModule],
  templateUrl: './conta.html',
  styleUrl: './conta.css',
})
export class Conta {
  private readonly autenticacao = inject(AutenticacaoService);

  protected readonly usuario = this.autenticacao.usuario;
  protected readonly enviando = signal(false);
  protected readonly trocada = signal(false);
  protected readonly erro = signal('');

  protected readonly formulario = inject(NonNullableFormBuilder).group(
    {
      senhaAtual: ['', Validators.required],
      novaSenha: ['', [Validators.required, Validators.minLength(8), Validators.maxLength(72)]],
      confirmacao: ['', Validators.required],
    },
    { validators: senhasIguais },
  );

  protected trocar(): void {
    this.formulario.markAllAsTouched();
    this.trocada.set(false);
    this.erro.set('');
    if (this.formulario.invalid || this.enviando()) {
      return;
    }

    const { senhaAtual, novaSenha } = this.formulario.getRawValue();
    this.enviando.set(true);
    this.autenticacao.trocarSenha(senhaAtual, novaSenha).subscribe({
      next: () => {
        this.enviando.set(false);
        this.formulario.reset();
        this.trocada.set(true);
      },
      error: (erro: unknown) => {
        const { mensagem, campos } = lerErro(erro);
        this.enviando.set(false);
        this.erro.set(mensagem);
        mostrarErrosNosCampos(this.formulario, campos);
      },
    });
  }
}
