import { provideHttpClient } from '@angular/common/http';
import { HttpTestingController, provideHttpClientTesting } from '@angular/common/http/testing';
import { TestBed } from '@angular/core/testing';
import { Router, provideRouter } from '@angular/router';

import { MeResponse } from './account-api.types';
import { AuthSession } from './auth-session';

const ana: MeResponse = {
  id: '1',
  email: 'ana@clinica.com',
  name: 'Ana Souza',
  licenseNumber: null,
  mustChangePassword: false,
  roles: ['enfermagem'],
};

describe('AuthSession', () => {
  let session: AuthSession;
  let http: HttpTestingController;

  beforeEach(() => {
    TestBed.configureTestingModule({
      providers: [provideRouter([]), provideHttpClient(), provideHttpClientTesting()],
    });
    session = TestBed.inject(AuthSession);
    http = TestBed.inject(HttpTestingController);
  });

  afterEach(() => http.verify());

  it('knows nothing until the backend answers', () => {
    expect(session.me()).toBeUndefined();
    expect(session.hasAny(['admin'])).toBe(false);
  });

  it('loads the user from /me once and shares the answer', () => {
    const answers: (MeResponse | null)[] = [];
    session.load().subscribe((me) => answers.push(me));
    session.load().subscribe((me) => answers.push(me));

    http.expectOne((req) => req.url.endsWith('/me')).flush(ana);

    expect(answers).toEqual([ana, ana]);
    session.load().subscribe((me) => answers.push(me));
    http.expectNone((req) => req.url.endsWith('/me'));
    expect(answers.length).toBe(3);
    expect(session.me()).toEqual(ana);
  });

  it('treats a 401 from /me as "signed out"', () => {
    let result: MeResponse | null | undefined;
    session.load().subscribe((me) => (result = me));

    http.expectOne((req) => req.url.endsWith('/me')).flush({}, { status: 401, statusText: 'Unauthorized' });

    expect(result).toBeNull();
    expect(session.me()).toBeNull();
  });

  it('signs in and remembers the user', () => {
    session.login('ana@clinica.com', 'senha').subscribe();

    const request = http.expectOne((req) => req.url.endsWith('/auth/login'));
    expect(request.request.method).toBe('POST');
    expect(request.request.body).toEqual({ email: 'ana@clinica.com', password: 'senha' });
    request.flush(ana);

    expect(session.me()).toEqual(ana);
    expect(session.hasAny(['enfermagem'])).toBe(true);
    expect(session.hasAny(['admin'])).toBe(false);
  });

  it('signs out, forgets the user and goes to the sign-in page', () => {
    const navigate = vi.spyOn(TestBed.inject(Router), 'navigate').mockResolvedValue(true);
    session.login('ana@clinica.com', 'senha').subscribe();
    http.expectOne((req) => req.url.endsWith('/auth/login')).flush(ana);

    session.logout();
    http.expectOne((req) => req.url.endsWith('/auth/logout')).flush(null);

    expect(session.me()).toBeNull();
    expect(navigate).toHaveBeenCalledWith(['/login']);
  });

  it('signs the user out locally even if the logout call fails', () => {
    const navigate = vi.spyOn(TestBed.inject(Router), 'navigate').mockResolvedValue(true);
    session.logout();

    http.expectOne((req) => req.url.endsWith('/auth/logout')).flush({}, { status: 500, statusText: 'Error' });

    expect(session.me()).toBeNull();
    expect(navigate).toHaveBeenCalledWith(['/login']);
  });

  it('re-reads /me after a password change so the "must change" flag is the server\'s truth', () => {
    session.login('ana@clinica.com', 'provisoria').subscribe();
    http.expectOne((req) => req.url.endsWith('/auth/login')).flush({ ...ana, mustChangePassword: true });
    expect(session.me()?.mustChangePassword).toBe(true);

    session.changePassword('provisoria', 'senha-nova-1').subscribe();
    const change = http.expectOne((req) => req.url.endsWith('/auth/change-password'));
    expect(change.request.body).toEqual({ currentPassword: 'provisoria', newPassword: 'senha-nova-1' });
    change.flush(null, { status: 204, statusText: 'No Content' });
    http.expectOne((req) => req.url.endsWith('/me')).flush(ana);

    expect(session.me()?.mustChangePassword).toBe(false);
  });

  it('picks a landing screen by role', () => {
    const landing = (roles: string[]) => session.landingFor({ ...ana, roles });

    expect(landing(['recepcao'])).toBe('/recepcao');
    expect(landing(['enfermagem'])).toBe('/triagem');
    expect(landing(['medicina'])).toBe('/pacientes');
    expect(landing(['admin'])).toBe('/usuarios');
    expect(landing([])).toBe('/sem-acesso');
    // Reception wins for someone who is both reception and admin: that is their daily screen.
    expect(landing(['admin', 'recepcao'])).toBe('/recepcao');
  });

  it('forgets everything on clear()', () => {
    session.login('ana@clinica.com', 'senha').subscribe();
    http.expectOne((req) => req.url.endsWith('/auth/login')).flush(ana);

    session.clear();

    expect(session.me()).toBeNull();
  });
});
