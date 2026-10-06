import { HttpErrorResponse } from '@angular/common/http';

// Mirrors br.com.sisa.infrastructure.config.exceptions.ApiErrorResponse on the backend.
export interface ApiErrorResponse {
  timestamp: string;
  status: number;
  error: string;
  message: string;
  details: string[];
}

/** Turns a failed API call into one user-facing sentence. The server's own message wins when it sent one. */
export function apiErrorMessage(error: unknown, fallback: string): string {
  if (!(error instanceof HttpErrorResponse)) return fallback;
  // status 0 means the request never reached a server (network error, CORS block, timeout).
  if (error.status === 0) return 'Não foi possível conectar ao servidor. Verifique sua conexão.';

  const body = error.error as ApiErrorResponse | null;
  if (body?.details?.length) return body.details.join(' — ');
  if (body?.message) return body.message;

  if (error.status === 401) return 'Sua sessão expirou. Entre novamente.';
  if (error.status === 403) return 'Você não tem permissão para esta ação.';
  return fallback;
}
