// Os mesmos formatos dos records do back-end.
export type Perfil = 'PROFESSOR' | 'ALUNO';

export interface Usuario {
  id: number;
  nome: string;
  email: string;
  perfil: Perfil;
}

export interface Sessao {
  token: string;
  usuario: Usuario;
}

export interface DadosDeLogin {
  email: string;
  senha: string;
}

export interface DadosDeCadastro extends DadosDeLogin {
  nome: string;
}
