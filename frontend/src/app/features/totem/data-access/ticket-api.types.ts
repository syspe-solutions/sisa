// Mirrors br.com.sisa.adapters.inbound.dto.v1 ticket DTOs on the backend.

export interface IssueTicketRequest {
  serviceTypeCode: string;
}

export interface TicketResponse {
  code: string;
  serviceTypeCode: string;
  serviceTypeName: string;
  /** ISO-8601 local date-time. */
  issuedAt: string;
}
