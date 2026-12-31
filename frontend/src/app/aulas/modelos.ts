export type StatusAula = 'AGENDADA' | 'REALIZADA' | 'CANCELADA';

export interface Aula {
  id: number;
  alunoId: number;
  alunoNome: string;
  professorNome: string | null; // só vem preenchido para o aluno
  inicio: string; // em UTC; a tela mostra no horário local
  fim: string;
  status: StatusAula;
  observacoes: string | null;
}
