import { HttpErrorResponse } from '@angular/common/http';

import { apiErrorMessage } from './api-error';

const failure = (status: number, error: unknown = null) => new HttpErrorResponse({ status, error });

describe('apiErrorMessage', () => {
  it('prefers the message the server sent, even on 401 (a wrong password is not an expired session)', () => {
    expect(apiErrorMessage(failure(401, { message: 'E-mail ou senha inválidos' }), 'x')).toBe('E-mail ou senha inválidos');
  });

  it('joins validation details', () => {
    expect(apiErrorMessage(failure(400, { message: 'Invalid', details: ['cpf: must not be blank', 'age: invalid'] }), 'x')).toBe(
      'cpf: must not be blank — age: invalid',
    );
  });

  it('explains an unreachable server', () => {
    expect(apiErrorMessage(failure(0), 'x')).toContain('conectar ao servidor');
  });

  it('falls back to a status-based sentence when the server sent nothing', () => {
    expect(apiErrorMessage(failure(401), 'x')).toContain('sessão expirou');
    expect(apiErrorMessage(failure(403), 'x')).toContain('permissão');
    expect(apiErrorMessage(failure(500), 'Falhou')).toBe('Falhou');
  });

  it('uses the fallback for anything that is not an HTTP error', () => {
    expect(apiErrorMessage(new Error('boom'), 'Falhou')).toBe('Falhou');
  });
});
