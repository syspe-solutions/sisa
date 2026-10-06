import { ChangeDetectionStrategy, Component, input, output } from '@angular/core';
import { ReactiveFormsModule } from '@angular/forms';

import { Field } from '../../../../shared/components/field/field';
import {
  CLASSIFICATION_INFO,
  COLOR_ORDER,
  Cor,
  DISCRIMINATOR_GROUPS,
  FLOWCHART_OPTIONS,
  ManchesterGroup,
} from '../../models/triage-form';
import { FinalClassification } from './components/final-classification/final-classification';
import { DiscriminatorsPanel } from './components/discriminators-panel/discriminators-panel';

@Component({
  selector: 'app-classification-section',
  imports: [ReactiveFormsModule, Field, DiscriminatorsPanel, FinalClassification],
  templateUrl: './classification-section.html',
  styleUrl: './classification-section.scss',
  changeDetection: ChangeDetectionStrategy.OnPush,
})
export class ClassificationSection {
  protected readonly colorOrder = COLOR_ORDER;
  protected readonly classificationInfo = CLASSIFICATION_INFO;
  protected readonly discriminatorGroups = DISCRIMINATOR_GROUPS;
  protected readonly flowchartOptions = FLOWCHART_OPTIONS;

  readonly group = input.required<ManchesterGroup>();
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
