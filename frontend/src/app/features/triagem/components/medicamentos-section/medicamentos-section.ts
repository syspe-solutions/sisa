import { ChangeDetectionStrategy, Component, inject, input } from '@angular/core';
import { NonNullableFormBuilder, ReactiveFormsModule } from '@angular/forms';
import { MatButtonModule } from '@angular/material/button';
import { MatCheckboxModule } from '@angular/material/checkbox';
import { MatFormFieldModule } from '@angular/material/form-field';
import { MatIconModule } from '@angular/material/icon';
import { MatInputModule } from '@angular/material/input';
import { MatTooltipModule } from '@angular/material/tooltip';

import { MedicamentosGroup } from '../../triagem-form';

@Component({
  selector: 'app-medicamentos-section',
  imports: [
    ReactiveFormsModule,
    MatButtonModule,
    MatCheckboxModule,
    MatFormFieldModule,
    MatIconModule,
    MatInputModule,
    MatTooltipModule,
  ],
  templateUrl: './medicamentos-section.html',
  styleUrl: './medicamentos-section.scss',
  changeDetection: ChangeDetectionStrategy.OnPush,
})
export class MedicamentosSection {
  private readonly fb = inject(NonNullableFormBuilder);
  readonly group = input.required<MedicamentosGroup>();

  protected get itens() {
    return this.group().controls.itens;
  }

  protected adicionar(): void {
    this.itens.push(this.fb.group({ nome: this.fb.control(''), dose: this.fb.control('') }));
  }

  protected remover(indice: number): void {
    this.itens.removeAt(indice);
  }
}
