import { ChangeDetectionStrategy, Component, inject, signal } from '@angular/core';
import { NonNullableFormBuilder, ReactiveFormsModule, Validators } from '@angular/forms';

import { ClinicApi } from '../../../../shared/data-access/clinic-api';
import { ClinicResponse } from '../../../../shared/data-access/clinic-api.types';
import { Field } from '../../../../shared/components/field/field';
import { PageHeader } from '../../../../shared/components/page-header/page-header';
import { SectionCard } from '../../../../shared/components/section-card/section-card';
import { ToastService } from '../../../../shared/components/toast/toast.service';
import { apiErrorMessage } from '../../../../shared/utils/api-error';

/** Admin screen for the clinic this installation serves (name, CNPJ and CNES). */
@Component({
  selector: 'app-clinic',
  imports: [ReactiveFormsModule, Field, PageHeader, SectionCard],
  templateUrl: './clinic.html',
  styleUrl: './clinic.scss',
  changeDetection: ChangeDetectionStrategy.OnPush,
})
export class Clinic {
  private readonly fb = inject(NonNullableFormBuilder);
  private readonly clinicApi = inject(ClinicApi);
  private readonly toast = inject(ToastService);

  protected readonly loaded = signal(false);
  protected readonly loadError = signal<string | null>(null);
  protected readonly saving = signal(false);
  protected readonly saveError = signal<string | null>(null);

  protected readonly form = this.fb.group({
    name: this.fb.control('', [Validators.required, Validators.maxLength(255)]),
    cnpj: this.fb.control(''),
    cnes: this.fb.control(''),
  });

  constructor() {
    this.clinicApi.get().subscribe({
      next: (clinic) => {
        this.fill(clinic);
        this.loaded.set(true);
      },
      error: (error) => this.loadError.set(apiErrorMessage(error, 'Não foi possível carregar os dados da clínica.')),
    });
  }

  protected save(): void {
    if (this.form.invalid) {
      this.form.markAllAsTouched();
      return;
    }
    const { name, cnpj, cnes } = this.form.getRawValue();
    this.saving.set(true);
    this.saveError.set(null);
    this.clinicApi.update({ name: name.trim(), cnpj: cnpj.trim() || null, cnes: cnes.trim() || null }).subscribe({
      next: (clinic) => {
        this.saving.set(false);
        this.fill(clinic);
        this.toast.show('Dados da clínica salvos.');
      },
      error: (error) => {
        this.saving.set(false);
        this.saveError.set(apiErrorMessage(error, 'Não foi possível salvar os dados da clínica.'));
      },
    });
  }

  private fill(clinic: ClinicResponse): void {
    this.form.reset({ name: clinic.name, cnpj: clinic.cnpj ?? '', cnes: clinic.cnes ?? '' });
  }
}
