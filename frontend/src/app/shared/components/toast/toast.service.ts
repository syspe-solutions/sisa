import { Injectable, signal } from '@angular/core';

@Injectable({ providedIn: 'root' })
export class ToastService {
  private readonly _message = signal<string | null>(null);
  private timeoutId: ReturnType<typeof setTimeout> | null = null;

  readonly message = this._message.asReadonly();

  show(text: string, durationMs = 4000): void {
    if (this.timeoutId !== null) clearTimeout(this.timeoutId);
    this._message.set(text);
    this.timeoutId = setTimeout(() => this._message.set(null), durationMs);
  }

  dismiss(): void {
    if (this.timeoutId !== null) clearTimeout(this.timeoutId);
    this._message.set(null);
  }
}
