import { ChangeDetectionStrategy, Component, DestroyRef, OnInit, inject, input } from '@angular/core';
import { takeUntilDestroyed } from '@angular/core/rxjs-interop';
import { ReactiveFormsModule } from '@angular/forms';

import { Field } from '../../../../shared/components/field/field';
import { COMORBIDITY_LABELS, ComorbiditiesGroup } from '../../models/triage-form';

@Component({
  selector: 'app-comorbidities-section',
  imports: [ReactiveFormsModule, Field],
  templateUrl: './comorbidities-section.html',
  styleUrl: './comorbidities-section.scss',
  changeDetection: ChangeDetectionStrategy.OnPush,
})
export class ComorbiditiesSection implements OnInit {
  private readonly destroyRef = inject(DestroyRef);

  protected readonly labels = COMORBIDITY_LABELS;
  readonly group = input.required<ComorbiditiesGroup>();

  ngOnInit(): void {
    this.group()
      .controls.none.valueChanges.pipe(takeUntilDestroyed(this.destroyRef))
      .subscribe((none) => {
        const { items, other } = this.group().controls;
        if (none) {
          items.controls.forEach((c) => c.setValue(false));
          other.setValue('');
          items.disable();
          other.disable();
        } else {
          items.enable();
          other.enable();
        }
      });
  }
}
