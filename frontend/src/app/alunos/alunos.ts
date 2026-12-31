import { Component, inject, signal } from '@angular/core';
import { NonNullableFormBuilder, ReactiveFormsModule, Validators } from '@angular/forms';

import { lerErro } from '../api/erro-da-api';
import { AlunoService } from './aluno-service';
import { Aluno } from './modelos';

@Component({
  selector: 'app-alunos',
  imports: [ReactiveFormsModule],
  templateUrl: './alunos.html',
  styleUrl: './alunos.css',
})
export class Alunos {
  private readonly alunoService = inject(AlunoService);

  protected readonly alunos = signal<Aluno[]>([]);
  protected readonly carregando = signal(true);
  protected readonly erro = signal('');
  protected readonly erroDoFormulario = signal('');

  protected readonly formulario = inject(NonNullableFormBuilder).group({
    nome: ['', [Validators.required, Validators.maxLength(120)]],
    email: ['', Validators.email],
    telefone: ['', Validators.maxLength(20)],
  });

  constructor() {
    this.carregar();
  }

  protected cadastrar(): void {
    if (this.formulario.invalid) {
      return;
    }

    this.erroDoFormulario.set('');
    this.alunoService.cadastrar(this.formulario.getRawValue()).subscribe({
      next: () => {
        this.formulario.reset();
        this.carregar();
      },
      error: (erro: unknown) => this.erroDoFormulario.set(lerErro(erro).mensagem),
    });
  }

  private carregar(): void {
    this.alunoService.listar().subscribe({
      next: (alunos) => {
        this.alunos.set(alunos);
        this.carregando.set(false);
      },
      error: (erro: unknown) => {
        this.erro.set(lerErro(erro).mensagem);
        this.carregando.set(false);
      },
    });
  }
}