import { ChangeDetectionStrategy, Component, input, output } from '@angular/core';
import { ReactiveFormsModule } from '@angular/forms';

import { Field } from '../../../../../../shared/components/field/field';
import { Icon } from '../../../../../../shared/components/icon/icon';
import { ClassificationInfo, Cor, ManchesterGroup } from '../../../../models/triage-form';

@Component({
  selector: 'app-final-classification',
  imports: [ReactiveFormsModule, Field, Icon],
  templateUrl: './final-classification.html',
  styleUrl: './final-classification.scss',
  changeDetection: ChangeDetectionStrategy.OnPush,
})
export class FinalClassification {
  readonly group = input.required<ManchesterGroup['controls']['signature']>();
  readonly colorOrder = input.required<Cor[]>();
  readonly classificationInfo = input.required<Record<Cor, ClassificationInfo>>();
  readonly suggestedColor = input.required<Cor | null>();
  readonly finalColor = input.required<Cor | null>();
  readonly signed = input.required<boolean>();
  readonly saving = input.required<boolean>();
  readonly registeredTime = input.required<string | null>();
  readonly signatureCode = input.required<string | null>();
  readonly signatureError = input.required<string | null>();

  readonly selectColor = output<Cor>();
  readonly registerTime = output<void>();
  readonly sign = output<void>();
  readonly reopen = output<void>();
}
