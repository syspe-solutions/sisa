import { ChangeDetectionStrategy, Component, input } from '@angular/core';
import { ReactiveFormsModule } from '@angular/forms';
import { MatFormFieldModule } from '@angular/material/form-field';
import { MatInputModule } from '@angular/material/input';
import { MatSelectModule } from '@angular/material/select';

import { AnamneseGroup } from '../../triagem-form';

@Component({
  selector: 'app-anamnese-section',
  imports: [ReactiveFormsModule, MatFormFieldModule, MatInputModule, MatSelectModule],
  templateUrl: './anamnese-section.html',
  styleUrl: './anamnese-section.scss',
  changeDetection: ChangeDetectionStrategy.OnPush,
})
export class AnamneseSection {
  readonly group = input.required<AnamneseGroup>();
}
