import { Directive, ElementRef, HostListener, inject } from '@angular/core';
import { NgControl } from '@angular/forms';

/** Formats a CPF input as the user types: 000.000.000-00 (digits only, max 11). */
export function formatCpf(value: string): string {
  const digits = value.replace(/\D/g, '').slice(0, 11);
  return digits
    .replace(/^(\d{3})(\d)/, '$1.$2')
    .replace(/^(\d{3})\.(\d{3})(\d)/, '$1.$2.$3')
    .replace(/^(\d{3})\.(\d{3})\.(\d{3})(\d)/, '$1.$2.$3-$4');
}

@Directive({ selector: 'input[appCpfMask]' })
export class CpfMask {
  private readonly control = inject(NgControl);
  private readonly input = inject<ElementRef<HTMLInputElement>>(ElementRef).nativeElement;

  @HostListener('input')
  protected onInput(): void {
    this.control.control?.setValue(formatCpf(this.input.value), { emitEvent: false });
  }
}
