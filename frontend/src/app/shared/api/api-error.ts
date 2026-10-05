import { HttpErrorResponse } from '@angular/common/http';

import { ApiErrorResponse } from './reception-api.types';

/** Turns a failed API call into one user-facing sentence. */
export function apiErrorMessage(error: unknown, fallback: string): string {
  if (!(error instanceof HttpErrorResponse)) return fallback;
  // status 0 means the request never reached a server (network error, CORS block, timeout).
  if (error.status === 0) return 'Não foi possível conectar ao servidor. Verifique sua conexão.';
  if (error.status === 401) return 'Sua sessão expirou. Entre novamente.';
  if (error.status === 403) return 'Você não tem permissão para esta ação.';
  const body = error.error as ApiErrorResponse | null;
  if (body?.details?.length) return body.details.join(' — ');
  return body?.message ?? fallback;
}
