import { Routes } from '@angular/router';

import { ACCESS } from '../../core/auth/authorities';
import { requireAuthority } from '../../core/guards/auth.guards';

export const COUNTER_CALL_ROUTES: Routes = [
  {
    path: '',
    canActivate: [requireAuthority(...ACCESS.counterCall)],
    loadComponent: () => import('./pages/counter-call/counter-call').then((m) => m.CounterCall),
  },
];
