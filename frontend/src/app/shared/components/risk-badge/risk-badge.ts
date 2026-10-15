import { ChangeDetectionStrategy, Component, computed, input } from '@angular/core';

import { RiskColor } from '../../data-access/environment-api.types';
import { riskLabel } from '../../utils/flow-labels';

/** The Manchester risk colour of a triaged patient, as a pill. */
@Component({
  selector: 'app-risk-badge',
  template: `<span [class]="'risk-badge risk-badge--' + modifier()">{{ label() }}</span>`,
  styleUrl: './risk-badge.scss',
  changeDetection: ChangeDetectionStrategy.OnPush,
})
export class RiskBadge {
  readonly color = input.required<RiskColor>();

  protected readonly modifier = computed(() => this.color().toLowerCase());
  protected readonly label = computed(() => riskLabel(this.color()));
}
