import { HttpErrorResponse } from '@angular/common/http';
import { ChangeDetectionStrategy, Component, computed, inject, signal } from '@angular/core';
import { AbstractControl, NonNullableFormBuilder, ReactiveFormsModule, ValidationErrors, Validators } from '@angular/forms';
import { Router, RouterLink } from '@angular/router';

import { apiErrorMessage } from '../../../../shared/utils/api-error';
import { AuthSession } from '../../../../core/auth/auth-session';
import { Field } from '../../../../shared/components/field/field';
import { Icon } from '../../../../shared/components/icon/icon';
import { ToastService } from '../../../../shared/components/toast/toast.service';

const MIN_LENGTH = 8;
const MAX_LENGTH = 72;

function passwordsMatch(group: AbstractControl): ValidationErrors | null {
  const next = group.get('newPassword')?.value;
  const confirmation = group.get('confirmation')?.value;
  return next && confirmation && next !== confirmation ? { mismatch: true } : null;
}

@Component({
  selector: 'app-change-password',
  imports: [ReactiveFormsModule, RouterLink, Field, Icon],
  templateUrl: './change-password.html',
  styleUrl: './change-password.scss',
  changeDetection: ChangeDetectionStrategy.OnPush,
})
export class ChangePassword {
  private readonly fb = inject(NonNullableFormBuilder);
  private readonly session = inject(AuthSession);
  private readonly router = inject(Router);
  private readonly toast = inject(ToastService);

  protected readonly minLength = MIN_LENGTH;
  protected readonly submitting = signal(false);
  protected readonly error = signal<string | null>(null);
  /** A temporary password: the person has no way out except choosing a new one. */
  protected readonly forced = computed(() => this.session.me()?.mustChangePassword === true);

  protected readonly form = this.fb.group(
    {
      currentPassword: this.fb.control('', Validators.required),
      newPassword: this.fb.control('', [
        Validators.required,
        Validators.minLength(MIN_LENGTH),
        Validators.maxLength(MAX_LENGTH),
      ]),
      confirmation: this.fb.control('', Validators.required),
    },
    { validators: passwordsMatch },
  );

  protected submit(): void {
    if (this.form.invalid) {
      this.form.markAllAsTouched();
      return;
    }
    const { currentPassword, newPassword } = this.form.getRawValue();
    if (currentPassword === newPassword) {
      this.error.set('A nova senha deve ser diferente da atual.');
      return;
    }

    this.submitting.set(true);
    this.error.set(null);
    this.session.changePassword(currentPassword, newPassword).subscribe({
      next: (me) => {
        this.submitting.set(false);
        this.toast.show('Senha alterada com sucesso.');
        void this.router.navigate([me ? this.session.landingFor(me) : '/login']);
      },
      error: (error: HttpErrorResponse) => {
        this.submitting.set(false);
        this.error.set(apiErrorMessage(error, 'Não foi possível alterar a senha.'));
      },
    });
  }

  protected signOut(): void {
    this.session.logout();
  }
}
