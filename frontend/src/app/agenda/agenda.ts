import { DatePipe } from '@angular/common';
import { Component, computed, inject, signal } from '@angular/core';
import { Subscription } from 'rxjs';

import { lerErro } from '../api/erro-da-api';
import { AulaService } from '../aulas/aula-service';
import { Aula, StatusAula } from '../aulas/modelos';
import { AutenticacaoService } from '../autenticacao/autenticacao-service';
import { mesmoDia, segundaFeira, somarDias } from './datas';
import { MarcarAula } from './marcar-aula';

@Component({
  selector: 'app-agenda',
  imports: [DatePipe, MarcarAula],
  templateUrl: './agenda.html',
  styleUrl: './agenda.css',
})
export class Agenda {
  private readonly aulaService = inject(AulaService);
  private pedido?: Subscription;

  protected readonly ehProfessor = inject(AutenticacaoService).usuario()?.perfil === 'PROFESSOR';
  protected readonly nomeDoStatus: Record<StatusAula, string> = {
    AGENDADA: 'Agendada',
    REALIZADA: 'Realizada',
    CANCELADA: 'Cancelada',
  };

  protected readonly inicioDaSemana = signal(segundaFeira(new Date()));
  protected readonly aulas = signal<Aula[]>([]);
  protected readonly carregando = signal(true);
  protected readonly erro = signal('');
  protected readonly idSelecionado = signal<number | null>(null);

  // Os sete dias da semana, cada um com as suas aulas.
  // É recalculado sozinho quando a semana ou as aulas mudam.
  protected readonly dias = computed(() =>
    [0, 1, 2, 3, 4, 5, 6].map((posicao) => {
      const data = somarDias(this.inicioDaSemana(), posicao);
      return {
        data,
        hoje: mesmoDia(data, new Date()),
        aulas: this.aulas().filter((aula) => mesmoDia(new Date(aula.inicio), data)),
      };
    }),
  );

  protected readonly selecionada = computed(() =>
    this.aulas().find((aula) => aula.id === this.idSelecionado()) ?? null,
  );

  constructor() {
    this.carregar();
  }

  protected mudarSemana(quantidade: number): void {
    this.irPara(somarDias(this.inicioDaSemana(), quantidade * 7));
  }

  protected irParaHoje(): void {
    this.irPara(segundaFeira(new Date()));
  }

  protected selecionar(aula: Aula): void {
    this.idSelecionado.set(this.idSelecionado() === aula.id ? null : aula.id);
  }

  // Depois de marcar uma aula, mostra a semana dela e já a deixa selecionada.
  protected aoMarcar(aula: Aula): void {
    this.irPara(segundaFeira(new Date(aula.inicio)));
    this.idSelecionado.set(aula.id);
  }

  protected alterarStatus(aula: Aula, status: StatusAula): void {
    this.erro.set('');
    this.aulaService.alterarStatus(aula.id, status).subscribe({
      next: () => this.carregar(),
      error: (erro: unknown) => this.erro.set(lerErro(erro).mensagem),
    });
  }

  private irPara(segunda: Date): void {
    this.inicioDaSemana.set(segunda);
    this.aulas.set([]);
    this.idSelecionado.set(null);
    this.carregando.set(true);
    this.carregar();
  }

  private carregar(): void {
    // Se a pessoa trocar de semana depressa, a resposta da semana anterior é ignorada.
    this.pedido?.unsubscribe();
    this.erro.set('');

    const de = this.inicioDaSemana();
    this.pedido = this.aulaService.listar(de, somarDias(de, 7)).subscribe({
      next: (aulas) => {
        this.aulas.set(aulas);
        this.carregando.set(false);
      },
      error: (erro: unknown) => {
        this.erro.set(lerErro(erro).mensagem);
        this.carregando.set(false);
      },
    });
  }
}
