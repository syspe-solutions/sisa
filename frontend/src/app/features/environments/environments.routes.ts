import { Routes } from '@angular/router';

import { ACCESS } from '../../core/auth/authorities';
import { requireAuthority } from '../../core/guards/auth.guards';

export const ENVIRONMENTS_ROUTES: Routes = [
  {
    path: '',
    canActivate: [requireAuthority(...ACCESS.environments)],
    loadComponent: () => import('./pages/environments/environments').then((m) => m.Environments),
  },
];
