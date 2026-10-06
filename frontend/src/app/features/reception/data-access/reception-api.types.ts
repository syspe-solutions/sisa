// Mirrors br.com.sisa.adapters.inbound.dto.v1.CreateReceptionRequest on the backend.

export interface CreateReceptionRequest {
  code: string;
  cpf: string;
  patientName: string;
  age: number;
  sex: string;
  serviceTypeCode: string;
}
