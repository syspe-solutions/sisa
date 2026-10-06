import { Routes } from '@angular/router';

import { ACCESS } from '../../core/auth/authorities';
import { requireAuthority } from '../../core/guards/auth.guards';

export const PATIENTS_ROUTES: Routes = [
  {
    path: '',
    canActivate: [requireAuthority(...ACCESS.patients)],
    loadComponent: () => import('./pages/patients/patients').then((m) => m.Patients),
  },
];
