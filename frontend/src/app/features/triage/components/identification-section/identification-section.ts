import { ChangeDetectionStrategy, Component, input } from '@angular/core';
import { ReactiveFormsModule } from '@angular/forms';

import { Field } from '../../../../shared/ui/field/field';
import { IdentificationGroup } from '../../triage-form';

@Component({
  selector: 'app-identification-section',
  imports: [ReactiveFormsModule, Field],
  templateUrl: './identification-section.html',
  styleUrl: './identification-section.scss',
  changeDetection: ChangeDetectionStrategy.OnPush,
})
export class IdentificationSection {
  readonly group = input.required<IdentificationGroup>();
}
