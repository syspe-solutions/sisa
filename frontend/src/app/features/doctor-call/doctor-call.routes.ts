import { Routes } from '@angular/router';

import { ACCESS } from '../../core/auth/authorities';
import { requireAuthority } from '../../core/guards/auth.guards';

export const DOCTOR_CALL_ROUTES: Routes = [
  {
    path: '',
    canActivate: [requireAuthority(...ACCESS.doctorCall)],
    loadComponent: () => import('./pages/doctor-call/doctor-call').then((m) => m.DoctorCall),
  },
];
