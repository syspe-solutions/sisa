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
import { MatCardModule } from '@angular/material/card';
import { MatSnackBar } from '@angular/material/snack-bar';
import { MatToolbarModule } from '@angular/material/toolbar';
import { map } from 'rxjs';

import { AlergiasSection } from './components/alergias-section/alergias-section';
import { AnamneseSection } from './components/anamnese-section/anamnese-section';
import { CirurgiasSection } from './components/cirurgias-section/cirurgias-section';
import { ClassificacaoSection } from './components/classificacao-section/classificacao-section';
import { ComorbidadesSection } from './components/comorbidades-section/comorbidades-section';
import { DadosEspecificosSection } from './components/dados-especificos-section/dados-especificos-section';
import { IdentificacaoSection } from './components/identificacao-section/identificacao-section';
import { MedicamentosSection } from './components/medicamentos-section/medicamentos-section';
import { SinaisVitaisSection } from './components/sinais-vitais-section/sinais-vitais-section';
import { TriagemNav } from './components/triagem-nav/triagem-nav';
import { COLOR_ORDER, Cor, SecaoId, criarFormularioTriagem } from './triagem-form';

@Component({
  selector: 'app-triagem',
  imports: [
    MatToolbarModule,
    MatCardModule,
    TriagemNav,
    IdentificacaoSection,
    AnamneseSection,
    SinaisVitaisSection,
    ComorbidadesSection,
    AlergiasSection,
    MedicamentosSection,
    CirurgiasSection,
    DadosEspecificosSection,
    ClassificacaoSection,
  ],
  templateUrl: './triagem.html',
  styleUrl: './triagem.scss',
  changeDetection: ChangeDetectionStrategy.OnPush,
})
export class Triagem {
  private readonly fb = inject(NonNullableFormBuilder);
  private readonly host: ElementRef<HTMLElement> = inject(ElementRef);
  private readonly snackBar = inject(MatSnackBar);

  protected readonly form = criarFormularioTriagem(this.fb);

  protected readonly corFinal = signal<Cor | null>(null);
  protected readonly horarioRegistrado = signal<string | null>(null);
  protected readonly assinado = signal(false);
  protected readonly codigoAssinatura = signal<string | null>(null);
  protected readonly erroAssinatura = signal<string | null>(null);
  protected readonly secaoAtiva = signal<SecaoId>('sec-id');

  protected readonly formValue = toSignal(
    this.form.valueChanges.pipe(map(() => this.form.getRawValue())),
    { initialValue: this.form.getRawValue() },
  );

  protected readonly fertileEligible = computed(() => {
    const { sexo, idade } = this.formValue().identificacao;
    return sexo === 'feminino' && idade !== null && idade >= 10 && idade <= 55;
  });

  protected readonly mostrarSecao7 = computed(
    () => this.fertileEligible() || this.formValue().especifico.forcarExibicao,
  );

  private readonly algumSinalAlterado = computed(() => {
    const v = this.formValue().vitais;
    return (
      (v.pas !== null && (v.pas < 90 || v.pas > 140)) ||
      (v.pad !== null && (v.pad < 60 || v.pad > 90)) ||
      (v.fc !== null && (v.fc < 60 || v.fc > 100)) ||
      (v.fr !== null && (v.fr < 12 || v.fr > 20)) ||
      (v.temp !== null && (v.temp < 35.5 || v.temp > 37.8)) ||
      (v.spo2 !== null && v.spo2 < 95) ||
      (v.glicemia !== null && (v.glicemia < 70 || v.glicemia > 180))
    );
  });

  protected readonly indiceDiscriminador = computed<number | null>(() => {
    const d = this.formValue().manchester.discriminadores;
    const grupos = [d.vermelho, d.laranja, d.amarelo, d.verde, d.azul];
    const idx = grupos.findIndex((grupo) => grupo.some(Boolean));
    return idx === -1 ? null : idx;
  });

  protected readonly indiceSinaisVitais = computed<number | null>(() => {
    const v = this.formValue().vitais;
    const grave =
      (v.spo2 !== null && v.spo2 < 90) ||
      (v.pas !== null && v.pas < 80) ||
      (v.fc !== null && (v.fc > 150 || v.fc < 40)) ||
      (v.fr !== null && (v.fr > 30 || v.fr < 8)) ||
      (v.glicemia !== null && v.glicemia < 50);
    if (grave) return 0;

    const muitoAlterado =
      (v.spo2 !== null && v.spo2 < 94) ||
      (v.pas !== null && v.pas < 90) ||
      (v.fc !== null && v.fc > 130) ||
      (v.temp !== null && v.temp >= 39.5) ||
      (v.glicemia !== null && (v.glicemia < 60 || v.glicemia > 400));
    if (muitoAlterado) return 1;

    return this.algumSinalAlterado() ? 2 : null;
  });

  protected readonly corSugerida = computed<Cor | null>(() => {
    const candidatos = [this.indiceDiscriminador(), this.indiceSinaisVitais()].filter(
      (x): x is number => x !== null,
    );
    if (!candidatos.length) return null;
    return COLOR_ORDER[Math.min(...candidatos)];
  });

  protected readonly secaoTocada = computed(() => {
    const v = this.formValue();
    const result: Record<SecaoId, boolean> = {
      'sec-id': !!(
        v.identificacao.nome ||
        v.identificacao.atendimento ||
        v.identificacao.idade ||
        v.identificacao.sexo
      ),
      'sec-1': !!(v.anamnese.queixa || v.anamnese.historia || v.anamnese.tempoValor),
      'sec-2': Object.values(v.vitais).some((valor) => valor !== null),
      'sec-3':
        v.comorbidades.nenhuma ||
        v.comorbidades.itens.some(Boolean) ||
        v.comorbidades.outras.trim() !== '',
      'sec-4':
        v.alergias.nega ||
        v.alergias.itens.some((linha) => linha.alergia.trim() !== '' || linha.reacao.trim() !== ''),
      'sec-5':
        v.medicamentos.nega ||
        v.medicamentos.itens.some((linha) => linha.nome.trim() !== '' || linha.dose.trim() !== ''),
      'sec-6':
        v.cirurgias.nega ||
        v.cirurgias.itens.some(
          (linha) => linha.tipo.trim() !== '' || linha.descricao.trim() !== '' || linha.data.trim() !== '',
        ),
      'sec-7': !!(
        v.especifico.dum ||
        v.especifico.gravidez ||
        v.especifico.queixas.some(Boolean) ||
        v.especifico.queixasOutras.trim() !== ''
      ),
      'sec-8': !!(
        v.manchester.fluxograma ||
        this.indiceDiscriminador() !== null ||
        this.corFinal() !== null
      ),
    };
    return result;
  });

  protected readonly progresso = computed(() => {
    const v = this.formValue();
    const camposTexto = [
      v.identificacao.nome,
      v.identificacao.atendimento,
      v.identificacao.sexo,
      v.anamnese.queixa,
      v.anamnese.historia,
    ];
    const camposNumericos = [
      v.identificacao.idade,
      v.anamnese.tempoValor,
      v.vitais.pas,
      v.vitais.pad,
      v.vitais.fc,
      v.vitais.fr,
      v.vitais.temp,
      v.vitais.spo2,
      v.vitais.glicemia,
    ];
    const total = camposTexto.length + camposNumericos.length + 3;
    let preenchido = 0;
    camposTexto.forEach((campo) => {
      if (campo.trim() !== '') preenchido++;
    });
    camposNumericos.forEach((campo) => {
      if (campo !== null) preenchido++;
    });
    if (this.indiceDiscriminador() !== null) preenchido++;
    if (this.corFinal() !== null) preenchido++;
    if (v.manchester.assinatura.nome.trim() !== '' && v.manchester.assinatura.coren.trim() !== '') {
      preenchido++;
    }
    return total ? Math.round((preenchido / total) * 100) : 0;
  });

  constructor() {
    this.form.controls.identificacao.controls.chegada.setValue(
      new Date().toTimeString().slice(0, 5),
    );

    afterNextRender(() => {
      const secoes = this.host.nativeElement.querySelectorAll<HTMLElement>('section[id]');
      const observer = new IntersectionObserver(
        (entries) => {
          for (const entry of entries) {
            if (entry.isIntersecting) {
              this.secaoAtiva.set(entry.target.id as SecaoId);
            }
          }
        },
        { rootMargin: '-15% 0px -70% 0px', threshold: 0 },
      );
      secoes.forEach((secao) => observer.observe(secao));
    });
  }

  protected selecionarClassificacaoFinal(cor: Cor): void {
    if (this.assinado()) return;
    this.corFinal.set(cor);
  }

  protected registrarHorario(): void {
    const agora = new Date();
    this.horarioRegistrado.set(
      `Registrado às ${agora.toLocaleTimeString('pt-BR')} de ${agora.toLocaleDateString('pt-BR')}`,
    );
  }

  protected assinarDigitalmente(): void {
    const cor = this.corFinal();
    const { nome, coren } = this.form.controls.manchester.controls.assinatura.getRawValue();
    const horario = this.horarioRegistrado();

    if (!cor) {
      this.erroAssinatura.set('Selecione a classificação final antes de assinar.');
      return;
    }
    if (!nome.trim() || !coren.trim()) {
      this.erroAssinatura.set('Informe nome e COREN do enfermeiro responsável.');
      return;
    }
    if (!horario) {
      this.erroAssinatura.set('Registre o horário da triagem antes de assinar.');
      return;
    }

    this.erroAssinatura.set(null);
    this.codigoAssinatura.set(this.gerarCodigo(`${nome}${coren}${horario}${cor}`));
    this.assinado.set(true);
    this.form.disable();
    this.snackBar.open('Triagem registrada e assinada com sucesso.', 'Fechar', { duration: 4000 });
  }

  protected reabrirRegistro(): void {
    this.assinado.set(false);
    this.codigoAssinatura.set(null);
    this.erroAssinatura.set(null);
    this.form.enable();
    if (this.form.controls.comorbidades.controls.nenhuma.value) {
      this.form.controls.comorbidades.controls.itens.disable();
      this.form.controls.comorbidades.controls.outras.disable();
    }
  }

  private gerarCodigo(base: string): string {
    let hash = 0;
    for (let i = 0; i < base.length; i++) {
      hash = (hash * 31 + base.charCodeAt(i)) >>> 0;
    }
    return `TR-${hash.toString(16).toUpperCase().padStart(6, '0').slice(0, 6)}`;
  }
}
