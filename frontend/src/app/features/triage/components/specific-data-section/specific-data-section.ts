import { ChangeDetectionStrategy, Component, input } from '@angular/core';
import { ReactiveFormsModule } from '@angular/forms';

import { Field } from '../../../../shared/components/field/field';
import { Icon } from '../../../../shared/components/icon/icon';
import { ASSOCIATED_COMPLAINTS_LABELS, SpecificGroup } from '../../models/triage-form';

@Component({
  selector: 'app-specific-data-section',
  imports: [ReactiveFormsModule, Field, Icon],
  templateUrl: './specific-data-section.html',
  styleUrl: './specific-data-section.scss',
  changeDetection: ChangeDetectionStrategy.OnPush,
})
export class SpecificDataSection {
  protected readonly complaintsLabels = ASSOCIATED_COMPLAINTS_LABELS;
  readonly group = input.required<SpecificGroup>();
  readonly show = input.required<boolean>();
}
