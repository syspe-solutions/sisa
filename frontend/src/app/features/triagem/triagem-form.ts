import { NonNullableFormBuilder } from '@angular/forms';

export type Cor = 'vermelho' | 'laranja' | 'amarelo' | 'verde' | 'azul';

export type SecaoId =
  | 'sec-id'
  | 'sec-1'
  | 'sec-2'
  | 'sec-3'
  | 'sec-4'
  | 'sec-5'
  | 'sec-6'
  | 'sec-7'
  | 'sec-8';

export interface DiscriminadorGrupo {
  color: Cor;
  label: string;
  items: string[];
}

export interface ClassificacaoInfo {
  label: string;
  sub: string;
  tempoAlvo: string;
}

export const COLOR_ORDER: Cor[] = ['vermelho', 'laranja', 'amarelo', 'verde', 'azul'];

export const CLASSIFICACAO_INFO: Record<Cor, ClassificacaoInfo> = {
  vermelho: { label: 'Vermelho', sub: 'Emergência', tempoAlvo: '0 min' },
  laranja: { label: 'Laranja', sub: 'Muito urgente', tempoAlvo: '10 min' },
  amarelo: { label: 'Amarelo', sub: 'Urgente', tempoAlvo: '60 min' },
  verde: { label: 'Verde', sub: 'Pouco urgente', tempoAlvo: '120 min' },
  azul: { label: 'Azul', sub: 'Não urgente', tempoAlvo: '240 min' },
};

export const COMORBIDADE_LABELS = [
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

export const QUEIXAS_ASSOCIADAS_LABELS = [
  'Sangramento vaginal',
  'Dor pélvica',
  'Corrimento',
  'Atraso menstrual',
  'Náuseas / vômitos',
];

export const FLUXOGRAMA_OPTIONS = [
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

export const DISCRIMINADOR_GRUPOS: DiscriminadorGrupo[] = [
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

export const NAV_ITEMS: { id: SecaoId; num: string; label: string; icon: string }[] = [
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

function horaAtual(): string {
  return new Date().toTimeString().slice(0, 5);
}

export function criarGrupoIdentificacao(fb: NonNullableFormBuilder) {
  return fb.group({
    nome: fb.control(''),
    atendimento: fb.control(''),
    idade: fb.control<number | null>(null),
    sexo: fb.control(''),
    chegada: fb.control(horaAtual()),
  });
}
export type IdentificacaoGroup = ReturnType<typeof criarGrupoIdentificacao>;

export function criarGrupoAnamnese(fb: NonNullableFormBuilder) {
  return fb.group({
    queixa: fb.control(''),
    historia: fb.control(''),
    tempoValor: fb.control<number | null>(null),
    tempoUnidade: fb.control('horas'),
  });
}
export type AnamneseGroup = ReturnType<typeof criarGrupoAnamnese>;

export function criarGrupoVitais(fb: NonNullableFormBuilder) {
  return fb.group({
    pas: fb.control<number | null>(null),
    pad: fb.control<number | null>(null),
    fc: fb.control<number | null>(null),
    fr: fb.control<number | null>(null),
    temp: fb.control<number | null>(null),
    spo2: fb.control<number | null>(null),
    glicemia: fb.control<number | null>(null),
  });
}
export type VitaisGroup = ReturnType<typeof criarGrupoVitais>;

export function criarGrupoComorbidades(fb: NonNullableFormBuilder) {
  return fb.group({
    nenhuma: fb.control(false),
    itens: fb.array(COMORBIDADE_LABELS.map(() => fb.control(false))),
    outras: fb.control(''),
  });
}
export type ComorbidadesGroup = ReturnType<typeof criarGrupoComorbidades>;

function criarLinhaAlergia(fb: NonNullableFormBuilder) {
  return fb.group({ alergia: fb.control(''), reacao: fb.control('') });
}
export function criarGrupoAlergias(fb: NonNullableFormBuilder) {
  return fb.group({
    nega: fb.control(false),
    itens: fb.array([criarLinhaAlergia(fb)]),
  });
}
export type AlergiasGroup = ReturnType<typeof criarGrupoAlergias>;

function criarLinhaMedicamento(fb: NonNullableFormBuilder) {
  return fb.group({ nome: fb.control(''), dose: fb.control('') });
}
export function criarGrupoMedicamentos(fb: NonNullableFormBuilder) {
  return fb.group({
    nega: fb.control(false),
    itens: fb.array([criarLinhaMedicamento(fb)]),
  });
}
export type MedicamentosGroup = ReturnType<typeof criarGrupoMedicamentos>;

function criarLinhaCirurgia(fb: NonNullableFormBuilder) {
  return fb.group({
    tipo: fb.control(''),
    descricao: fb.control(''),
    data: fb.control(''),
  });
}
export function criarGrupoCirurgias(fb: NonNullableFormBuilder) {
  return fb.group({
    nega: fb.control(false),
    itens: fb.array([criarLinhaCirurgia(fb)]),
  });
}
export type CirurgiasGroup = ReturnType<typeof criarGrupoCirurgias>;

export function criarGrupoEspecifico(fb: NonNullableFormBuilder) {
  return fb.group({
    forcarExibicao: fb.control(false),
    dum: fb.control(''),
    gravidez: fb.control(''),
    queixas: fb.array(QUEIXAS_ASSOCIADAS_LABELS.map(() => fb.control(false))),
    queixasOutras: fb.control(''),
  });
}
export type EspecificoGroup = ReturnType<typeof criarGrupoEspecifico>;

export function criarGrupoManchester(fb: NonNullableFormBuilder) {
  return fb.group({
    fluxograma: fb.control(''),
    discriminadores: fb.group({
      vermelho: fb.array(DISCRIMINADOR_GRUPOS[0].items.map(() => fb.control(false))),
      laranja: fb.array(DISCRIMINADOR_GRUPOS[1].items.map(() => fb.control(false))),
      amarelo: fb.array(DISCRIMINADOR_GRUPOS[2].items.map(() => fb.control(false))),
      verde: fb.array(DISCRIMINADOR_GRUPOS[3].items.map(() => fb.control(false))),
      azul: fb.array(DISCRIMINADOR_GRUPOS[4].items.map(() => fb.control(false))),
    }),
    assinatura: fb.group({
      nome: fb.control(''),
      coren: fb.control(''),
    }),
  });
}
export type ManchesterGroup = ReturnType<typeof criarGrupoManchester>;

export function criarFormularioTriagem(fb: NonNullableFormBuilder) {
  return fb.group({
    identificacao: criarGrupoIdentificacao(fb),
    anamnese: criarGrupoAnamnese(fb),
    vitais: criarGrupoVitais(fb),
    comorbidades: criarGrupoComorbidades(fb),
    alergias: criarGrupoAlergias(fb),
    medicamentos: criarGrupoMedicamentos(fb),
    cirurgias: criarGrupoCirurgias(fb),
    especifico: criarGrupoEspecifico(fb),
    manchester: criarGrupoManchester(fb),
  });
}
export type TriagemForm = ReturnType<typeof criarFormularioTriagem>;
