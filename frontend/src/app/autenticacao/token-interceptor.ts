import { HttpErrorResponse, HttpInterceptorFn } from '@angular/common/http';
import { inject } from '@angular/core';
import { Router } from '@angular/router';
import { catchError, throwError } from 'rxjs';

import { API_URL } from '../api/api-url';
import { AutenticacaoService } from './autenticacao-service';

// Passa por todos os pedidos HTTP. Assim, nenhuma tela precisa lembrar de enviar o token.
export const tokenInterceptor: HttpInterceptorFn = (pedido, continuar) => {
  const autenticacao = inject(AutenticacaoService);
  const router = inject(Router);
  const token = autenticacao.token();

  // O token só pode ir para a nossa API, nunca para outro site.
  if (!token || !pedido.url.startsWith(`${API_URL}/`)) {
    return continuar(pedido);
  }

  const comToken = pedido.clone({ setHeaders: { Authorization: `Bearer ${token}` } });
  return continuar(comToken).pipe(
    catchError((erro: unknown) => {
      // 401 com token significa que ele venceu ou não vale mais.
      if (erro instanceof HttpErrorResponse && erro.status === 401) {
        autenticacao.sair();
        router.navigate(['/entrar'], { queryParams: { motivo: 'expirou' } });
      }
      return throwError(() => erro);
    }),
  );
};
