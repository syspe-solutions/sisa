import { Routes } from '@angular/router';

import { ACCESS } from '../../core/auth/authorities';
import { requireAuthority } from '../../core/guards/auth.guards';

export const RECEPTION_ROUTES: Routes = [
  {
    path: '',
    canActivate: [requireAuthority(...ACCESS.reception)],
    loadComponent: () => import('./pages/reception/reception').then((m) => m.Reception),
  },
];
