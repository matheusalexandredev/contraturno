export interface Aluno {
  id: number;
  nome: string;
  email: string | null;
  telefone: string | null;
  ativo: boolean;
  temLogin: boolean;
}
export interface DadosDoAluno {
  nome: string;
  email: string;
  telefone: string;
}