import { Component } from '@angular/core';

// A parte igual das telas de entrar e de cadastro. O formulário entra no <ng-content>.
@Component({
  selector: 'app-moldura-de-acesso',
  templateUrl: './moldura-de-acesso.html',
  styleUrl: './moldura-de-acesso.css',
})
export class MolduraDeAcesso {
  protected readonly dias = ['seg', 'ter', 'qua', 'qui', 'sex'];

  // Exemplo desenhado na lateral: coluna é o dia, linha é o horário a partir das 13h.
  protected readonly aulas = [
    { coluna: 1, linha: 2, duracao: 1, aluno: 'Carla' },
    { coluna: 2, linha: 1, duracao: 2, aluno: 'Pedro' },
    { coluna: 3, linha: 3, duracao: 1, aluno: 'Lucas' },
    { coluna: 4, linha: 2, duracao: 1, aluno: 'Carla' },
    { coluna: 5, linha: 4, duracao: 1, aluno: 'Bia' },
  ];
}
