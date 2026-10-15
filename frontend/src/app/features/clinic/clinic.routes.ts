import { Routes } from '@angular/router';

import { ACCESS } from '../../core/auth/authorities';
import { requireAuthority } from '../../core/guards/auth.guards';

export const CLINIC_ROUTES: Routes = [
  {
    path: '',
    canActivate: [requireAuthority(...ACCESS.clinic)],
    loadComponent: () => import('./pages/clinic/clinic').then((m) => m.Clinic),
  },
];
