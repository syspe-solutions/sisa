import { ChangeDetectionStrategy, Component } from '@angular/core';

import { CallStation } from '../../../../shared/components/call-station/call-station';
import { PageHeader } from '../../../../shared/components/page-header/page-header';
import { SectionCard } from '../../../../shared/components/section-card/section-card';

/** The counter's screen: calls totem tickets up by their code, before the person is registered. */
@Component({
  selector: 'app-counter-call',
  imports: [CallStation, PageHeader, SectionCard],
  templateUrl: './counter-call.html',
  changeDetection: ChangeDetectionStrategy.OnPush,
})
export class CounterCall {}
