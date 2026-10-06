import { ChangeDetectionStrategy, Component, inject, signal } from '@angular/core';
import { NonNullableFormBuilder, ReactiveFormsModule, Validators } from '@angular/forms';

import { apiErrorMessage } from '../../../../shared/utils/api-error';
import { ServiceTypeApi } from '../../../../shared/data-access/service-type-api';
import { ServiceTypeResponse } from '../../../../shared/data-access/service-type-api.types';
import { Field } from '../../../../shared/components/field/field';
import { PageHeader } from '../../../../shared/components/page-header/page-header';
import { Icon } from '../../../../shared/components/icon/icon';
import { SectionCard } from '../../../../shared/components/section-card/section-card';
import { ToastService } from '../../../../shared/components/toast/toast.service';

@Component({
  selector: 'app-service-types',
  imports: [ReactiveFormsModule, Field, PageHeader, Icon, SectionCard],
  templateUrl: './service-types.html',
  styleUrl: './service-types.scss',
  changeDetection: ChangeDetectionStrategy.OnPush,
})
export class ServiceTypes {
  private readonly fb = inject(NonNullableFormBuilder);
  private readonly serviceTypeApi = inject(ServiceTypeApi);
  private readonly toast = inject(ToastService);

  protected readonly serviceTypes = signal<ServiceTypeResponse[] | null>(null);
  protected readonly loadError = signal<string | null>(null);
  protected readonly creating = signal(false);
  protected readonly createError = signal<string | null>(null);
  protected readonly editingId = signal<string | null>(null);
  protected readonly confirmingDeleteId = signal<string | null>(null);
  protected readonly busyId = signal<string | null>(null);

  protected readonly createForm = this.fb.group({
    code: this.fb.control('', [Validators.required, Validators.pattern(/^[A-Za-z]{2,20}$/)]),
    name: this.fb.control('', Validators.required),
  });
  protected readonly renameControl = this.fb.control('', Validators.required);

  constructor() {
    this.load();
  }

  protected load(): void {
    this.loadError.set(null);
    this.serviceTypeApi.list().subscribe({
      next: (types) => this.serviceTypes.set(types),
      error: (error) =>
        this.loadError.set(apiErrorMessage(error, 'Não foi possível carregar os tipos de atendimento.')),
    });
  }

  protected create(): void {
    if (this.createForm.invalid) {
      this.createForm.markAllAsTouched();
      return;
    }
    const { code, name } = this.createForm.getRawValue();
    this.creating.set(true);
    this.createError.set(null);
    this.serviceTypeApi.create({ code: code.trim(), name: name.trim() }).subscribe({
      next: (created) => {
        this.creating.set(false);
        this.createForm.reset();
        this.toast.show(`Tipo de atendimento ${created.name} criado.`);
        this.load();
      },
      error: (error) => {
        this.creating.set(false);
        this.createError.set(apiErrorMessage(error, 'Não foi possível criar o tipo de atendimento.'));
      },
    });
  }

  protected startRename(serviceType: ServiceTypeResponse): void {
    this.confirmingDeleteId.set(null);
    this.renameControl.setValue(serviceType.name);
    this.editingId.set(serviceType.id);
  }

  protected cancelRename(): void {
    this.editingId.set(null);
  }

  protected rename(serviceType: ServiceTypeResponse): void {
    const name = this.renameControl.value.trim();
    if (!name) {
      this.renameControl.markAsTouched();
      return;
    }
    this.busyId.set(serviceType.id);
    this.serviceTypeApi.rename(serviceType.id, name).subscribe({
      next: () => {
        this.busyId.set(null);
        this.editingId.set(null);
        this.toast.show('Tipo de atendimento renomeado.');
        this.load();
      },
      error: (error) => {
        this.busyId.set(null);
        this.toast.show(apiErrorMessage(error, 'Não foi possível renomear.'));
      },
    });
  }

  protected askDelete(serviceType: ServiceTypeResponse): void {
    this.editingId.set(null);
    this.confirmingDeleteId.set(serviceType.id);
  }

  protected cancelDelete(): void {
    this.confirmingDeleteId.set(null);
  }

  protected delete(serviceType: ServiceTypeResponse): void {
    this.busyId.set(serviceType.id);
    this.serviceTypeApi.delete(serviceType.id).subscribe({
      next: () => {
        this.busyId.set(null);
        this.confirmingDeleteId.set(null);
        this.toast.show(`Tipo de atendimento ${serviceType.name} removido.`);
        this.load();
      },
      error: (error) => {
        this.busyId.set(null);
        this.confirmingDeleteId.set(null);
        // A 409 here means the service type already has tickets: the API message explains it.
        this.toast.show(apiErrorMessage(error, 'Não foi possível remover o tipo de atendimento.'), 6000);
      },
    });
  }
}
