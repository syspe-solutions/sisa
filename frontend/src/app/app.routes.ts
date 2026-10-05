import { Routes } from '@angular/router';

import { Reception } from './features/reception/reception';
import { Triage } from './features/triage/triage';
import { Caller } from './features/caller/caller';
import { SpecialtyTotem } from './features/specialty-totem/specialty-totem';
import { Patients } from './features/patients/patients';
import { ServiceTypes } from './features/service-types/service-types';
import { Users } from './features/users/users';
import { ADMIN, PATIENT_ACCESS } from './shared/auth/authorities';
import { requireAuthority } from './shared/auth/authority.guard';

export const routes: Routes = [
  { path: '', pathMatch: 'full', redirectTo: 'recepcao' },
  { path: 'recepcao', component: Reception },
  { path: 'triagem', component: Triage },
  { path: 'call', component: Caller },
  { path: 'totem', component: SpecialtyTotem },
  { path: 'pacientes', component: Patients, canActivate: [requireAuthority(...PATIENT_ACCESS)] },
  { path: 'usuarios', component: Users, canActivate: [requireAuthority(ADMIN)] },
  { path: 'atendimentos', component: ServiceTypes, canActivate: [requireAuthority(ADMIN)] },
];
