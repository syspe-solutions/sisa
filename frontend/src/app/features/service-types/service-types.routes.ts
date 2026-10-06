import { Routes } from '@angular/router';

import { ACCESS } from '../../core/auth/authorities';
import { requireAuthority } from '../../core/guards/auth.guards';

export const SERVICE_TYPES_ROUTES: Routes = [
  {
    path: '',
    canActivate: [requireAuthority(...ACCESS.serviceTypes)],
    loadComponent: () => import('./pages/service-types/service-types').then((m) => m.ServiceTypes),
  },
];
