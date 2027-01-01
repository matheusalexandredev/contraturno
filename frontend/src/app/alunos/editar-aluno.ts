import { Component, OnInit, inject, input, output, signal } from '@angular/core';
import { NonNullableFormBuilder, ReactiveFormsModule, Validators } from '@angular/forms';

import { lerErro } from '../api/erro-da-api';
import { AlunoService } from './aluno-service';
import { Aluno } from './modelos';

@Component({
  selector: 'app-editar-aluno',
  imports: [ReactiveFormsModule],
  templateUrl: './editar-aluno.html',
})
export class EditarAluno implements OnInit {
  private readonly alunoService = inject(AlunoService);

  readonly aluno = input.required<Aluno>();
  readonly editado = output<void>();

  protected readonly enviando = signal(false);
  protected readonly erro = signal('');

  protected readonly formulario = inject(NonNullableFormBuilder).group({
    nome: ['', [Validators.required, Validators.maxLength(120)]],
    email: ['', [Validators.email]],
    telefone: ['', [Validators.maxLength(20)]],
  });

  // Abre o formulário já preenchido com os dados atuais.
  ngOnInit(): void {
    const aluno = this.aluno();
    this.formulario.patchValue({
      nome: aluno.nome,
      email: aluno.email ?? '',
      telefone: aluno.telefone ?? '',
    });
  }

  protected salvar(): void {
    if (this.formulario.invalid || this.enviando()) {
      return;
    }

    this.enviando.set(true);
    this.erro.set('');

    this.alunoService.atualizar(this.aluno().id, this.formulario.getRawValue()).subscribe({
      next: () => this.editado.emit(),
      error: (erro: unknown) => {
        this.enviando.set(false);
        this.erro.set(lerErro(erro).mensagem);
      },
    });
  }
}