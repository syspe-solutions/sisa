import { CalledPanelItem } from '../../../shared/data-access/call-api.types';

export type { CalledPanelItem };

// Mirrors the SSE events sent over /api/v1/calleds/panel: a `snapshot` with
// the current panel right after connecting, then one `called` per check-in.
export type CalledPanelEvent =
  | { readonly type: 'snapshot'; readonly items: CalledPanelItem[] }
  | { readonly type: 'called'; readonly item: CalledPanelItem };
