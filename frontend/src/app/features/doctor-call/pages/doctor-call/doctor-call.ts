import { ChangeDetectionStrategy, Component } from '@angular/core';

import { CallStation } from '../../../../shared/components/call-station/call-station';
import { PageHeader } from '../../../../shared/components/page-header/page-header';
import { SectionCard } from '../../../../shared/components/section-card/section-card';

/** The doctor's screen: calls already-registered, triaged patients in by name. */
@Component({
  selector: 'app-doctor-call',
  imports: [CallStation, PageHeader, SectionCard],
  templateUrl: './doctor-call.html',
  changeDetection: ChangeDetectionStrategy.OnPush,
})
export class DoctorCall {}
