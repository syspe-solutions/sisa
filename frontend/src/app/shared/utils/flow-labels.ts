import { EnvironmentType, RiskColor } from '../data-access/environment-api.types';
import { MovementType, VisitStatus } from '../data-access/visit-flow-api.types';

export const ENVIRONMENT_TYPES: readonly EnvironmentType[] = [
  'RECEPTION',
  'TRIAGE',
  'CONSULTATION_ROOM',
  'COLLECTION_ROOM',
  'PROCEDURE_ROOM',
  'OTHER',
];

const ENVIRONMENT_TYPE_LABELS: Record<EnvironmentType, string> = {
  RECEPTION: 'Recepção',
  TRIAGE: 'Triagem',
  CONSULTATION_ROOM: 'Consultório',
  COLLECTION_ROOM: 'Sala de coleta',
  PROCEDURE_ROOM: 'Sala de procedimentos',
  OTHER: 'Outro',
};

const VISIT_STATUS_LABELS: Record<VisitStatus, string> = {
  ISSUED: 'Senha emitida',
  WAITING: 'Aguardando',
  CALLED: 'Chamado',
  IN_ATTENDANCE: 'Em atendimento',
  FINISHED: 'Finalizado',
};

const MOVEMENT_LABELS: Record<MovementType, string> = {
  TICKET_ISSUED: 'Senha emitida no totem',
  CHECKED_IN: 'Chegada registrada',
  REGISTERED: 'Cadastro concluído no balcão',
  CALLED: 'Chamado',
  ATTENDANCE_STARTED: 'Atendimento iniciado',
  FORWARDED: 'Encaminhado',
  FINISHED: 'Atendimento finalizado',
};

const RISK_LABELS: Record<RiskColor, string> = {
  RED: 'Vermelho',
  ORANGE: 'Laranja',
  YELLOW: 'Amarelo',
  GREEN: 'Verde',
  BLUE: 'Azul',
};

export const environmentTypeLabel = (type: EnvironmentType): string => ENVIRONMENT_TYPE_LABELS[type];
export const visitStatusLabel = (status: VisitStatus): string => VISIT_STATUS_LABELS[status];
export const movementLabel = (type: MovementType): string => MOVEMENT_LABELS[type];
export const riskLabel = (color: RiskColor): string => RISK_LABELS[color];
