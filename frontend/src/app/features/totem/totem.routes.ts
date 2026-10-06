import { Routes } from '@angular/router';

/** The ticket kiosk: public, no layout. */
export const TOTEM_ROUTES: Routes = [
  { path: '', loadComponent: () => import('./pages/totem/totem').then((m) => m.Totem) },
];
