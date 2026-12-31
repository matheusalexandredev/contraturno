import { Aula } from '../aulas/modelos';
import { agruparPorDia } from './inicio';

function aula(id: number, inicio: Date): Aula {
  return {
    id, alunoId: 1, alunoNome: 'Carla', professorNome: null,
    inicio: inicio.toISOString(), fim: inicio.toISOString(), status: 'AGENDADA', observacoes: null,
  };
}

describe('agruparPorDia', () => {
  it('junta aulas do mesmo dia no horário local', () => {
    // 23h e 1h ficam em dias diferentes aqui, mesmo que em UTC sejam o mesmo dia.
    const dias = agruparPorDia([
      aula(1, new Date(2030, 0, 10, 9)),
      aula(2, new Date(2030, 0, 10, 23)),
      aula(3, new Date(2030, 0, 11, 1)),
    ]);

    expect(dias.map((dia) => dia.aulas.map((a) => a.id))).toEqual([[1, 2], [3]]);
  });
});
