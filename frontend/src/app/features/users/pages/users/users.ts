import { ChangeDetectionStrategy, Component, DestroyRef, computed, inject, signal } from '@angular/core';
import { takeUntilDestroyed } from '@angular/core/rxjs-interop';
import { NonNullableFormBuilder, ReactiveFormsModule, Validators } from '@angular/forms';
import { Subject, Subscription, debounceTime, distinctUntilChanged } from 'rxjs';

import { apiErrorMessage } from '../../../../shared/utils/api-error';
import { Page } from '../../../../shared/models/page';
import { RoleApi, UserApi } from '../../data-access/user-api';
import { RoleResponse, UserResponse } from '../../data-access/user-api.types';
import { AuthSession } from '../../../../core/auth/auth-session';
import { CpfMask } from '../../../../shared/directives/cpf-mask';
import { Field } from '../../../../shared/components/field/field';
import { PageHeader } from '../../../../shared/components/page-header/page-header';
import { Icon } from '../../../../shared/components/icon/icon';
import { Pagination } from '../../../../shared/components/pagination/pagination';
import { SectionCard } from '../../../../shared/components/section-card/section-card';
import { SidePanel } from '../../../../shared/components/side-panel/side-panel';
import { ToastService } from '../../../../shared/components/toast/toast.service';

const PAGE_SIZE = 15;
const SEARCH_DEBOUNCE_MS = 300;
const MIN_PASSWORD_LENGTH = 8;

type PanelState = { mode: 'create' } | { mode: 'edit'; user: UserResponse };
type StatusFilter = 'all' | 'active' | 'inactive';

@Component({
  selector: 'app-users',
  imports: [ReactiveFormsModule, CpfMask, Field, PageHeader, Icon, Pagination, SectionCard, SidePanel],
  templateUrl: './users.html',
  styleUrl: './users.scss',
  changeDetection: ChangeDetectionStrategy.OnPush,
})
export class Users {
  private readonly fb = inject(NonNullableFormBuilder);
  private readonly userApi = inject(UserApi);
  private readonly roleApi = inject(RoleApi);
  private readonly toast = inject(ToastService);
  private readonly destroyRef = inject(DestroyRef);
  private readonly currentUser = inject(AuthSession);

  private readonly searchTerms = new Subject<string>();
  private listRequest: Subscription | null = null;
  private query = '';
  private status: StatusFilter = 'all';

  protected readonly result = signal<Page<UserResponse> | null>(null);
  protected readonly roles = signal<RoleResponse[]>([]);
  protected readonly loading = signal(false);
  protected readonly listError = signal<string | null>(null);

  protected readonly panel = signal<PanelState | null>(null);
  protected readonly saving = signal(false);
  protected readonly formError = signal<string | null>(null);
  protected readonly confirmingDeactivate = signal<string | null>(null);
  protected readonly busyUserId = signal<string | null>(null);

  protected readonly myId = computed(() => this.currentUser.me()?.id ?? null);
  protected readonly editing = computed(() => this.panel()?.mode === 'edit');
  protected readonly panelTitle = computed(() => (this.editing() ? 'Editar usuário' : 'Novo usuário'));

  protected readonly form = this.fb.group({
    name: this.fb.control('', Validators.required),
    email: this.fb.control('', [Validators.required, Validators.email]),
    cpf: this.fb.control('', Validators.pattern(/^(\d{3}\.\d{3}\.\d{3}-\d{2})?$/)),
    licenseNumber: this.fb.control(''),
    roleIds: this.fb.control<string[]>([]),
    temporaryPassword: this.fb.control('', [Validators.required, Validators.minLength(MIN_PASSWORD_LENGTH)]),
  });

  protected readonly resetPasswordControl = this.fb.control('', [
    Validators.required,
    Validators.minLength(MIN_PASSWORD_LENGTH),
  ]);
  protected readonly resettingPassword = signal(false);
  protected readonly minPasswordLength = MIN_PASSWORD_LENGTH;

  constructor() {
    this.searchTerms
      .pipe(debounceTime(SEARCH_DEBOUNCE_MS), distinctUntilChanged(), takeUntilDestroyed(this.destroyRef))
      .subscribe((term) => {
        this.query = term;
        this.load(0);
      });
    this.destroyRef.onDestroy(() => this.listRequest?.unsubscribe());

    this.roleApi.list().subscribe({
      next: (roles) => this.roles.set(roles),
      error: (error) => this.toast.show(apiErrorMessage(error, 'Não foi possível carregar os papéis.')),
    });
    this.load(0);
  }

  protected onSearch(term: string): void {
    this.searchTerms.next(term.trim());
  }

  protected onStatusChange(status: string): void {
    this.status = status as StatusFilter;
    this.load(0);
  }

  protected load(page: number): void {
    // A newer request supersedes an older one so a slow response never overwrites fresh results.
    this.listRequest?.unsubscribe();
    this.loading.set(true);
    this.listError.set(null);
    const active = this.status === 'all' ? null : this.status === 'active';
    this.listRequest = this.userApi.search(this.query, active, page, PAGE_SIZE).subscribe({
      next: (result) => {
        this.result.set(result);
        this.loading.set(false);
      },
      error: (error) => {
        this.loading.set(false);
        this.listError.set(apiErrorMessage(error, 'Não foi possível carregar os usuários.'));
      },
    });
  }

  protected openCreate(): void {
    this.form.reset();
    this.form.controls.email.enable();
    this.form.controls.temporaryPassword.enable();
    this.resetPasswordControl.reset();
    this.formError.set(null);
    this.panel.set({ mode: 'create' });
  }

  protected openEdit(user: UserResponse): void {
    this.form.reset({
      name: user.name,
      email: user.email,
      cpf: user.cpf ?? '',
      licenseNumber: user.licenseNumber ?? '',
      roleIds: user.roles.map((role) => role.id),
    });
    // The email is the login identity: it identifies the account and cannot be changed.
    this.form.controls.email.disable();
    // Passwords are never edited with the profile: they have their own "reset" action.
    this.form.controls.temporaryPassword.disable();
    this.resetPasswordControl.reset();
    this.formError.set(null);
    this.panel.set({ mode: 'edit', user });
  }

  protected closePanel(): void {
    this.panel.set(null);
  }

  protected hasRole(roleId: string): boolean {
    return this.form.controls.roleIds.value.includes(roleId);
  }

  protected toggleRole(roleId: string, checked: boolean): void {
    const current = this.form.controls.roleIds.value;
    this.form.controls.roleIds.setValue(
      checked ? [...current, roleId] : current.filter((id) => id !== roleId),
    );
  }

  protected save(): void {
    const panel = this.panel();
    if (!panel) return;
    if (this.form.invalid) {
      this.form.markAllAsTouched();
      return;
    }

    const value = this.form.getRawValue();
    const profile = {
      name: value.name.trim(),
      cpf: value.cpf.trim() || null,
      licenseNumber: value.licenseNumber.trim() || null,
      roleIds: value.roleIds,
    };

    this.saving.set(true);
    this.formError.set(null);
    const call =
      panel.mode === 'edit'
        ? this.userApi.update(panel.user.id, profile)
        : this.userApi.create({ ...profile, email: value.email.trim(), temporaryPassword: value.temporaryPassword });

    call.subscribe({
      next: (saved) => {
        this.saving.set(false);
        this.panel.set(null);
        this.toast.show(
          panel.mode === 'edit'
            ? `Usuário ${saved.name} atualizado.`
            : `Usuário ${saved.name} cadastrado. Ele entra com ${saved.email} e troca a senha provisória no primeiro acesso.`,
        );
        this.load(this.result()?.page ?? 0);
      },
      error: (error) => {
        this.saving.set(false);
        this.formError.set(apiErrorMessage(error, 'Não foi possível salvar o usuário.'));
      },
    });
  }

  protected resetPassword(user: UserResponse): void {
    if (this.resetPasswordControl.invalid) {
      this.resetPasswordControl.markAsTouched();
      return;
    }
    this.resettingPassword.set(true);
    this.userApi.resetPassword(user.id, this.resetPasswordControl.value).subscribe({
      next: () => {
        this.resettingPassword.set(false);
        this.resetPasswordControl.reset();
        this.panel.set(null);
        this.toast.show(`Nova senha provisória definida para ${user.name}. Ela precisará trocá-la ao entrar.`, 6000);
        this.load(this.result()?.page ?? 0);
      },
      error: (error) => {
        this.resettingPassword.set(false);
        this.formError.set(apiErrorMessage(error, 'Não foi possível redefinir a senha.'));
      },
    });
  }

  protected askDeactivate(user: UserResponse): void {
    this.confirmingDeactivate.set(user.id);
  }

  protected cancelDeactivate(): void {
    this.confirmingDeactivate.set(null);
  }

  protected deactivate(user: UserResponse): void {
    this.changeStatus(user, this.userApi.deactivate(user.id), 'desativado');
  }

  protected activate(user: UserResponse): void {
    this.changeStatus(user, this.userApi.activate(user.id), 'reativado');
  }

  private changeStatus(user: UserResponse, call: ReturnType<UserApi['activate']>, done: string): void {
    this.busyUserId.set(user.id);
    call.subscribe({
      next: () => {
        this.busyUserId.set(null);
        this.confirmingDeactivate.set(null);
        this.toast.show(`Usuário ${user.name} ${done}.`);
        this.load(this.result()?.page ?? 0);
      },
      error: (error) => {
        this.busyUserId.set(null);
        this.confirmingDeactivate.set(null);
        this.toast.show(apiErrorMessage(error, 'Não foi possível alterar o status do usuário.'));
      },
    });
  }
}
