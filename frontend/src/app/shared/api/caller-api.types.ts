// Mirrors the /api/v1/calleds/panel response on the backend.

export interface CalledPanelItem {
  code: string;
  room: string;
  patientName: string;
}

// Mirrors the SSE events sent over /api/v1/calleds/panel: a `snapshot` with
// the current panel right after connecting, then one `called` per check-in.
export type CalledPanelEvent =
  | { readonly type: 'snapshot'; readonly items: CalledPanelItem[] }
  | { readonly type: 'called'; readonly item: CalledPanelItem };
