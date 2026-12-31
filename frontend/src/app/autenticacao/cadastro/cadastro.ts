import { Component, inject, signal } from '@angular/core';
import { NonNullableFormBuilder, ReactiveFormsModule, Validators } from '@angular/forms';
import { Router, RouterLink } from '@angular/router';

import { lerErro, mostrarErrosNosCampos } from '../../api/erro-da-api';
import { AutenticacaoService } from '../autenticacao-service';
import { MolduraDeAcesso } from '../moldura-de-acesso';

@Component({
  selector: 'app-cadastro',
  imports: [ReactiveFormsModule, RouterLink, MolduraDeAcesso],
  templateUrl: './cadastro.html',
})
export class Cadastro {
  private readonly autenticacao = inject(AutenticacaoService);
  private readonly router = inject(Router);

  protected readonly enviando = signal(false);
  protected readonly erro = signal('');

  // As mesmas regras do CadastroRequisicao. Aqui elas avisam mais cedo; no back-end elas protegem.
  protected readonly formulario = inject(NonNullableFormBuilder).group({
    nome: ['', [Validators.required, Validators.maxLength(120)]],
    email: ['', [Validators.required, Validators.email, Validators.maxLength(255)]],
    senha: ['', [Validators.required, Validators.minLength(8), Validators.maxLength(72)]],
  });

  protected cadastrar(): void {
    this.formulario.markAllAsTouched();
    if (this.formulario.invalid || this.enviando()) {
      return;
    }

    this.enviando.set(true);
    this.erro.set('');
    this.autenticacao.cadastrar(this.formulario.getRawValue()).subscribe({
      next: () => this.router.navigate(['/']),
      error: (erro: unknown) => {
        const { mensagem, campos } = lerErro(erro);
        this.erro.set(mensagem);
        mostrarErrosNosCampos(this.formulario, campos);
        this.enviando.set(false);
      },
    });
  }
}
