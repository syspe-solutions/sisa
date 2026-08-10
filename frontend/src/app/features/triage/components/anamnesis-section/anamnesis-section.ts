import { ChangeDetectionStrategy, Component, input } from '@angular/core';
import { ReactiveFormsModule } from '@angular/forms';

import { Field } from '../../../../shared/ui/field/field';
import { AnamnesisGroup } from '../../triage-form';

@Component({
  selector: 'app-anamnesis-section',
  imports: [ReactiveFormsModule, Field],
  templateUrl: './anamnesis-section.html',
  styleUrl: './anamnesis-section.scss',
  changeDetection: ChangeDetectionStrategy.OnPush,
})
export class AnamnesisSection {
  readonly group = input.required<AnamnesisGroup>();
}
