import { Routes } from '@angular/router';

import { somenteLogado, somenteProfessor, somenteVisitante } from './autenticacao/guardas';

// O loadComponent baixa o código de cada tela só quando ela é aberta.
export const routes: Routes = [
  {
    path: 'entrar',
    title: 'Entrar | Contraturno',
    canActivate: [somenteVisitante],
    loadComponent: () => import('./autenticacao/entrar/entrar').then((m) => m.Entrar),
  },
  {
    path: 'cadastro',
    title: 'Criar conta | Contraturno',
    canActivate: [somenteVisitante],
    loadComponent: () => import('./autenticacao/cadastro/cadastro').then((m) => m.Cadastro),
  },
  {
    // Tudo aqui dentro exige login e aparece com o menu no topo.
    path: '',
    canActivate: [somenteLogado],
    loadComponent: () => import('./layout/layout').then((m) => m.Layout),
    children: [
      {
        path: '',
        title: 'Início | Contraturno',
        loadComponent: () => import('./inicio/inicio').then((m) => m.Inicio),
      },
      {
        path: 'alunos',
        title: 'Alunos | Contraturno',
        canActivate: [somenteProfessor],
        loadComponent: () => import('./alunos/alunos').then((m) => m.Alunos),
      },
      {
        path: 'conta',
        title: 'Minha conta | Contraturno',
        loadComponent: () => import('./conta/conta').then((m) => m.Conta),
      },
      {
        path: 'agenda',
        title: 'Agenda | Contraturno',
        loadComponent: () => import('./agenda/agenda').then((m) => m.Agenda),
      },
    ],
  },
  { path: '**', redirectTo: '' },
];
