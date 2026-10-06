import { ChangeDetectionStrategy, Component, input } from '@angular/core';

import { Icon } from '../../../../shared/components/icon/icon';
import { NAV_ITEMS, SectionId } from '../../models/triage-form';

@Component({
  selector: 'app-triage-nav',
  imports: [Icon],
  templateUrl: './triage-nav.html',
  styleUrl: './triage-nav.scss',
  changeDetection: ChangeDetectionStrategy.OnPush,
})
export class TriageNav {
  protected readonly navItems = NAV_ITEMS;

  readonly activeSection = input.required<SectionId>();
  readonly sectionTouched = input.required<Record<SectionId, boolean>>();
  readonly progress = input.required<number>();
}
