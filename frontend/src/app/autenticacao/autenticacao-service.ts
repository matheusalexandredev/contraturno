import { HttpClient } from '@angular/common/http';
import { Injectable, computed, inject, signal } from '@angular/core';
import { Observable, tap } from 'rxjs';

import { API_URL } from '../api/api-url';
import { DadosDeCadastro, DadosDeLogin, Sessao } from './modelos';

const CHAVE = 'contraturno.sessao';

// Guarda quem está logado. Existe uma única instância para o site inteiro.
@Injectable({ providedIn: 'root' })
export class AutenticacaoService {
  private readonly http = inject(HttpClient);
  private readonly sessao = signal<Sessao | null>(lerSessaoSalva());

  // As telas leem estes valores, mas só este serviço pode alterá-los.
  readonly usuario = computed(() => this.sessao()?.usuario ?? null);
  readonly token = computed(() => this.sessao()?.token ?? null);

  entrar(dados: DadosDeLogin): Observable<Sessao> {
    return this.http.post<Sessao>(`${API_URL}/auth/login`, dados).pipe(tap((sessao) => this.salvar(sessao)));
  }

  cadastrar(dados: DadosDeCadastro): Observable<Sessao> {
    return this.http.post<Sessao>(`${API_URL}/auth/cadastro`, dados).pipe(tap((sessao) => this.salvar(sessao)));
  }

  trocarSenha(senhaAtual: string, novaSenha: string): Observable<void> {
    return this.http.put<void>(`${API_URL}/auth/senha`, { senhaAtual, novaSenha });
  }

  sair(): void {
    sessionStorage.removeItem(CHAVE);
    this.sessao.set(null);
  }

  // O sessionStorage mantém o login ao atualizar a página e o apaga ao fechar a aba.
  private salvar(sessao: Sessao): void {
    sessionStorage.setItem(CHAVE, JSON.stringify(sessao));
    this.sessao.set(sessao);
  }
}

function lerSessaoSalva(): Sessao | null {
  try {
    return JSON.parse(sessionStorage.getItem(CHAVE) ?? 'null');
  } catch {
    return null;
  }
}
