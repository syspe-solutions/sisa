import { Routes } from '@angular/router';

import { guestOnly, requireSession } from '../../core/guards/auth.guards';

/** Sign-in pages. The split-screen AuthLayout wraps them (see app.routes.ts). */
export const AUTH_ROUTES: Routes = [
  {
    path: 'login',
    canActivate: [guestOnly],
    loadComponent: () => import('./pages/login/login').then((m) => m.Login),
  },
  {
    path: 'alterar-senha',
    canActivate: [requireSession],
    loadComponent: () => import('./pages/change-password/change-password').then((m) => m.ChangePassword),
  },
  {
    path: 'sem-acesso',
    canActivate: [requireSession],
    loadComponent: () => import('./pages/no-access/no-access').then((m) => m.NoAccess),
  },
];
