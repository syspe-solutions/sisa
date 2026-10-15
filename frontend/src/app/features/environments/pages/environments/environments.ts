import { ChangeDetectionStrategy, Component, computed, inject, signal } from '@angular/core';
import { NonNullableFormBuilder, ReactiveFormsModule, Validators } from '@angular/forms';
import { forkJoin } from 'rxjs';

import { EnvironmentApi } from '../../../../shared/data-access/environment-api';
import { EnvironmentResponse, EnvironmentType } from '../../../../shared/data-access/environment-api.types';
import { ServiceTypeApi } from '../../../../shared/data-access/service-type-api';
import { ServiceTypeResponse } from '../../../../shared/data-access/service-type-api.types';
import { Field } from '../../../../shared/components/field/field';
import { Icon } from '../../../../shared/components/icon/icon';
import { PageHeader } from '../../../../shared/components/page-header/page-header';
import { SectionCard } from '../../../../shared/components/section-card/section-card';
import { SidePanel } from '../../../../shared/components/side-panel/side-panel';
import { ToastService } from '../../../../shared/components/toast/toast.service';
import { apiErrorMessage } from '../../../../shared/utils/api-error';
import { ENVIRONMENT_TYPES, environmentTypeLabel } from '../../../../shared/utils/flow-labels';

type PanelState = { mode: 'create' } | { mode: 'edit'; environment: EnvironmentResponse };

/** Admin screen for the clinic's environments: reception desks, consultation rooms, collection rooms... */
@Component({
  selector: 'app-environments',
  imports: [ReactiveFormsModule, Field, Icon, PageHeader, SectionCard, SidePanel],
  templateUrl: './environments.html',
  styleUrl: './environments.scss',
  changeDetection: ChangeDetectionStrategy.OnPush,
})
export class Environments {
  private readonly fb = inject(NonNullableFormBuilder);
  private readonly environmentApi = inject(EnvironmentApi);
  private readonly serviceTypeApi = inject(ServiceTypeApi);
  private readonly toast = inject(ToastService);

  protected readonly environments = signal<EnvironmentResponse[] | null>(null);
  protected readonly serviceTypes = signal<ServiceTypeResponse[]>([]);
  protected readonly loadError = signal<string | null>(null);
  protected readonly panel = signal<PanelState | null>(null);
  protected readonly saving = signal(false);
  protected readonly formError = signal<string | null>(null);
  protected readonly busyId = signal<string | null>(null);
  protected readonly confirmingDeleteId = signal<string | null>(null);

  protected readonly types = ENVIRONMENT_TYPES;
  protected readonly environmentTypeLabel = environmentTypeLabel;

  protected readonly form = this.fb.group({
    name: this.fb.control('', [Validators.required, Validators.maxLength(255)]),
    type: this.fb.control<EnvironmentType>('CONSULTATION_ROOM', Validators.required),
    active: this.fb.control(true),
  });
  /** Service types the environment attends; empty means any. */
  protected readonly selectedServiceTypeIds = signal<string[]>([]);

  protected readonly editing = computed(() => this.panel()?.mode === 'edit');
  protected readonly panelTitle = computed(() => (this.editing() ? 'Editar ambiente' : 'Novo ambiente'));

  constructor() {
    this.load();
  }

  protected load(): void {
    this.loadError.set(null);
    forkJoin({ environments: this.environmentApi.list(), serviceTypes: this.serviceTypeApi.list() }).subscribe({
      next: ({ environments, serviceTypes }) => {
        this.environments.set(environments);
        this.serviceTypes.set(serviceTypes);
      },
      error: (error) => this.loadError.set(apiErrorMessage(error, 'Não foi possível carregar os ambientes.')),
    });
  }

  protected serviceTypesLabel(environment: EnvironmentResponse): string {
    if (!environment.serviceTypeIds.length) return 'Todos os atendimentos';
    return this.serviceTypes()
      .filter((type) => environment.serviceTypeIds.includes(type.id))
      .map((type) => type.name)
      .join(', ');
  }

  protected openCreate(): void {
    this.form.reset({ name: '', type: 'CONSULTATION_ROOM', active: true });
    this.selectedServiceTypeIds.set([]);
    this.formError.set(null);
    this.panel.set({ mode: 'create' });
  }

  protected openEdit(environment: EnvironmentResponse): void {
    this.confirmingDeleteId.set(null);
    this.form.reset({ name: environment.name, type: environment.type, active: environment.active });
    this.selectedServiceTypeIds.set([...environment.serviceTypeIds]);
    this.formError.set(null);
    this.panel.set({ mode: 'edit', environment });
  }

  protected closePanel(): void {
    this.panel.set(null);
  }

  protected hasServiceType(id: string): boolean {
    return this.selectedServiceTypeIds().includes(id);
  }

  protected toggleServiceType(id: string, checked: boolean): void {
    this.selectedServiceTypeIds.update((ids) => (checked ? [...ids, id] : ids.filter((current) => current !== id)));
  }

  protected save(): void {
    const current = this.panel();
    if (!current) return;
    if (this.form.invalid) {
      this.form.markAllAsTouched();
      return;
    }
    const { name, type, active } = this.form.getRawValue();
    const base = { name: name.trim(), type, serviceTypeIds: this.selectedServiceTypeIds() };

    this.saving.set(true);
    this.formError.set(null);
    const request =
      current.mode === 'edit'
        ? this.environmentApi.update(current.environment.id, { ...base, active })
        : this.environmentApi.create(base);
    request.subscribe({
      next: (saved) => {
        this.saving.set(false);
        this.panel.set(null);
        this.toast.show(current.mode === 'edit' ? `Ambiente ${saved.name} atualizado.` : `Ambiente ${saved.name} criado.`);
        this.load();
      },
      error: (error) => {
        this.saving.set(false);
        this.formError.set(apiErrorMessage(error, 'Não foi possível salvar o ambiente.'));
      },
    });
  }

  protected setActive(environment: EnvironmentResponse, active: boolean): void {
    this.busyId.set(environment.id);
    this.environmentApi
      .update(environment.id, {
        name: environment.name,
        type: environment.type,
        serviceTypeIds: environment.serviceTypeIds,
        active,
      })
      .subscribe({
        next: () => {
          this.busyId.set(null);
          this.toast.show(active ? `Ambiente ${environment.name} ativado.` : `Ambiente ${environment.name} desativado.`);
          this.load();
        },
        error: (error) => {
          this.busyId.set(null);
          this.toast.show(apiErrorMessage(error, 'Não foi possível alterar o ambiente.'), 6000);
        },
      });
  }

  protected askDelete(environment: EnvironmentResponse): void {
    this.confirmingDeleteId.set(environment.id);
  }

  protected cancelDelete(): void {
    this.confirmingDeleteId.set(null);
  }

  protected delete(environment: EnvironmentResponse): void {
    this.busyId.set(environment.id);
    this.environmentApi.delete(environment.id).subscribe({
      next: () => {
        this.busyId.set(null);
        this.confirmingDeleteId.set(null);
        this.toast.show(`Ambiente ${environment.name} removido.`);
        this.load();
      },
      error: (error) => {
        this.busyId.set(null);
        this.confirmingDeleteId.set(null);
        // A 409 means the environment already received calls: the API message tells to deactivate it instead.
        this.toast.show(apiErrorMessage(error, 'Não foi possível remover o ambiente.'), 6000);
      },
    });
  }
}
