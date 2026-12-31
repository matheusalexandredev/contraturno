import { Component, inject, signal } from '@angular/core';
import { NonNullableFormBuilder, ReactiveFormsModule, Validators } from '@angular/forms';
import { ActivatedRoute, Router, RouterLink } from '@angular/router';

import { lerErro } from '../../api/erro-da-api';
import { AutenticacaoService } from '../autenticacao-service';
import { MolduraDeAcesso } from '../moldura-de-acesso';

@Component({
  selector: 'app-entrar',
  imports: [ReactiveFormsModule, RouterLink, MolduraDeAcesso],
  templateUrl: './entrar.html',
})
export class Entrar {
  private readonly autenticacao = inject(AutenticacaoService);
  private readonly router = inject(Router);

  protected readonly expirou = inject(ActivatedRoute).snapshot.queryParamMap.get('motivo') === 'expirou';
  protected readonly enviando = signal(false);
  protected readonly erro = signal('');

  protected readonly formulario = inject(NonNullableFormBuilder).group({
    email: ['', Validators.required],
    senha: ['', Validators.required],
  });

  protected entrar(): void {
    this.formulario.markAllAsTouched(); // faz os erros aparecerem em todos os campos
    if (this.formulario.invalid || this.enviando()) {
      return;
    }

    this.enviando.set(true);
    this.erro.set('');
    this.autenticacao.entrar(this.formulario.getRawValue()).subscribe({
      next: () => this.router.navigate(['/']),
      error: (erro: unknown) => {
        this.erro.set(lerErro(erro).mensagem);
        this.enviando.set(false);
      },
    });
  }
}
