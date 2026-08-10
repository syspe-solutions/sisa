import { NonNullableFormBuilder } from '@angular/forms';

export type Cor = 'vermelho' | 'laranja' | 'amarelo' | 'verde' | 'azul';

export type SectionId =
  | 'sec-id'
  | 'sec-1'
  | 'sec-2'
  | 'sec-3'
  | 'sec-4'
  | 'sec-5'
  | 'sec-6'
  | 'sec-7'
  | 'sec-8';

export interface DiscriminatorGroup {
  color: Cor;
  label: string;
  items: string[];
}

export interface ClassificationInfo {
  label: string;
  sub: string;
  tempoAlvo: string;
}

export const COLOR_ORDER: Cor[] = ['vermelho', 'laranja', 'amarelo', 'verde', 'azul'];

export const CLASSIFICATION_INFO: Record<Cor, ClassificationInfo> = {
  vermelho: { label: 'Vermelho', sub: 'Emergência', tempoAlvo: '0 min' },
  laranja: { label: 'Laranja', sub: 'Muito urgente', tempoAlvo: '10 min' },
  amarelo: { label: 'Amarelo', sub: 'Urgente', tempoAlvo: '60 min' },
  verde: { label: 'Verde', sub: 'Pouco urgente', tempoAlvo: '120 min' },
  azul: { label: 'Azul', sub: 'Não urgente', tempoAlvo: '240 min' },
};

export const COMORBIDITY_LABELS = [
  'Hipertensão Arterial (HAS)',
  'Diabetes Mellitus (DM)',
  'Cardiopatia',
  'DPOC / Asma',
  'Doença Renal Crônica',
  'Doença Hepática',
  'Neoplasia',
  'AVC Prévio',
  'Obesidade',
  'Transtorno Psiquiátrico',
  'Imunossupressão',
];

export const ASSOCIATED_COMPLAINTS_LABELS = [
  'Sangramento vaginal',
  'Dor pélvica',
  'Corrimento',
  'Atraso menstrual',
  'Náuseas / vômitos',
];

export const FLOWCHART_OPTIONS = [
  'Dor Torácica',
  'Falta de Ar em Adultos',
  'Mal-estar em Adultos',
  'Dor Abdominal',
  'Cefaleia',
  'Grandes Traumas',
  'Quedas',
  'Feridas',
  'Convulsões',
  'Diarreia e Vômitos',
  'Intoxicação e Envenenamento',
  'Alergias',
  'Dor Lombar',
  'Problemas Oculares',
  'Problemas Psiquiátricos',
  'Erupção Cutânea',
  'Queimaduras',
  'Hemorragia Digestiva',
  'Gravidez e Problemas Relacionados',
  'Criança Doente / Febre em Crianças',
  'Palpitações',
  'Dor em Membros',
];

export const DISCRIMINATOR_GROUPS: DiscriminatorGroup[] = [
  {
    color: 'vermelho',
    label: 'Vermelho — Emergência',
    items: [
      'Via aérea comprometida / obstruída',
      'Ausência de respiração eficaz (apneia)',
      'Choque evidente (pele fria, pegajosa, hipotensão grave)',
      'Inconsciência (não responde a estímulos)',
      'Hemorragia exsanguinante / incontrolável',
      'Convulsão em curso',
      'Dor torácica com sinais de instabilidade',
    ],
  },
  {
    color: 'laranja',
    label: 'Laranja — Muito Urgente',
    items: [
      'Dor intensa (EVA ≥ 7)',
      'Alteração aguda do nível de consciência',
      'Hemorragia significativa (controlada)',
      'Febre com sinais de toxemia (>39°C + prostração)',
      'Histórico de perda de consciência recente',
      'Sinais sugestivos de sepse (confusão, taquicardia, taquipneia)',
      'Vômitos persistentes com sinais de desidratação',
    ],
  },
  {
    color: 'amarelo',
    label: 'Amarelo — Urgente',
    items: [
      'Dor moderada (EVA 4-6)',
      'Hemorragia moderada controlada',
      'Comorbidade relevante descompensada',
      'Vômitos recorrentes',
      'Febre sem sinais de toxemia',
      'Mecanismo de trauma significativo, sem gravidade imediata',
    ],
  },
  {
    color: 'verde',
    label: 'Verde — Pouco Urgente',
    items: [
      'Dor leve (EVA 1-3)',
      'Sintomas de longa duração, sem sinais de alarme',
      'Lesão mínima recente',
      'Sinais vitais estáveis, sem alteração relevante',
    ],
  },
  {
    color: 'azul',
    label: 'Azul — Não Urgente',
    items: [
      'Nenhum discriminador de risco identificado',
      'Queixa administrativa ou de baixa complexidade',
      'Sintomas crônicos estáveis, sem sinais de alarme',
    ],
  },
];

export const NAV_ITEMS: { id: SectionId; num: string; label: string; icon: string }[] = [
  { id: 'sec-id', num: '•', label: 'Identificação', icon: 'badge' },
  { id: 'sec-1', num: '1', label: 'Anamnese', icon: 'history_edu' },
  { id: 'sec-2', num: '2', label: 'Sinais Vitais', icon: 'monitor_heart' },
  { id: 'sec-3', num: '3', label: 'Comorbidades', icon: 'medical_information' },
  { id: 'sec-4', num: '4', label: 'Alergias', icon: 'warning' },
  { id: 'sec-5', num: '5', label: 'Medicação Contínua', icon: 'medication' },
  { id: 'sec-6', num: '6', label: 'Cirurgias/Internações', icon: 'local_hospital' },
  { id: 'sec-7', num: '7', label: 'Dados Específicos', icon: 'pregnant_woman' },
  { id: 'sec-8', num: '8', label: 'Classificação', icon: 'emergency' },
];

function currentTime(): string {
  return new Date().toTimeString().slice(0, 5);
}

export function createIdentificationGroup(fb: NonNullableFormBuilder) {
  return fb.group({
    name: fb.control(''),
    visitNumber: fb.control(''),
    age: fb.control<number | null>(null),
    sex: fb.control(''),
    arrivalTime: fb.control(currentTime()),
  });
}
export type IdentificationGroup = ReturnType<typeof createIdentificationGroup>;

export function createAnamnesisGroup(fb: NonNullableFormBuilder) {
  return fb.group({
    complaint: fb.control(''),
    history: fb.control(''),
    durationValue: fb.control<number | null>(null),
    durationUnit: fb.control('horas'),
  });
}
export type AnamnesisGroup = ReturnType<typeof createAnamnesisGroup>;

export function createVitalsGroup(fb: NonNullableFormBuilder) {
  return fb.group({
    sbp: fb.control<number | null>(null),
    dbp: fb.control<number | null>(null),
    hr: fb.control<number | null>(null),
    rr: fb.control<number | null>(null),
    temp: fb.control<number | null>(null),
    spo2: fb.control<number | null>(null),
    glucose: fb.control<number | null>(null),
  });
}
export type VitalsGroup = ReturnType<typeof createVitalsGroup>;

export function createComorbiditiesGroup(fb: NonNullableFormBuilder) {
  return fb.group({
    none: fb.control(false),
    items: fb.array(COMORBIDITY_LABELS.map(() => fb.control(false))),
    other: fb.control(''),
  });
}
export type ComorbiditiesGroup = ReturnType<typeof createComorbiditiesGroup>;

function createAllergyRow(fb: NonNullableFormBuilder) {
  return fb.group({ allergy: fb.control(''), reaction: fb.control('') });
}
export function createAllergiesGroup(fb: NonNullableFormBuilder) {
  return fb.group({
    denies: fb.control(false),
    items: fb.array([createAllergyRow(fb)]),
  });
}
export type AllergiesGroup = ReturnType<typeof createAllergiesGroup>;

function createMedicationRow(fb: NonNullableFormBuilder) {
  return fb.group({ name: fb.control(''), dose: fb.control('') });
}
export function createMedicationsGroup(fb: NonNullableFormBuilder) {
  return fb.group({
    denies: fb.control(false),
    items: fb.array([createMedicationRow(fb)]),
  });
}
export type MedicationsGroup = ReturnType<typeof createMedicationsGroup>;

function createSurgeryRow(fb: NonNullableFormBuilder) {
  return fb.group({
    type: fb.control(''),
    description: fb.control(''),
    date: fb.control(''),
  });
}
export function createSurgeriesGroup(fb: NonNullableFormBuilder) {
  return fb.group({
    denies: fb.control(false),
    items: fb.array([createSurgeryRow(fb)]),
  });
}
export type SurgeriesGroup = ReturnType<typeof createSurgeriesGroup>;

export function createSpecificGroup(fb: NonNullableFormBuilder) {
  return fb.group({
    forceDisplay: fb.control(false),
    lmp: fb.control(''),
    pregnancy: fb.control(''),
    complaints: fb.array(ASSOCIATED_COMPLAINTS_LABELS.map(() => fb.control(false))),
    otherComplaints: fb.control(''),
  });
}
export type SpecificGroup = ReturnType<typeof createSpecificGroup>;

export function createManchesterGroup(fb: NonNullableFormBuilder) {
  return fb.group({
    flowchart: fb.control(''),
    discriminators: fb.group({
      vermelho: fb.array(DISCRIMINATOR_GROUPS[0].items.map(() => fb.control(false))),
      laranja: fb.array(DISCRIMINATOR_GROUPS[1].items.map(() => fb.control(false))),
      amarelo: fb.array(DISCRIMINATOR_GROUPS[2].items.map(() => fb.control(false))),
      verde: fb.array(DISCRIMINATOR_GROUPS[3].items.map(() => fb.control(false))),
      azul: fb.array(DISCRIMINATOR_GROUPS[4].items.map(() => fb.control(false))),
    }),
    signature: fb.group({
      name: fb.control(''),
      coren: fb.control(''),
    }),
  });
}
export type ManchesterGroup = ReturnType<typeof createManchesterGroup>;

export function createTriageForm(fb: NonNullableFormBuilder) {
  return fb.group({
    identification: createIdentificationGroup(fb),
    anamnesis: createAnamnesisGroup(fb),
    vitals: createVitalsGroup(fb),
    comorbidities: createComorbiditiesGroup(fb),
    allergies: createAllergiesGroup(fb),
    medications: createMedicationsGroup(fb),
    surgeries: createSurgeriesGroup(fb),
    specific: createSpecificGroup(fb),
    manchester: createManchesterGroup(fb),
  });
}
export type TriageForm = ReturnType<typeof createTriageForm>;
