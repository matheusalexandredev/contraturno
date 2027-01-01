import { Component, OnInit, inject, input, output, signal } from '@angular/core';
import { NonNullableFormBuilder, ReactiveFormsModule, Validators } from '@angular/forms';

import { lerErro } from '../api/erro-da-api';
import { AlunoService } from './aluno-service';
import { Aluno } from './modelos';

@Component({
  selector: 'app-criar-login',
  imports: [ReactiveFormsModule],
  templateUrl: './criar-login.html',
})
export class CriarLogin implements OnInit {
  private readonly alunoService = inject(AlunoService);

  readonly aluno = input.required<Aluno>();
  readonly criado = output<void>();

  protected readonly enviando = signal(false);
  protected readonly erro = signal('');

  protected readonly formulario = inject(NonNullableFormBuilder).group({
    email: ['', [Validators.required, Validators.email]],
    senha: ['', [Validators.required, Validators.minLength(8), Validators.maxLength(72)]],
  });

  // Se o aluno já tem e-mail no cadastro, aproveita.
  ngOnInit(): void {
    this.formulario.patchValue({ email: this.aluno().email ?? '' });
  }

  protected criar(): void {
    if (this.formulario.invalid || this.enviando()) {
      return;
    }

    const { email, senha } = this.formulario.getRawValue();
    this.enviando.set(true);
    this.erro.set('');

    this.alunoService.criarLogin(this.aluno().id, email, senha).subscribe({
      next: () => this.criado.emit(),
      error: (erro: unknown) => {
        this.enviando.set(false);
        this.erro.set(lerErro(erro).mensagem);
      },
    });
  }
}
