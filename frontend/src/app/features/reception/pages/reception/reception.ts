import { DatePipe } from '@angular/common';
import { HttpErrorResponse } from '@angular/common/http';
import { ChangeDetectionStrategy, Component, inject, signal } from '@angular/core';
import { NonNullableFormBuilder, ReactiveFormsModule, Validators } from '@angular/forms';

import { ServiceTypeApi } from '../../../../shared/data-access/service-type-api';
import { ServiceTypeResponse } from '../../../../shared/data-access/service-type-api.types';
import { VisitResponse } from '../../../../shared/data-access/visit-api.types';
import { ApiErrorResponse } from '../../../../shared/utils/api-error';
import { ReceptionApi } from '../../data-access/reception-api';
import { Field } from '../../../../shared/components/field/field';
import { PageHeader } from '../../../../shared/components/page-header/page-header';
import { SectionCard } from '../../../../shared/components/section-card/section-card';
import { ToastService } from '../../../../shared/components/toast/toast.service';

@Component({
  selector: 'app-reception',
  imports: [ReactiveFormsModule, DatePipe, Field, PageHeader, SectionCard],
  templateUrl: './reception.html',
  styleUrl: './reception.scss',
  changeDetection: ChangeDetectionStrategy.OnPush,
})
export class Reception {
  private readonly fb = inject(NonNullableFormBuilder);
  private readonly receptionApi = inject(ReceptionApi);
  private readonly serviceTypeApi = inject(ServiceTypeApi);
  private readonly toast = inject(ToastService);

  protected readonly serviceTypes = signal<ServiceTypeResponse[]>([]);
  protected readonly saving = signal(false);
  protected readonly submitError = signal<string | null>(null);
  protected readonly lastVisit = signal<{ visit: VisitResponse; patientName: string } | null>(null);

  protected readonly form = this.fb.group({
    code: this.fb.control('', [Validators.required, Validators.pattern(/^\d{3}$/)]),
    cpf: this.fb.control('', Validators.required),
    patientName: this.fb.control('', Validators.required),
    age: this.fb.control<number | null>(null, Validators.required),
    sex: this.fb.control('', Validators.required),
    serviceTypeCode: this.fb.control('', Validators.required),
  });

  constructor() {
    this.serviceTypeApi.list().subscribe({
      next: (types) => this.serviceTypes.set(types),
      error: () => this.toast.show('Não foi possível carregar os tipos de atendimento.'),
    });
  }

  protected checkIn(): void {
    if (this.form.invalid) {
      this.form.markAllAsTouched();
      return;
    }

    const value = this.form.getRawValue();
    this.submitError.set(null);
    this.saving.set(true);

    this.receptionApi
      .create({
        code: value.code,
        cpf: value.cpf,
        patientName: value.patientName,
        age: value.age ?? 0,
        sex: value.sex,
        serviceTypeCode: value.serviceTypeCode,
      })
      .subscribe({
        next: (visit) => {
          this.saving.set(false);
          this.lastVisit.set({ visit, patientName: value.patientName });
          this.toast.show(`Ficha ${visit.callCode} emitida com sucesso.`);
          this.form.reset({ serviceTypeCode: value.serviceTypeCode });
        },
        error: (error: HttpErrorResponse) => {
          this.saving.set(false);
          this.submitError.set(this.extractErrorMessage(error));
        },
      });
  }

  protected newCheckIn(): void {
    this.lastVisit.set(null);
    this.form.reset();
  }

  private extractErrorMessage(error: HttpErrorResponse): string {
    if (error.status === 0) {
      return 'Não foi possível conectar ao servidor. Verifique sua conexão e se a API está no ar.';
    }
    const body = error.error as ApiErrorResponse | null;
    if (body?.details?.length) return body.details.join(' — ');
    if (body?.message) return body.message;
    return 'Falha ao emitir a ficha. Tente novamente.';
  }
}
