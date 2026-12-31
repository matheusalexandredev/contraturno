import { Component, inject, output, signal } from '@angular/core';
import { NonNullableFormBuilder, ReactiveFormsModule, Validators } from '@angular/forms';

import { AlunoService } from '../alunos/aluno-service';
import { Aluno } from '../alunos/modelos';
import { lerErro } from '../api/erro-da-api';
import { AulaService } from '../aulas/aula-service';
import { Aula } from '../aulas/modelos';

@Component({
  selector: 'app-marcar-aula',
  imports: [ReactiveFormsModule],
  templateUrl: './marcar-aula.html',
})
export class MarcarAula {
  private readonly alunoService = inject(AlunoService);
  private readonly aulaService = inject(AulaService);

  readonly marcada = output<Aula>();

  protected readonly alunos = signal<Aluno[]>([]);
  protected readonly enviando = signal(false);
  protected readonly erro = signal('');

  protected readonly formulario = inject(NonNullableFormBuilder).group({
    alunoId: [0, Validators.min(1)],
    data: ['', Validators.required],
    inicio: ['', Validators.required],
    fim: ['', Validators.required],
    observacoes: [''],
  });

  constructor() {
    this.alunoService.listar().subscribe({
      next: (alunos) => this.alunos.set(alunos.filter((aluno) => aluno.ativo)),
      error: (erro: unknown) => this.erro.set(lerErro(erro).mensagem),
    });
  }

  protected marcar(): void {
    if (this.formulario.invalid || this.enviando()) {
      return;
    }

    const { alunoId, data, inicio, fim, observacoes } = this.formulario.getRawValue();
    this.enviando.set(true);
    this.erro.set('');

    this.aulaService.agendar({
      alunoId,
      inicio: this.paraUtc(data, inicio),
      fim: this.paraUtc(data, fim),
      observacoes,
    }).subscribe({
      next: (aula) => {
        this.enviando.set(false);
        this.formulario.reset();
        this.marcada.emit(aula);
      },
      error: (erro: unknown) => {
        this.enviando.set(false);
        this.erro.set(lerErro(erro).mensagem);
      },
    });
  }

  // "2027-01-11" e "14:00" em São Paulo viram "2027-01-11T17:00:00.000Z".
  private paraUtc(data: string, hora: string): string {
    return new Date(`${data}T${hora}`).toISOString();
  }
}