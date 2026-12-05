import { HttpErrorResponse } from '@angular/common/http';
import { ApiErrorBody } from './models';

const NETWORK_ERROR = 'Não foi possível falar com o Escambo. Verifique sua conexão.';
const GENERIC_ERROR = 'Algo deu errado. Tente novamente em instantes.';

function isApiErrorBody(value: unknown): value is ApiErrorBody {
  return typeof value === 'object' && value !== null && 'message' in value;
}

export function toErrorMessage(error: unknown): string {
  if (!(error instanceof HttpErrorResponse)) {
    return GENERIC_ERROR;
  }
  if (error.status === 0) {
    return NETWORK_ERROR;
  }
  const body: unknown = error.error;
  if (!isApiErrorBody(body)) {
    return GENERIC_ERROR;
  }
  const details = (body.fields ?? []).map((issue) => `${issue.field}: ${issue.message}`);
  return details.length > 0 ? `${body.message} (${details.join('; ')})` : body.message;
}
