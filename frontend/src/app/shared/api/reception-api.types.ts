// Mirrors br.com.sisa.adapters.inbound.dto reception/service-type DTOs on the backend.

export interface CreateReceptionRequest {
  code: string;
  cpf: string;
  patientName: string;
  age: number;
  sex: string;
  serviceTypeCode: string;
}

export interface VisitResponse {
  id: string;
  patientId: string;
  serviceTypeId: string;
  callCode: string;
  /** ISO-8601 local date-time. */
  arrivedAt: string;
  patientName: string;
  age: number;
  sex: string;
}

export interface ServiceTypeResponse {
  id: string;
  code: string;
  name: string;
}

export interface CreateServiceTypeRequest {
  code: string;
  name: string;
}

export interface ApiErrorResponse {
  timestamp: string;
  status: number;
  error: string;
  message: string;
  details: string[];
}
