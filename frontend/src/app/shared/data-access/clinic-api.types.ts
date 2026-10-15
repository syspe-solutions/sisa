// Mirrors ClinicResponse and UpdateClinicRequest (adapters.inbound.dto.v1) on the backend.

export interface ClinicResponse {
  name: string;
  cnpj: string | null;
  cnes: string | null;
}

export interface UpdateClinicRequest {
  name: string;
  cnpj: string | null;
  cnes: string | null;
}
