import { DatePipe } from '@angular/common';
import { ChangeDetectionStrategy, Component, DestroyRef, computed, inject, signal } from '@angular/core';
import { takeUntilDestroyed } from '@angular/core/rxjs-interop';
import { NonNullableFormBuilder, ReactiveFormsModule, Validators } from '@angular/forms';
import { Subject, Subscription, debounceTime, distinctUntilChanged } from 'rxjs';

import { apiErrorMessage } from '../../../../shared/utils/api-error';
import { Page } from '../../../../shared/models/page';
import { PatientApi } from '../../../../shared/data-access/patient-api';
import { PatientResponse } from '../../../../shared/data-access/patient-api.types';
import { ServiceTypeApi } from '../../../../shared/data-access/service-type-api';
import { VisitResponse } from '../../../../shared/data-access/visit-api.types';
import { CpfMask } from '../../../../shared/directives/cpf-mask';
import { Field } from '../../../../shared/components/field/field';
import { PageHeader } from '../../../../shared/components/page-header/page-header';
import { Icon } from '../../../../shared/components/icon/icon';
import { Pagination } from '../../../../shared/components/pagination/pagination';
import { SectionCard } from '../../../../shared/components/section-card/section-card';
import { SidePanel } from '../../../../shared/components/side-panel/side-panel';
import { ToastService } from '../../../../shared/components/toast/toast.service';

const PAGE_SIZE = 15;
const SEARCH_DEBOUNCE_MS = 300;

const SEX_LABELS: Record<string, string> = {
  feminino: 'Feminino',
  masculino: 'Masculino',
  outro: 'Outro / Não informado',
};

type PanelState = { mode: 'create' } | { mode: 'edit'; patient: PatientResponse };

@Component({
  selector: 'app-patients',
  imports: [
    DatePipe,
    ReactiveFormsModule,
    CpfMask,
    Field,
    PageHeader,
    Icon,
    Pagination,
    SectionCard,
    SidePanel,
  ],
  templateUrl: './patients.html',
  styleUrl: './patients.scss',
  changeDetection: ChangeDetectionStrategy.OnPush,
})
export class Patients {
  private readonly fb = inject(NonNullableFormBuilder);
  private readonly patientApi = inject(PatientApi);
  private readonly serviceTypeApi = inject(ServiceTypeApi);
  private readonly toast = inject(ToastService);
  private readonly destroyRef = inject(DestroyRef);

  private readonly searchTerms = new Subject<string>();
  private listRequest: Subscription | null = null;
  private query = '';

  protected readonly result = signal<Page<PatientResponse> | null>(null);
  protected readonly loading = signal(false);
  protected readonly listError = signal<string | null>(null);

  protected readonly panel = signal<PanelState | null>(null);
  protected readonly saving = signal(false);
  protected readonly formError = signal<string | null>(null);
  protected readonly visits = signal<VisitResponse[] | null>(null);
  protected readonly visitsError = signal<string | null>(null);
  private readonly serviceTypeNames = signal<Record<string, string>>({});

  protected readonly panelTitle = computed(() =>
    this.panel()?.mode === 'edit' ? 'Editar paciente' : 'Novo paciente',
  );

  protected readonly form = this.fb.group({
    cpf: this.fb.control('', [Validators.required, Validators.pattern(/^\d{3}\.\d{3}\.\d{3}-\d{2}$/)]),
    patientName: this.fb.control('', Validators.required),
    age: this.fb.control<number | null>(null, [Validators.required, Validators.min(0), Validators.max(130)]),
    sex: this.fb.control('', Validators.required),
  });

  constructor() {
    this.searchTerms
      .pipe(debounceTime(SEARCH_DEBOUNCE_MS), distinctUntilChanged(), takeUntilDestroyed(this.destroyRef))
      .subscribe((term) => {
        this.query = term;
        this.load(0);
      });
    this.destroyRef.onDestroy(() => this.listRequest?.unsubscribe());

    this.serviceTypeApi.list().subscribe({
      next: (types) =>
        this.serviceTypeNames.set(Object.fromEntries(types.map((type) => [type.id, type.name]))),
    });
    this.load(0);
  }

  protected sexLabel(sex: string): string {
    return SEX_LABELS[sex] ?? sex;
  }

  protected serviceTypeName(id: string): string {
    return this.serviceTypeNames()[id] ?? '—';
  }

  protected onSearch(term: string): void {
    this.searchTerms.next(term.trim());
  }

  protected load(page: number): void {
    // A newer request supersedes an older one so a slow response never overwrites fresh results.
    this.listRequest?.unsubscribe();
    this.loading.set(true);
    this.listError.set(null);
    this.listRequest = this.patientApi.search(this.query, page, PAGE_SIZE).subscribe({
      next: (result) => {
        this.result.set(result);
        this.loading.set(false);
      },
      error: (error) => {
        this.loading.set(false);
        this.listError.set(apiErrorMessage(error, 'Não foi possível carregar os pacientes.'));
      },
    });
  }

  protected openCreate(): void {
    this.form.reset();
    this.formError.set(null);
    this.visits.set(null);
    this.panel.set({ mode: 'create' });
  }

  protected openEdit(patient: PatientResponse): void {
    this.form.reset({
      cpf: patient.cpf,
      patientName: patient.patientName,
      age: patient.age,
      sex: patient.sex,
    });
    this.formError.set(null);
    this.visits.set(null);
    this.visitsError.set(null);
    this.panel.set({ mode: 'edit', patient });

    this.patientApi.visits(patient.id).subscribe({
      next: (visits) => this.visits.set(visits),
      error: (error) =>
        this.visitsError.set(apiErrorMessage(error, 'Não foi possível carregar o histórico de fichas.')),
    });
  }

  protected closePanel(): void {
    this.panel.set(null);
  }

  protected save(): void {
    const panel = this.panel();
    if (!panel) return;
    if (this.form.invalid) {
      this.form.markAllAsTouched();
      return;
    }

    const value = this.form.getRawValue();
    const request = {
      cpf: value.cpf,
      patientName: value.patientName.trim(),
      age: value.age ?? 0,
      sex: value.sex,
    };

    this.saving.set(true);
    this.formError.set(null);
    const call =
      panel.mode === 'edit'
        ? this.patientApi.update(panel.patient.id, request)
        : this.patientApi.create(request);

    call.subscribe({
      next: (saved) => {
        this.saving.set(false);
        this.panel.set(null);
        this.toast.show(
          panel.mode === 'edit' ? `Paciente ${saved.patientName} atualizado.` : `Paciente ${saved.patientName} cadastrado.`,
        );
        this.load(this.result()?.page ?? 0);
      },
      error: (error) => {
        this.saving.set(false);
        this.formError.set(apiErrorMessage(error, 'Não foi possível salvar o paciente.'));
      },
    });
  }
}
