import { ChangeDetectionStrategy, Component, input } from '@angular/core';
import { ReactiveFormsModule } from '@angular/forms';

import { DiscriminatorGroup, ManchesterGroup } from '../../../../models/triage-form';

@Component({
  selector: 'app-discriminators-panel',
  imports: [ReactiveFormsModule],
  templateUrl: './discriminators-panel.html',
  styleUrl: './discriminators-panel.scss',
  changeDetection: ChangeDetectionStrategy.OnPush,
})
export class DiscriminatorsPanel {
  readonly group = input.required<ManchesterGroup['controls']['discriminators']>();
  readonly groups = input.required<DiscriminatorGroup[]>();
}
