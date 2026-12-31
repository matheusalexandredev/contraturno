import { HttpErrorResponse } from '@angular/common/http';
import { FormGroup } from '@angular/forms';

export interface ErroDaApi {
  mensagem: string;
  campos: Record<string, string>;
}

// Transforma o erro do HttpClient em algo que a tela consegue mostrar.
// O back-end envia a mensagem em "detail" e os problemas de cada campo em "campos".
export function lerErro(erro: unknown): ErroDaApi {
  if (erro instanceof HttpErrorResponse) {
    if (erro.status === 0) {
      return { mensagem: 'Não foi possível falar com o servidor. Confira se a API está ligada.', campos: {} };
    }
    if (erro.status < 500 && erro.error?.detail) {
      return { mensagem: erro.error.detail, campos: erro.error.campos ?? {} };
    }
  }
  return { mensagem: 'Algo deu errado no servidor. Tente de novo em instantes.', campos: {} };
}

// Coloca cada problema informado pelo back-end embaixo do campo certo.
export function mostrarErrosNosCampos(formulario: FormGroup, campos: Record<string, string>): void {
  for (const [nome, mensagem] of Object.entries(campos)) {
    formulario.get(nome)?.setErrors({ api: mensagem });
  }
}
