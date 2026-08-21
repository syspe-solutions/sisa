// Mirrors br.com.sisa.triage.adapter.in.web.v1 DTOs on the backend.

export type RiskColorApi = 'RED' | 'ORANGE' | 'YELLOW' | 'GREEN' | 'BLUE';

export interface CreateTriageRequest {
  visitId: string;
  chiefComplaint: string;
  riskColor: RiskColorApi;
  flowchart: string;
  practitionerName: string;
  practitionerLicenseNumber: string;
}

export interface TriageResponse extends CreateTriageRequest {
  id: string;
  /** ISO-8601 local date-time. */
  classifiedAt: string;
}

export interface ApiErrorResponse {
  timestamp: string;
  status: number;
  error: string;
  message: string;
  details: string[];
}
