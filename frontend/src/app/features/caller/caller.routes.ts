import { Routes } from '@angular/router';

/** The waiting-room TV panel: public, no layout. */
export const CALLER_ROUTES: Routes = [
  { path: '', loadComponent: () => import('./pages/caller/caller').then((m) => m.Caller) },
];
