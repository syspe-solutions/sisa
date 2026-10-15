// Mirrors br.com.sisa.adapters.inbound.dto.v1 patient DTOs on the backend.

export interface PatientRequest {
  cpf: string;
  patientName: string;
  age: number;
  sex: string;
}

export interface PatientResponse extends PatientRequest {
  id: string;
}
