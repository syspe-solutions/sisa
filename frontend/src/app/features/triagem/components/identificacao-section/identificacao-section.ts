import { ChangeDetectionStrategy, Component, input } from '@angular/core';
import { ReactiveFormsModule } from '@angular/forms';
import { MatFormFieldModule } from '@angular/material/form-field';
import { MatInputModule } from '@angular/material/input';
import { MatSelectModule } from '@angular/material/select';

import { IdentificacaoGroup } from '../../triagem-form';

@Component({
  selector: 'app-identificacao-section',
  imports: [ReactiveFormsModule, MatFormFieldModule, MatInputModule, MatSelectModule],
  templateUrl: './identificacao-section.html',
  styleUrl: './identificacao-section.scss',
  changeDetection: ChangeDetectionStrategy.OnPush,
})
export class IdentificacaoSection {
  readonly group = input.required<IdentificacaoGroup>();
}
