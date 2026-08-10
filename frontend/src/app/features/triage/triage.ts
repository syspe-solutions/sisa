import { HttpErrorResponse } from '@angular/common/http';
import {
  ChangeDetectionStrategy,
  Component,
  ElementRef,
  afterNextRender,
  computed,
  inject,
  signal,
} from '@angular/core';
import { toSignal } from '@angular/core/rxjs-interop';
import { NonNullableFormBuilder } from '@angular/forms';
import { map } from 'rxjs';

import { TriageApi } from '../../shared/api/triage-api';
import { ApiErrorResponse, CreateTriageRequest, RiskColorApi } from '../../shared/api/triage-api.types';
import { SectionCard } from '../../shared/ui/section-card/section-card';
import { ToastService } from '../../shared/ui/toast/toast.service';
import { AllergiesSection } from './components/allergies-section/allergies-section';
import { AnamnesisSection } from './components/anamnesis-section/anamnesis-section';
import { SurgeriesSection } from './components/surgeries-section/surgeries-section';
import { ClassificationSection } from './components/classification-section/classification-section';
import { ComorbiditiesSection } from './components/comorbidities-section/comorbidities-section';
import { SpecificDataSection } from './components/specific-data-section/specific-data-section';
import { IdentificationSection } from './components/identification-section/identification-section';
import { MedicationsSection } from './components/medications-section/medications-section';
import { VitalSignsSection } from './components/vital-signs-section/vital-signs-section';
import { TriageNav } from './components/triage-nav/triage-nav';
import { COLOR_ORDER, Cor, SectionId, createTriageForm } from './triage-form';

const RISK_COLOR_BY_COR: Record<Cor, RiskColorApi> = {
  vermelho: 'RED',
  laranja: 'ORANGE',
  amarelo: 'YELLOW',
  verde: 'GREEN',
  azul: 'BLUE',
};

@Component({
  selector: 'app-triage',
  imports: [
    SectionCard,
    TriageNav,
    IdentificationSection,
    AnamnesisSection,
    VitalSignsSection,
    ComorbiditiesSection,
    AllergiesSection,
    MedicationsSection,
    SurgeriesSection,
    SpecificDataSection,
    ClassificationSection,
  ],
  templateUrl: './triage.html',
  styleUrl: './triage.scss',
  changeDetection: ChangeDetectionStrategy.OnPush,
})
export class Triage {
  private readonly fb = inject(NonNullableFormBuilder);
  private readonly host: ElementRef<HTMLElement> = inject(ElementRef);
  private readonly toast = inject(ToastService);
  private readonly triageApi = inject(TriageApi);

  protected readonly form = createTriageForm(this.fb);

  protected readonly finalColor = signal<Cor | null>(null);
  protected readonly registeredTime = signal<string | null>(null);
  protected readonly signed = signal(false);
  protected readonly saving = signal(false);
  protected readonly signatureCode = signal<string | null>(null);
  protected readonly signatureError = signal<string | null>(null);
  protected readonly activeSection = signal<SectionId>('sec-id');

  protected readonly formValue = toSignal(
    this.form.valueChanges.pipe(map(() => this.form.getRawValue())),
    { initialValue: this.form.getRawValue() },
  );

  protected readonly fertileEligible = computed(() => {
    const { sex, age } = this.formValue().identification;
    return sex === 'feminino' && age !== null && age >= 10 && age <= 55;
  });

  protected readonly showSection7 = computed(
    () => this.fertileEligible() || this.formValue().specific.forceDisplay,
  );

  private readonly anyVitalOutOfRange = computed(() => {
    const v = this.formValue().vitals;
    return (
      (v.sbp !== null && (v.sbp < 90 || v.sbp > 140)) ||
      (v.dbp !== null && (v.dbp < 60 || v.dbp > 90)) ||
      (v.hr !== null && (v.hr < 60 || v.hr > 100)) ||
      (v.rr !== null && (v.rr < 12 || v.rr > 20)) ||
      (v.temp !== null && (v.temp < 35.5 || v.temp > 37.8)) ||
      (v.spo2 !== null && v.spo2 < 95) ||
      (v.glucose !== null && (v.glucose < 70 || v.glucose > 180))
    );
  });

  protected readonly discriminatorIndex = computed<number | null>(() => {
    const d = this.formValue().manchester.discriminators;
    const groups = [d.vermelho, d.laranja, d.amarelo, d.verde, d.azul];
    const idx = groups.findIndex((group) => group.some(Boolean));
    return idx === -1 ? null : idx;
  });

  protected readonly vitalSignsIndex = computed<number | null>(() => {
    const v = this.formValue().vitals;
    const severe =
      (v.spo2 !== null && v.spo2 < 90) ||
      (v.sbp !== null && v.sbp < 80) ||
      (v.hr !== null && (v.hr > 150 || v.hr < 40)) ||
      (v.rr !== null && (v.rr > 30 || v.rr < 8)) ||
      (v.glucose !== null && v.glucose < 50);
    if (severe) return 0;

    const markedlyAbnormal =
      (v.spo2 !== null && v.spo2 < 94) ||
      (v.sbp !== null && v.sbp < 90) ||
      (v.hr !== null && v.hr > 130) ||
      (v.temp !== null && v.temp >= 39.5) ||
      (v.glucose !== null && (v.glucose < 60 || v.glucose > 400));
    if (markedlyAbnormal) return 1;

    return this.anyVitalOutOfRange() ? 2 : null;
  });

  protected readonly suggestedColor = computed<Cor | null>(() => {
    const candidates = [this.discriminatorIndex(), this.vitalSignsIndex()].filter(
      (x): x is number => x !== null,
    );
    if (!candidates.length) return null;
    return COLOR_ORDER[Math.min(...candidates)];
  });

  protected readonly sectionTouched = computed(() => {
    const v = this.formValue();
    const result: Record<SectionId, boolean> = {
      'sec-id': !!(
        v.identification.name ||
        v.identification.visitNumber ||
        v.identification.age ||
        v.identification.sex
      ),
      'sec-1': !!(v.anamnesis.complaint || v.anamnesis.history || v.anamnesis.durationValue),
      'sec-2': Object.values(v.vitals).some((value) => value !== null),
      'sec-3':
        v.comorbidities.none ||
        v.comorbidities.items.some(Boolean) ||
        v.comorbidities.other.trim() !== '',
      'sec-4':
        v.allergies.denies ||
        v.allergies.items.some((row) => row.allergy.trim() !== '' || row.reaction.trim() !== ''),
      'sec-5':
        v.medications.denies ||
        v.medications.items.some((row) => row.name.trim() !== '' || row.dose.trim() !== ''),
      'sec-6':
        v.surgeries.denies ||
        v.surgeries.items.some(
          (row) => row.type.trim() !== '' || row.description.trim() !== '' || row.date.trim() !== '',
        ),
      'sec-7': !!(
        v.specific.lmp ||
        v.specific.pregnancy ||
        v.specific.complaints.some(Boolean) ||
        v.specific.otherComplaints.trim() !== ''
      ),
      'sec-8': !!(
        v.manchester.flowchart ||
        this.discriminatorIndex() !== null ||
        this.finalColor() !== null
      ),
    };
    return result;
  });

  protected readonly progress = computed(() => {
    const v = this.formValue();
    const textFields = [
      v.identification.name,
      v.identification.visitNumber,
      v.identification.sex,
      v.anamnesis.complaint,
      v.anamnesis.history,
    ];
    const numericFields = [
      v.identification.age,
      v.anamnesis.durationValue,
      v.vitals.sbp,
      v.vitals.dbp,
      v.vitals.hr,
      v.vitals.rr,
      v.vitals.temp,
      v.vitals.spo2,
      v.vitals.glucose,
    ];
    const total = textFields.length + numericFields.length + 3;
    let filled = 0;
    textFields.forEach((field) => {
      if (field.trim() !== '') filled++;
    });
    numericFields.forEach((field) => {
      if (field !== null) filled++;
    });
    if (this.discriminatorIndex() !== null) filled++;
    if (this.finalColor() !== null) filled++;
    if (v.manchester.signature.name.trim() !== '' && v.manchester.signature.coren.trim() !== '') {
      filled++;
    }
    return total ? Math.round((filled / total) * 100) : 0;
  });

  constructor() {
    this.form.controls.identification.controls.arrivalTime.setValue(
      new Date().toTimeString().slice(0, 5),
    );

    afterNextRender(() => {
      const sections = this.host.nativeElement.querySelectorAll<HTMLElement>('section[id]');
      const observer = new IntersectionObserver(
        (entries) => {
          for (const entry of entries) {
            if (entry.isIntersecting) {
              this.activeSection.set(entry.target.id as SectionId);
            }
          }
        },
        { rootMargin: '-15% 0px -70% 0px', threshold: 0 },
      );
      sections.forEach((section) => observer.observe(section));
    });
  }

  protected selectFinalClassification(color: Cor): void {
    if (this.signed()) return;
    this.finalColor.set(color);
  }

  protected registerTime(): void {
    const now = new Date();
    this.registeredTime.set(
      `Registrado às ${now.toLocaleTimeString('pt-BR')} de ${now.toLocaleDateString('pt-BR')}`,
    );
  }

  protected signDigitally(): void {
    const color = this.finalColor();
    const { name, coren } = this.form.controls.manchester.controls.signature.getRawValue();
    const time = this.registeredTime();

    if (!color) {
      this.signatureError.set('Selecione a classificação final antes de assinar.');
      return;
    }
    if (!name.trim() || !coren.trim()) {
      this.signatureError.set('Informe nome e COREN do enfermeiro responsável.');
      return;
    }
    if (!time) {
      this.signatureError.set('Registre o horário da triagem antes de assinar.');
      return;
    }

    this.signatureError.set(null);
    this.saving.set(true);

    this.triageApi.create(this.buildRequest(color, name, coren)).subscribe({
      next: (response) => {
        this.saving.set(false);
        this.signatureCode.set(`TR-${response.id.slice(0, 8).toUpperCase()}`);
        this.signed.set(true);
        this.form.disable();
        this.toast.show('Triagem registrada e assinada com sucesso.');
      },
      error: (error: HttpErrorResponse) => {
        this.saving.set(false);
        this.signatureError.set(this.extractErrorMessage(error));
      },
    });
  }

  protected reopenRecord(): void {
    this.signed.set(false);
    this.signatureCode.set(null);
    this.signatureError.set(null);
    this.form.enable();
    if (this.form.controls.comorbidities.controls.none.value) {
      this.form.controls.comorbidities.controls.items.disable();
      this.form.controls.comorbidities.controls.other.disable();
    }
  }

  private buildRequest(color: Cor, name: string, coren: string): CreateTriageRequest {
    const v = this.form.getRawValue();
    const today = new Date().toISOString().slice(0, 10);
    return {
      patientName: v.identification.name,
      visitNumber: v.identification.visitNumber,
      age: v.identification.age ?? 0,
      sex: v.identification.sex,
      arrivedAt: `${today}T${v.identification.arrivalTime}:00`,
      chiefComplaint: v.anamnesis.complaint,
      riskColor: RISK_COLOR_BY_COR[color],
      flowchart: v.manchester.flowchart,
      practitionerName: name,
      practitionerLicenseNumber: coren,
    };
  }

  private extractErrorMessage(error: HttpErrorResponse): string {
    // status 0 means the request never reached a server (network error, CORS
    // block, timeout) — error.error is a raw Error/ProgressEvent then, not our
    // ApiErrorResponse shape, so it must be checked before reading body.message.
    if (error.status === 0) {
      return 'Não foi possível conectar ao servidor. Verifique sua conexão e se a API está no ar.';
    }
    const body = error.error as ApiErrorResponse | null;
    if (body?.details?.length) return body.details.join(' — ');
    if (body?.message) return body.message;
    return 'Falha ao registrar a triagem. Tente novamente.';
  }
}
