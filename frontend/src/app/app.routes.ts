import { Routes } from '@angular/router';

import { landingGuard } from './core/guards/auth.guards';
import { AuthLayout } from './layout/auth-layout/auth-layout';
import { MainLayout } from './layout/main-layout/main-layout';

export const routes: Routes = [
  // The root sends each person to the first screen that suits their role (or to sign in).
  { path: '', pathMatch: 'full', canActivate: [landingGuard], children: [] },

  // Sign-in pages share the split-screen layout.
  {
    path: '',
    component: AuthLayout,
    loadChildren: () => import('./features/auth/auth.routes').then((m) => m.AUTH_ROUTES),
  },

  // The app proper: sidebar + content. Each feature guards its own routes by role.
  {
    path: '',
    component: MainLayout,
    children: [
      {
        path: 'recepcao',
        loadChildren: () => import('./features/reception/reception.routes').then((m) => m.RECEPTION_ROUTES),
      },
      {
        path: 'balcao',
        loadChildren: () =>
          import('./features/counter-call/counter-call.routes').then((m) => m.COUNTER_CALL_ROUTES),
      },
      {
        path: 'triagem',
        loadChildren: () => import('./features/triage/triage.routes').then((m) => m.TRIAGE_ROUTES),
      },
      {
        path: 'medico',
        loadChildren: () => import('./features/doctor-call/doctor-call.routes').then((m) => m.DOCTOR_CALL_ROUTES),
      },
      {
        path: 'pacientes',
        loadChildren: () => import('./features/patients/patients.routes').then((m) => m.PATIENTS_ROUTES),
      },
      {
        path: 'usuarios',
        loadChildren: () => import('./features/users/users.routes').then((m) => m.USERS_ROUTES),
      },
      {
        path: 'atendimentos',
        loadChildren: () =>
          import('./features/service-types/service-types.routes').then((m) => m.SERVICE_TYPES_ROUTES),
      },
      {
        path: 'ambientes',
        loadChildren: () => import('./features/environments/environments.routes').then((m) => m.ENVIRONMENTS_ROUTES),
      },
      {
        path: 'clinica',
        loadChildren: () => import('./features/clinic/clinic.routes').then((m) => m.CLINIC_ROUTES),
      },
    ],
  },

  // Public screens: the waiting-room TV panel and the totem kiosk. No layout.
  {
    path: 'call',
    loadChildren: () => import('./features/caller/caller.routes').then((m) => m.CALLER_ROUTES),
  },
  {
    path: 'totem',
    loadChildren: () => import('./features/totem/totem.routes').then((m) => m.TOTEM_ROUTES),
  },

  { path: '**', redirectTo: '' },
];
