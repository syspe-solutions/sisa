// Synthesized "ding-dong" bell (Web Audio) — no audio asset to ship. Browsers keep
// an AudioContext suspended until a user gesture, so callers must `unlock()` from one.

// Inharmonic partial ratios + relative gains give a bell-like (metallic) timbre.
const PARTIALS: readonly (readonly [ratio: number, gain: number])[] = [
  [1, 1],
  [2.01, 0.6],
  [2.76, 0.45],
  [5.4, 0.25],
  [8.93, 0.12],
];
const STRIKES: readonly (readonly [offsetSeconds: number, hz: number])[] = [
  [0, 880],
  [0.55, 659.25],
];
const DECAY_SECONDS = 1.6;

export class CallBell {
  private context: AudioContext | null = null;

  get unlocked(): boolean {
    return this.context?.state === 'running';
  }

  async unlock(): Promise<boolean> {
    try {
      this.context ??= new AudioContext();
      await this.context.resume();
    } catch {
      return false;
    }
    return this.unlocked;
  }

  ring(): void {
    const context = this.context;
    if (!context || context.state !== 'running') return;

    const start = context.currentTime + 0.02;
    for (const [offset, hz] of STRIKES) {
      for (const [ratio, gain] of PARTIALS) {
        this.strike(context, start + offset, hz * ratio, 0.22 * gain);
      }
    }
  }

  close(): void {
    void this.context?.close();
    this.context = null;
  }

  private strike(context: AudioContext, at: number, hz: number, peak: number): void {
    const oscillator = context.createOscillator();
    const envelope = context.createGain();
    oscillator.type = 'sine';
    oscillator.frequency.value = hz;
    envelope.gain.setValueAtTime(0.0001, at);
    envelope.gain.exponentialRampToValueAtTime(peak, at + 0.01);
    envelope.gain.exponentialRampToValueAtTime(0.0001, at + DECAY_SECONDS);
    oscillator.connect(envelope).connect(context.destination);
    oscillator.start(at);
    oscillator.stop(at + DECAY_SECONDS + 0.05);
  }
}
