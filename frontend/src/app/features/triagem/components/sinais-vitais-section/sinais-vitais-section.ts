import {
  ChangeDetectionStrategy,
  Component,
  DestroyRef,
  OnInit,
  computed,
  inject,
  input,
  signal,
} from '@angular/core';
import { takeUntilDestroyed } from '@angular/core/rxjs-interop';
import { ReactiveFormsModule } from '@angular/forms';
import { MatFormFieldModule } from '@angular/material/form-field';
import { MatIconModule } from '@angular/material/icon';
import { MatInputModule } from '@angular/material/input';
import { MatTooltipModule } from '@angular/material/tooltip';

import { VitaisGroup } from '../../triagem-form';

@Component({
  selector: 'app-sinais-vitais-section',
  imports: [ReactiveFormsModule, MatFormFieldModule, MatInputModule, MatIconModule, MatTooltipModule],
  templateUrl: './sinais-vitais-section.html',
  styleUrl: './sinais-vitais-section.scss',
  changeDetection: ChangeDetectionStrategy.OnPush,
})
export class SinaisVitaisSection implements OnInit {
  private readonly destroyRef = inject(DestroyRef);

  readonly group = input.required<VitaisGroup>();

  private readonly valores = signal<ReturnType<VitaisGroup['getRawValue']>>({
    pas: null,
    pad: null,
    fc: null,
    fr: null,
    temp: null,
    spo2: null,
    glicemia: null,
  });

  protected readonly flags = computed(() => {
    const v = this.valores();
    return {
      pas: v.pas !== null && (v.pas < 90 || v.pas > 140),
      pad: v.pad !== null && (v.pad < 60 || v.pad > 90),
      fc: v.fc !== null && (v.fc < 60 || v.fc > 100),
      fr: v.fr !== null && (v.fr < 12 || v.fr > 20),
      temp: v.temp !== null && (v.temp < 35.5 || v.temp > 37.8),
      spo2: v.spo2 !== null && v.spo2 < 95,
      glicemia: v.glicemia !== null && (v.glicemia < 70 || v.glicemia > 180),
    };
  });

  ngOnInit(): void {
    const grupo = this.group();
    this.valores.set(grupo.getRawValue());
    grupo.valueChanges.pipe(takeUntilDestroyed(this.destroyRef)).subscribe(() => {
      this.valores.set(grupo.getRawValue());
    });
  }
}
