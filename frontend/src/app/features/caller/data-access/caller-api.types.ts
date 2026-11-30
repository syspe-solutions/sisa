import { CalledPanelItem } from '../../../shared/data-access/call-api.types';

export type { CalledPanelItem };

export type CalledPanelEvent =
  | { readonly type: 'snapshot'; readonly items: CalledPanelItem[] }
  | { readonly type: 'called'; readonly item: CalledPanelItem };
