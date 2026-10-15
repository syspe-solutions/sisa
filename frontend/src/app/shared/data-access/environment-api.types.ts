// Mirrors the environment DTOs (adapters.inbound.dto.v1) on the backend.

export type EnvironmentType =
  | 'RECEPTION'
  | 'TRIAGE'
  | 'CONSULTATION_ROOM'
  | 'COLLECTION_ROOM'
  | 'PROCEDURE_ROOM'
  | 'OTHER';

export type RiskColor = 'RED' | 'ORANGE' | 'YELLOW' | 'GREEN' | 'BLUE';

export interface EnvironmentResponse {
  id: string;
  name: string;
  type: EnvironmentType;
  active: boolean;
  /** Service types the environment attends; empty means any of them. */
  serviceTypeIds: string[];
}

export interface CreateEnvironmentRequest {
  name: string;
  type: EnvironmentType;
  serviceTypeIds: string[];
}

export interface UpdateEnvironmentRequest extends CreateEnvironmentRequest {
  active: boolean;
}

export interface QueuedVisitResponse {
  visitId: string;
  callCode: string;
  serviceTypeName: string;
  patientName: string | null;
  /** Null until the patient is triaged. */
  riskColor: RiskColor | null;
  /** The kind of environment the visit was routed to; null while it is not routed anywhere. */
  destination: EnvironmentType | null;
  /** ISO-8601 local date-time. */
  arrivedAt: string;
}
