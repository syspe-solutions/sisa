import { ChangeDetectionStrategy, Component, inject, input } from '@angular/core';
import { NonNullableFormBuilder, ReactiveFormsModule } from '@angular/forms';

import { Field } from '../../../../shared/components/field/field';
import { Icon } from '../../../../shared/components/icon/icon';
import { SurgeriesGroup } from '../../models/triage-form';

@Component({
  selector: 'app-surgeries-section',
  imports: [ReactiveFormsModule, Field, Icon],
  templateUrl: './surgeries-section.html',
  styleUrl: './surgeries-section.scss',
  changeDetection: ChangeDetectionStrategy.OnPush,
})
export class SurgeriesSection {
  private readonly fb = inject(NonNullableFormBuilder);
  readonly group = input.required<SurgeriesGroup>();

  protected get items() {
    return this.group().controls.items;
  }

  protected add(): void {
    this.items.push(
      this.fb.group({
        type: this.fb.control(''),
        description: this.fb.control(''),
        date: this.fb.control(''),
      }),
    );
  }

  protected remove(index: number): void {
    this.items.removeAt(index);
  }
}
