import { ChangeDetectionStrategy, Component, DestroyRef, OnInit, inject, input } from '@angular/core';
import { takeUntilDestroyed } from '@angular/core/rxjs-interop';
import { ReactiveFormsModule } from '@angular/forms';
import { MatCheckboxModule } from '@angular/material/checkbox';
import { MatFormFieldModule } from '@angular/material/form-field';
import { MatInputModule } from '@angular/material/input';

import { COMORBIDADE_LABELS, ComorbidadesGroup } from '../../triagem-form';

@Component({
  selector: 'app-comorbidades-section',
  imports: [ReactiveFormsModule, MatCheckboxModule, MatFormFieldModule, MatInputModule],
  templateUrl: './comorbidades-section.html',
  styleUrl: './comorbidades-section.scss',
  changeDetection: ChangeDetectionStrategy.OnPush,
})
export class ComorbidadesSection implements OnInit {
  private readonly destroyRef = inject(DestroyRef);

  protected readonly labels = COMORBIDADE_LABELS;
  readonly group = input.required<ComorbidadesGroup>();

  ngOnInit(): void {
    this.group()
      .controls.nenhuma.valueChanges.pipe(takeUntilDestroyed(this.destroyRef))
      .subscribe((nenhuma) => {
        const { itens, outras } = this.group().controls;
        if (nenhuma) {
          itens.controls.forEach((c) => c.setValue(false));
          outras.setValue('');
          itens.disable();
          outras.disable();
        } else {
          itens.enable();
          outras.enable();
        }
      });
  }
}
