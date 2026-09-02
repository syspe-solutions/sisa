import { Routes } from '@angular/router';

import { Reception } from './features/reception/reception';
import { Triage } from './features/triage/triage';
import { Caller } from './features/caller/caller';
import { SpecialtyTotem } from './features/specialty-totem/specialty-totem';

export const routes: Routes = [
  { path: '', pathMatch: 'full', redirectTo: 'recepcao' },
  { path: 'recepcao', component: Reception },
  { path: 'triagem', component: Triage },
  { path: 'call', component: Caller },
  { path: 'totem', component: SpecialtyTotem },
];
