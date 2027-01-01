import { HttpClient } from '@angular/common/http';
import { Injectable, inject } from '@angular/core';
import { Observable } from 'rxjs';

import { API_URL } from '../api/api-url';
import { Aluno, DadosDoAluno } from './modelos';

@Injectable({ providedIn: 'root' })
export class AlunoService {
  private readonly http = inject(HttpClient);

  listar(): Observable<Aluno[]> {
    return this.http.get<Aluno[]>(`${API_URL}/alunos`);
  }

  cadastrar(dados: DadosDoAluno): Observable<Aluno> {
    return this.http.post<Aluno>(`${API_URL}/alunos`, dados);
  }

  alterarAtivo(id: number, ativo: boolean): Observable<Aluno> {
    return this.http.patch<Aluno>(`${API_URL}/alunos/${id}/ativo`, { ativo });
  }

  criarLogin(id: number, email: string, senha: string): Observable<Aluno> {
    return this.http.post<Aluno>(`${API_URL}/alunos/${id}/login`, { email, senha });
  }

  atualizar(id: number, dados: DadosDoAluno): Observable<Aluno> {
    return this.http.put<Aluno>(`${API_URL}/alunos/${id}`, dados);
  }
}
