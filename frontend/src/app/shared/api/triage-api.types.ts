// Mirrors br.com.sisa.triagem.adapter.in.web.v1 DTOs on the backend.

export type CorApi = 'VERMELHO' | 'LARANJA' | 'AMARELO' | 'VERDE' | 'AZUL';

export interface CreateTriageRequest {
  pacienteNome: string;
  numeroAtendimento: string;
  idade: number;
  sexo: string;
  /** ISO-8601 local date-time, e.g. "2026-08-09T14:30:00". */
  chegadaEm: string;
  queixaPrincipal: string;
  classificacaoCor: CorApi;
  fluxograma: string;
  profissionalNome: string;
  profissionalCoren: string;
}

export interface TriageResponse extends CreateTriageRequest {
  id: string;
  /** ISO-8601 local date-time. */
  classificadaEm: string;
}

export interface ApiErrorResponse {
  timestamp: string;
  status: number;
  error: string;
  message: string;
  details: string[];
}
