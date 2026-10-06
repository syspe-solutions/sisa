import { HttpClient, provideHttpClient, withInterceptors } from '@angular/common/http';
import { HttpTestingController, provideHttpClientTesting } from '@angular/common/http/testing';
import { TestBed } from '@angular/core/testing';
import { Router, provideRouter } from '@angular/router';

import { environment } from '../../../environments/environment';
import { AuthSession } from '../auth/auth-session';
import { authErrorInterceptor } from './auth-error.interceptor';

describe('authErrorInterceptor', () => {
  let http: HttpClient;
  let backend: HttpTestingController;
  let session: AuthSession;
  let navigate: ReturnType<typeof vi.spyOn>;

  beforeEach(() => {
    TestBed.configureTestingModule({
      providers: [provideRouter([]), provideHttpClient(withInterceptors([authErrorInterceptor])), provideHttpClientTesting()],
    });
    http = TestBed.inject(HttpClient);
    backend = TestBed.inject(HttpTestingController);
    session = TestBed.inject(AuthSession);
    navigate = vi.spyOn(TestBed.inject(Router), 'navigate').mockResolvedValue(true);
  });

  afterEach(() => backend.verify());

  function fail(path: string, status: number, body: object = {}): Promise<unknown> {
    const result = new Promise((resolve) => http.get(`${environment.apiUrl}${path}`).subscribe({ error: resolve }));
    backend.expectOne(`${environment.apiUrl}${path}`).flush(body, { status, statusText: 'x' });
    return result;
  }

  it('sends the user to sign in when the session is gone (401) and still reports the error', async () => {
    const clear = vi.spyOn(session, 'clear');

    const error = (await fail('/patients', 401)) as { status: number };

    expect(error.status).toBe(401);
    expect(clear).toHaveBeenCalled();
    expect(navigate).toHaveBeenCalledWith(['/login'], { queryParams: { returnUrl: expect.any(String), expired: 1 } });
  });

  it('leaves the 401 of /me alone: it just means nobody is signed in', async () => {
    await fail('/me', 401);

    expect(navigate).not.toHaveBeenCalled();
  });

  it('leaves the 401 of a failed sign-in alone: it is a wrong password, not an expired session', async () => {
    await fail('/auth/login', 401);

    expect(navigate).not.toHaveBeenCalled();
  });

  it('sends the user to change a temporary password when the backend asks for it', async () => {
    await fail('/patients', 403, { error: 'PASSWORD_CHANGE_REQUIRED' });

    expect(navigate).toHaveBeenCalledWith(['/alterar-senha']);
  });

  it('does not redirect on an ordinary 403', async () => {
    await fail('/users', 403, { error: 'Forbidden' });

    expect(navigate).not.toHaveBeenCalled();
  });

  it('ignores errors from other servers', async () => {
    const result = new Promise((resolve) => http.get('https://example.com/data').subscribe({ error: resolve }));
    backend.expectOne('https://example.com/data').flush({}, { status: 401, statusText: 'x' });
    await result;

    expect(navigate).not.toHaveBeenCalled();
  });
});
