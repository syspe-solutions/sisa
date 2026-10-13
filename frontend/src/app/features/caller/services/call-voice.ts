import { CalledPanelItem } from '../data-access/caller-api.types';

const LANG = 'pt-BR';
const REPEATS = 2;

// Reads a call aloud with the browser's speech synthesis. Like audio, Chrome only
// lets it speak after a user gesture, so `prime()` must run from one.
export class CallVoice {
  private readonly synth: SpeechSynthesis | null =
    typeof speechSynthesis === 'undefined' ? null : speechSynthesis;

  get supported(): boolean {
    return this.synth !== null;
  }

  prime(): void {
    this.synth?.speak(new SpeechSynthesisUtterance(''));
  }

  announce(item: CalledPanelItem): void {
    if (!this.synth) return;
    this.synth.cancel();
    for (let i = 0; i < REPEATS; i++) {
      this.synth.speak(this.utterance(this.sentence(item)));
    }
  }

  cancel(): void {
    this.synth?.cancel();
  }

  // Digits are spaced so the voice reads "dois, zero, quatro" instead of "duzentos e quatro".
  private sentence(item: CalledPanelItem): string {
    const digits = item.code.split('').join(' ');
    const who = item.patientName ?? 'Dirija-se ao balcão';
    return `Senha ${digits}. ${who}. ${item.room}.`;
  }

  private utterance(text: string): SpeechSynthesisUtterance {
    const utterance = new SpeechSynthesisUtterance(text);
    utterance.lang = LANG;
    utterance.rate = 0.9;
    // Voices load asynchronously; fall back to `lang` alone when none is listed yet.
    const voice = this.synth?.getVoices().find((v) => v.lang.replace('_', '-') === LANG);
    if (voice) utterance.voice = voice;
    return utterance;
  }
}
