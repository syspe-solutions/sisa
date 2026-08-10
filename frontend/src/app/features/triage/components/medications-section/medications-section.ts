import { ChangeDetectionStrategy, Component, inject, input } from '@angular/core';
import { NonNullableFormBuilder, ReactiveFormsModule } from '@angular/forms';

import { Field } from '../../../../shared/ui/field/field';
import { Icon } from '../../../../shared/ui/icon/icon';
import { MedicationsGroup } from '../../triage-form';

@Component({
  selector: 'app-medications-section',
  imports: [ReactiveFormsModule, Field, Icon],
  templateUrl: './medications-section.html',
  styleUrl: './medications-section.scss',
  changeDetection: ChangeDetectionStrategy.OnPush,
})
export class MedicationsSection {
  private readonly fb = inject(NonNullableFormBuilder);
  readonly group = input.required<MedicationsGroup>();

  protected get items() {
    return this.group().controls.items;
  }

  protected add(): void {
    this.items.push(this.fb.group({ name: this.fb.control(''), dose: this.fb.control('') }));
  }

  protected remove(index: number): void {
    this.items.removeAt(index);
  }
}
