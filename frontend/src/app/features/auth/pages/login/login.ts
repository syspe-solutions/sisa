import { HttpErrorResponse } from '@angular/common/http';
import { ChangeDetectionStrategy, Component, inject, signal } from '@angular/core';
import { NonNullableFormBuilder, ReactiveFormsModule, Validators } from '@angular/forms';
import { ActivatedRoute, Router } from '@angular/router';

import { apiErrorMessage } from '../../../../shared/utils/api-error';
import { AuthSession } from '../../../../core/auth/auth-session';
import { Field } from '../../../../shared/components/field/field';
import { Icon } from '../../../../shared/components/icon/icon';

@Component({
  selector: 'app-login',
  imports: [ReactiveFormsModule, Field, Icon],
  templateUrl: './login.html',
  styleUrl: './login.scss',
  changeDetection: ChangeDetectionStrategy.OnPush,
})
export class Login {
  private readonly fb = inject(NonNullableFormBuilder);
  private readonly session = inject(AuthSession);
  private readonly router = inject(Router);
  private readonly route = inject(ActivatedRoute);

  protected readonly submitting = signal(false);
  protected readonly error = signal<string | null>(null);
  protected readonly showPassword = signal(false);
  protected readonly sessionExpired = this.route.snapshot.queryParamMap.has('expired');

  protected readonly form = this.fb.group({
    email: this.fb.control('', [Validators.required, Validators.email]),
    password: this.fb.control('', Validators.required),
  });

  protected submit(): void {
    if (this.form.invalid) {
      this.form.markAllAsTouched();
      return;
    }
    const { email, password } = this.form.getRawValue();
    this.submitting.set(true);
    this.error.set(null);

    this.session.login(email.trim(), password).subscribe({
      next: (me) => {
        this.submitting.set(false);
        if (me.mustChangePassword) {
          void this.router.navigate(['/alterar-senha']);
          return;
        }
        void this.router.navigateByUrl(this.destination() ?? this.session.landingFor(me));
      },
      error: (error: HttpErrorResponse) => {
        this.submitting.set(false);
        this.form.controls.password.reset();
        this.error.set(apiErrorMessage(error, 'Não foi possível entrar. Tente novamente.'));
      },
    });
  }

  /** Where the person was heading before being sent here — internal paths only (no open redirect). */
  private destination(): string | null {
    const target = this.route.snapshot.queryParamMap.get('returnUrl');
    return target && target.startsWith('/') && !target.startsWith('//') ? target : null;
  }
}
