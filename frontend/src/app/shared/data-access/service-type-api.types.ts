// Mirrors br.com.sisa.adapters.inbound.dto.v1 service-type DTOs on the backend.

export interface ServiceTypeResponse {
  id: string;
  code: string;
  name: string;
}

export interface CreateServiceTypeRequest {
  code: string;
  name: string;
}
