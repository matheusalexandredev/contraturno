import { Component, inject, signal } from '@angular/core';
import { NonNullableFormBuilder, ReactiveFormsModule, Validators } from '@angular/forms';

import { lerErro } from '../api/erro-da-api';
import { AlunoService } from './aluno-service';
import { Aluno } from './modelos';
import { CriarLogin } from './criar-login';
import { EditarAluno } from './editar-aluno';

@Component({
  selector: 'app-alunos',
  imports: [ReactiveFormsModule, CriarLogin, EditarAluno],
  templateUrl: './alunos.html',
  styleUrl: './alunos.css',
})
export class Alunos {
  private readonly alunoService = inject(AlunoService);

  protected readonly alunos = signal<Aluno[]>([]);
  protected readonly carregando = signal(true);
  protected readonly erro = signal('');
  protected readonly erroDoFormulario = signal('');
  protected readonly enviando = signal(false);
  protected readonly erroDaLista = signal('');
  protected readonly idCriandoLogin = signal<number | null>(null); // aluno com o formulário de login aberto
  protected readonly idEditando = signal<number | null>(null); // aluno com o formulário de edição aberto

  protected readonly formulario = inject(NonNullableFormBuilder).group({
    nome: ['', [Validators.required, Validators.maxLength(120)]],
    email: ['', Validators.email],
    telefone: ['', Validators.maxLength(20)],
  });

  constructor() {
    this.carregar();
  }

  protected cadastrar(): void {
    if (this.formulario.invalid || this.enviando()) {
      return;
    }

    this.enviando.set(true); // impede que dois cliques cadastrem duas vezes
    this.erroDoFormulario.set('');
    this.alunoService.cadastrar(this.formulario.getRawValue()).subscribe({
      next: () => {
        this.enviando.set(false);
        this.formulario.reset();
        this.carregar();
      },
      error: (erro: unknown) => {
        this.enviando.set(false);
        this.erroDoFormulario.set(lerErro(erro).mensagem);
      },
    });
  }

  protected abrirOuFecharEdicao(aluno: Aluno): void {
    this.idCriandoLogin.set(null);
    this.idEditando.set(this.idEditando() === aluno.id ? null : aluno.id);
  }

  protected aoEditar(): void {
    this.idEditando.set(null);
    this.carregar();
  }

  protected abrirOuFecharLogin(aluno: Aluno): void {
    this.idEditando.set(null);
    this.idCriandoLogin.set(this.idCriandoLogin() === aluno.id ? null : aluno.id);
  }

  protected aoCriarLogin(): void {
    this.idCriandoLogin.set(null);
    this.carregar();
  }

  protected alternarAtivo(aluno: Aluno): void {
    this.erroDaLista.set('');
    this.alunoService.alterarAtivo(aluno.id, !aluno.ativo).subscribe({
      next: () => this.carregar(),
      error: (erro: unknown) => this.erroDaLista.set(lerErro(erro).mensagem),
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