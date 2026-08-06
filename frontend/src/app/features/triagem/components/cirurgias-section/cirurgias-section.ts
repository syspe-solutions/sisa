import { ChangeDetectionStrategy, Component, inject, input } from '@angular/core';
import { NonNullableFormBuilder, ReactiveFormsModule } from '@angular/forms';
import { MatButtonModule } from '@angular/material/button';
import { MatCheckboxModule } from '@angular/material/checkbox';
import { MatFormFieldModule } from '@angular/material/form-field';
import { MatIconModule } from '@angular/material/icon';
import { MatInputModule } from '@angular/material/input';
import { MatTooltipModule } from '@angular/material/tooltip';

import { CirurgiasGroup } from '../../triagem-form';

@Component({
  selector: 'app-cirurgias-section',
  imports: [
    ReactiveFormsModule,
    MatButtonModule,
    MatCheckboxModule,
    MatFormFieldModule,
    MatIconModule,
    MatInputModule,
    MatTooltipModule,
  ],
  templateUrl: './cirurgias-section.html',
  styleUrl: './cirurgias-section.scss',
  changeDetection: ChangeDetectionStrategy.OnPush,
})
export class CirurgiasSection {
  private readonly fb = inject(NonNullableFormBuilder);
  readonly group = input.required<CirurgiasGroup>();

  protected get itens() {
    return this.group().controls.itens;
  }

  protected adicionar(): void {
    this.itens.push(
      this.fb.group({
        tipo: this.fb.control(''),
        descricao: this.fb.control(''),
        data: this.fb.control(''),
      }),
    );
  }

  protected remover(indice: number): void {
    this.itens.removeAt(indice);
  }
}
