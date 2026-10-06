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

import { Field } from '../../../../shared/components/field/field';
import { VitalsGroup } from '../../models/triage-form';

@Component({
  selector: 'app-vital-signs-section',
  imports: [ReactiveFormsModule, Field],
  templateUrl: './vital-signs-section.html',
  styleUrl: './vital-signs-section.scss',
  changeDetection: ChangeDetectionStrategy.OnPush,
})
export class VitalSignsSection implements OnInit {
  private readonly destroyRef = inject(DestroyRef);

  readonly group = input.required<VitalsGroup>();

  private readonly values = signal<ReturnType<VitalsGroup['getRawValue']>>({
    sbp: null,
    dbp: null,
    hr: null,
    rr: null,
    temp: null,
    spo2: null,
    glucose: null,
  });

  protected readonly flags = computed(() => {
    const v = this.values();
    return {
      sbp: v.sbp !== null && (v.sbp < 90 || v.sbp > 140),
      dbp: v.dbp !== null && (v.dbp < 60 || v.dbp > 90),
      hr: v.hr !== null && (v.hr < 60 || v.hr > 100),
      rr: v.rr !== null && (v.rr < 12 || v.rr > 20),
      temp: v.temp !== null && (v.temp < 35.5 || v.temp > 37.8),
      spo2: v.spo2 !== null && v.spo2 < 95,
      glucose: v.glucose !== null && (v.glucose < 70 || v.glucose > 180),
    };
  });

  ngOnInit(): void {
    const group = this.group();
    this.values.set(group.getRawValue());
    group.valueChanges.pipe(takeUntilDestroyed(this.destroyRef)).subscribe(() => {
      this.values.set(group.getRawValue());
    });
  }
}
