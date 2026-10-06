import { provideHttpClient } from '@angular/common/http';
import { HttpTestingController, provideHttpClientTesting } from '@angular/common/http/testing';
import { TestBed } from '@angular/core/testing';
import { ActivatedRouteSnapshot, CanActivateFn, Router, RouterStateSnapshot, UrlTree, provideRouter } from '@angular/router';
import { Observable, firstValueFrom } from 'rxjs';

import { MeResponse } from '../auth/account-api.types';
import { guestOnly, landingGuard, requireAuthority, requireSession } from './auth.guards';

const base: MeResponse = {
  id: '1',
  email: 'ana@clinica.com',
  name: 'Ana',
  licenseNumber: null,
  mustChangePassword: false,
  roles: ['enfermagem'],
};

describe('route guards', () => {
  let http: HttpTestingController;
  let router: Router;

  beforeEach(() => {
    TestBed.configureTestingModule({
      providers: [provideRouter([]), provideHttpClient(), provideHttpClientTesting()],
    });
    http = TestBed.inject(HttpTestingController);
    router = TestBed.inject(Router);
  });

  afterEach(() => http.verify());

  /** Runs a guard against `url`, answering the /me call with `me` (null = 401). */
  async function run(guard: CanActivateFn, url: string, me: MeResponse | null): Promise<boolean | string> {
    const state = { url } as RouterStateSnapshot;
    const result = TestBed.runInInjectionContext(() => guard({} as ActivatedRouteSnapshot, state)) as Observable<boolean | UrlTree>;
    const pending = firstValueFrom(result);
    const request = http.expectOne((req) => req.url.endsWith('/me'));
    if (me) request.flush(me);
    else request.flush({}, { status: 401, statusText: 'Unauthorized' });
    const outcome = await pending;
    return typeof outcome === 'boolean' ? outcome : router.serializeUrl(outcome);
  }

  describe('requireAuthority', () => {
    it('sends anonymous visitors to sign in, remembering where they were going', async () => {
      expect(await run(requireAuthority('admin'), '/usuarios', null)).toBe('/login?returnUrl=%2Fusuarios');
    });

    it('lets a user with a matching authority in', async () => {
      expect(await run(requireAuthority('enfermagem', 'admin'), '/triagem', base)).toBe(true);
    });

    it('sends a user without the authority to the screen that suits their role', async () => {
      expect(await run(requireAuthority('admin'), '/usuarios', base)).toBe('/triagem');
    });

    it('sends someone with no role at all to the "no access" page', async () => {
      expect(await run(requireAuthority('admin'), '/usuarios', { ...base, roles: [] })).toBe('/sem-acesso');
    });

    it('holds back everything while a temporary password is pending', async () => {
      expect(await run(requireAuthority('enfermagem'), '/triagem', { ...base, mustChangePassword: true })).toBe(
        '/alterar-senha',
      );
    });
  });

  describe('requireSession', () => {
    it('lets any signed-in user in, even with a temporary password', async () => {
      expect(await run(requireSession, '/alterar-senha', { ...base, mustChangePassword: true })).toBe(true);
    });

    it('sends anonymous visitors to sign in', async () => {
      expect(await run(requireSession, '/alterar-senha', null)).toBe('/login?returnUrl=%2Falterar-senha');
    });
  });

  describe('landingGuard', () => {
    it('sends anonymous visitors to sign in', async () => {
      expect(await run(landingGuard, '/', null)).toBe('/login');
    });

    it('sends people with a pending temporary password to change it', async () => {
      expect(await run(landingGuard, '/', { ...base, mustChangePassword: true })).toBe('/alterar-senha');
    });

    it('sends everyone else to their landing screen', async () => {
      expect(await run(landingGuard, '/', { ...base, roles: ['recepcao'] })).toBe('/recepcao');
    });
  });

  describe('guestOnly', () => {
    it('shows the sign-in page to anonymous visitors', async () => {
      expect(await run(guestOnly, '/login', null)).toBe(true);
    });

    it('does not show the sign-in page to someone already signed in', async () => {
      expect(await run(guestOnly, '/login', base)).toBe('/triagem');
    });
  });
});
