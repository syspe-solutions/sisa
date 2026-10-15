// Mirrors VisitFlowResponse and JourneyStepResponse (adapters.inbound.dto.v1) on the backend.
import { EnvironmentType } from './environment-api.types';

export type VisitStatus = 'ISSUED' | 'WAITING' | 'CALLED' | 'IN_ATTENDANCE' | 'FINISHED';

export type MovementType =
  | 'TICKET_ISSUED'
  | 'CHECKED_IN'
  | 'REGISTERED'
  | 'CALLED'
  | 'ATTENDANCE_STARTED'
  | 'FORWARDED'
  | 'FINISHED';

export interface VisitFlowResponse {
  id: string;
  callCode: string;
  status: VisitStatus;
  destination: EnvironmentType | null;
  calledEnvironmentId: string | null;
  patientName: string | null;
}

export interface JourneyStepResponse {
  type: MovementType;
  /** ISO-8601 local date-time. */
  occurredAt: string;
  environmentId: string | null;
  environmentName: string | null;
  destination: EnvironmentType | null;
  secondsSincePrevious: number;
}
