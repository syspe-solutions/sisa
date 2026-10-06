import { formatCpf } from './cpf-mask';

describe('formatCpf', () => {
  it('formats progressively as the user types', () => {
    expect(formatCpf('1')).toBe('1');
    expect(formatCpf('1234')).toBe('123.4');
    expect(formatCpf('1234567')).toBe('123.456.7');
    expect(formatCpf('1234567890')).toBe('123.456.789-0');
    expect(formatCpf('12345678901')).toBe('123.456.789-01');
  });

  it('drops non-digits and anything past 11 digits', () => {
    expect(formatCpf('123.456.789-01xyz99')).toBe('123.456.789-01');
    expect(formatCpf('abc')).toBe('');
  });

  it('keeps an already formatted CPF unchanged', () => {
    expect(formatCpf('123.456.789-01')).toBe('123.456.789-01');
  });
});
