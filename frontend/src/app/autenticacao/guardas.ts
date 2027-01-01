import { inject } from '@angular/core';
import { CanActivateFn, Router } from '@angular/router';

import { AutenticacaoService } from './autenticacao-service';

// As guardas só decidem qual tela mostrar. Quem protege os dados é o back-end,
// porque qualquer pessoa consegue alterar o código que roda no próprio navegador.
export const somenteLogado: CanActivateFn = () =>
  inject(AutenticacaoService).usuario() ? true : inject(Router).createUrlTree(['/entrar']);

// O aluno que digitar o endereço de uma página do professor volta para o início.
export const somenteProfessor: CanActivateFn = () =>
  inject(AutenticacaoService).usuario()?.perfil === 'PROFESSOR' ? true : inject(Router).createUrlTree(['/']);

export const somenteVisitante: CanActivateFn = () =>
  inject(AutenticacaoService).usuario() ? inject(Router).createUrlTree(['/']) : true;
