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

// O mesmo formato do AulaRequisicao do back-end.
export interface DadosDaAula {
  alunoId: number;
  inicio: string;
  fim: string;
  observacoes: string;
}
