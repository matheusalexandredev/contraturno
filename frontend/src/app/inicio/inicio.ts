import { DatePipe } from '@angular/common';
import { Component, computed, inject, signal } from '@angular/core';

import { lerErro } from '../api/erro-da-api';
import { AulaService } from '../aulas/aula-service';
import { Aula } from '../aulas/modelos';
import { AutenticacaoService } from '../autenticacao/autenticacao-service';

@Component({
  selector: 'app-inicio',
  imports: [DatePipe],
  templateUrl: './inicio.html',
  styleUrl: './inicio.css',
})
export class Inicio {
  private readonly aulaService = inject(AulaService);

  protected readonly usuario = inject(AutenticacaoService).usuario;
  protected readonly aulas = signal<Aula[]>([]);
  protected readonly carregando = signal(true);
  protected readonly erro = signal('');

  // Recalculado sozinho sempre que "aulas" muda.
  protected readonly dias = computed(() => agruparPorDia(this.aulas()));

  constructor() {
    this.carregar();
  }

  protected carregar(): void {
    const agora = new Date();
    const emSeteDias = new Date(agora);
    emSeteDias.setDate(agora.getDate() + 7);

    this.carregando.set(true);
    this.erro.set('');
    this.aulaService.listar(agora, emSeteDias).subscribe({
      next: (aulas) => {
        this.aulas.set(aulas.filter((aula) => aula.status === 'AGENDADA'));
        this.carregando.set(false);
      },
      error: (erro: unknown) => {
        this.erro.set(lerErro(erro).mensagem);
        this.carregando.set(false);
      },
    });
  }
}

interface Dia {
  data: string;
  aulas: Aula[];
}

// As aulas já chegam em ordem de horário, então basta juntar as que são do mesmo dia.
export function agruparPorDia(aulas: Aula[]): Dia[] {
  const dias: Dia[] = [];
  for (const aula of aulas) {
    const ultimo = dias.at(-1);
    if (ultimo && new Date(ultimo.data).toDateString() === new Date(aula.inicio).toDateString()) {
      ultimo.aulas.push(aula);
    } else {
      dias.push({ data: aula.inicio, aulas: [aula] });
    }
  }
  return dias;
}
