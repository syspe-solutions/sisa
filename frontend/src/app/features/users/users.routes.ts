import { Routes } from '@angular/router';

import { ACCESS } from '../../core/auth/authorities';
import { requireAuthority } from '../../core/guards/auth.guards';

export const USERS_ROUTES: Routes = [
  {
    path: '',
    canActivate: [requireAuthority(...ACCESS.users)],
    loadComponent: () => import('./pages/users/users').then((m) => m.Users),
  },
];
