import { ChangeDetectionStrategy, Component, input } from '@angular/core';
import { ReactiveFormsModule } from '@angular/forms';
import { MatCardModule } from '@angular/material/card';
import { MatCheckboxModule } from '@angular/material/checkbox';
import { MatFormFieldModule } from '@angular/material/form-field';
import { MatIconModule } from '@angular/material/icon';
import { MatInputModule } from '@angular/material/input';
import { MatRadioModule } from '@angular/material/radio';

import { EspecificoGroup, QUEIXAS_ASSOCIADAS_LABELS } from '../../triagem-form';

@Component({
  selector: 'app-dados-especificos-section',
  imports: [
    ReactiveFormsModule,
    MatCardModule,
    MatCheckboxModule,
    MatFormFieldModule,
    MatIconModule,
    MatInputModule,
    MatRadioModule,
  ],
  templateUrl: './dados-especificos-section.html',
  styleUrl: './dados-especificos-section.scss',
  changeDetection: ChangeDetectionStrategy.OnPush,
})
export class DadosEspecificosSection {
  protected readonly queixasLabels = QUEIXAS_ASSOCIADAS_LABELS;
  readonly group = input.required<EspecificoGroup>();
  readonly mostrar = input.required<boolean>();
}
