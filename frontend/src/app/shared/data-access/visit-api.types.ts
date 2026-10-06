// Mirrors br.com.sisa.adapters.inbound.dto.v1.VisitResponse on the backend.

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
