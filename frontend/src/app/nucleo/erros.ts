import { HttpErrorResponse } from '@angular/common/http';

export function mensagemDeErro(erro: unknown): string {
  if (erro instanceof HttpErrorResponse && typeof erro.error?.mensagem === 'string') {
    return erro.error.mensagem;
  }
  return 'Não foi possível falar com o servidor. Tente de novo em instantes.';
}
