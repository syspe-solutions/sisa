import { ChangeDetectionStrategy, Component, inject, input } from '@angular/core';
import { NonNullableFormBuilder, ReactiveFormsModule } from '@angular/forms';

import { Field } from '../../../../shared/components/field/field';
import { Icon } from '../../../../shared/components/icon/icon';
import { AllergiesGroup } from '../../models/triage-form';

@Component({
  selector: 'app-allergies-section',
  imports: [ReactiveFormsModule, Field, Icon],
  templateUrl: './allergies-section.html',
  styleUrl: './allergies-section.scss',
  changeDetection: ChangeDetectionStrategy.OnPush,
})
export class AllergiesSection {
  private readonly fb = inject(NonNullableFormBuilder);
  readonly group = input.required<AllergiesGroup>();

  protected get items() {
    return this.group().controls.items;
  }

  protected add(): void {
    this.items.push(this.fb.group({ allergy: this.fb.control(''), reaction: this.fb.control('') }));
  }

  protected remove(index: number): void {
    this.items.removeAt(index);
  }
}
