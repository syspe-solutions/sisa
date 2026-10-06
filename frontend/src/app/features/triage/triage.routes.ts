import { Routes } from '@angular/router';

import { ACCESS } from '../../core/auth/authorities';
import { requireAuthority } from '../../core/guards/auth.guards';

export const TRIAGE_ROUTES: Routes = [
  {
    path: '',
    canActivate: [requireAuthority(...ACCESS.triage)],
    loadComponent: () => import('./pages/triage/triage').then((m) => m.Triage),
  },
];
