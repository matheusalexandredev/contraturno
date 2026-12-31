import { HttpClient } from '@angular/common/http';
import { Injectable, inject } from '@angular/core';
import { Observable } from 'rxjs';

import { API_URL } from '../api/api-url';
import { Aula } from './modelos';

// Cada área do sistema tem um serviço que conversa com a API. As telas não fazem pedidos direto.
@Injectable({ providedIn: 'root' })
export class AulaService {
  private readonly http = inject(HttpClient);

  listar(de: Date, ate: Date): Observable<Aula[]> {
    return this.http.get<Aula[]>(`${API_URL}/aulas`, {
      params: { de: de.toISOString(), ate: ate.toISOString() },
    });
  }
}
