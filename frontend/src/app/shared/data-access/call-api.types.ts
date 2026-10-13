// Mirrors br.com.sisa.application.usecases.reception.CalledPanelList on the backend.

export interface CalledPanelItem {
  code: string;
  room: string;
  /** Null for a ticket called straight off the totem, before reception registers the patient. */
  patientName: string | null;
}
