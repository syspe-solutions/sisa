import { provideHttpClient } from '@angular/common/http';
import { HttpTestingController, provideHttpClientTesting } from '@angular/common/http/testing';
import { ComponentFixture, TestBed } from '@angular/core/testing';

import { provideAuthTesting } from '../../../../../testing/auth-testing';
import { ToastService } from '../../../../shared/components/toast/toast.service';
import { Clinic } from './clinic';

describe('Clinic', () => {
  let fixture: ComponentFixture<Clinic>;
  let http: HttpTestingController;
  let host: HTMLElement;

  async function setup(clinic: object | null) {
    await TestBed.configureTestingModule({
      imports: [Clinic],
      providers: [provideHttpClient(), provideHttpClientTesting(), provideAuthTesting(['admin'])],
    }).compileComponents();

    http = TestBed.inject(HttpTestingController);
    fixture = TestBed.createComponent(Clinic);
    host = fixture.nativeElement;
    fixture.detectChanges();
    const request = http.expectOne((req) => req.method === 'GET' && req.url.endsWith('/clinic'));
    if (clinic) {
      request.flush(clinic);
    } else {
      request.flush(
        { status: 404, error: 'Not found', message: 'The clinic of this installation is not configured', details: [] },
        { status: 404, statusText: 'Not Found' },
      );
    }
    await fixture.whenStable();
    fixture.detectChanges();
  }

  const type = (selector: string, value: string) => {
    const input = host.querySelector<HTMLInputElement>(selector)!;
    input.value = value;
    input.dispatchEvent(new Event('input'));
  };

  afterEach(() => http.verify());

  it('fills the form with the clinic of the installation', async () => {
    await setup({ name: 'Clínica Vida', cnpj: '12.345.678/0001-95', cnes: '1234567' });

    expect(host.querySelector<HTMLInputElement>('input[formControlName="name"]')!.value).toBe('Clínica Vida');
    expect(host.querySelector<HTMLInputElement>('input[formControlName="cnpj"]')!.value).toBe('12.345.678/0001-95');
    expect(host.querySelector<HTMLInputElement>('input[formControlName="cnes"]')!.value).toBe('1234567');
  });

  it('saves the trimmed name and sends blank documents as null', async () => {
    await setup({ name: 'Clínica Vida', cnpj: '12.345.678/0001-95', cnes: null });
    const toast = TestBed.inject(ToastService);

    type('input[formControlName="name"]', '  Clínica Nova ');
    type('input[formControlName="cnpj"]', '  ');
    host.querySelector<HTMLFormElement>('form')!.dispatchEvent(new Event('submit'));

    const put = http.expectOne((req) => req.method === 'PUT' && req.url.endsWith('/clinic'));
    expect(put.request.body).toEqual({ name: 'Clínica Nova', cnpj: null, cnes: null });
    put.flush({ name: 'Clínica Nova', cnpj: null, cnes: null });

    expect(toast.message()).toBe('Dados da clínica salvos.');
  });

  it('does not submit without a name', async () => {
    await setup({ name: 'Clínica Vida', cnpj: null, cnes: null });

    type('input[formControlName="name"]', '');
    host.querySelector<HTMLFormElement>('form')!.dispatchEvent(new Event('submit'));

    http.expectNone((req) => req.method === 'PUT');
  });

  it('shows the API reason when a document is malformed', async () => {
    await setup({ name: 'Clínica Vida', cnpj: null, cnes: null });

    type('input[formControlName="cnes"]', '12');
    host.querySelector<HTMLFormElement>('form')!.dispatchEvent(new Event('submit'));
    http
      .expectOne((req) => req.method === 'PUT')
      .flush(
        { status: 400, error: 'Invalid data', message: 'CNES inválido: 12', details: [] },
        { status: 400, statusText: 'Bad Request' },
      );
    await fixture.whenStable();
    fixture.detectChanges();

    expect(host.querySelector('.error-text')!.textContent).toContain('CNES inválido: 12');
  });

  it('reports a failure to load instead of showing an empty form', async () => {
    await setup(null);

    expect(host.querySelector('.error-text')!.textContent).toContain('not configured');
    expect(host.querySelector('form')).toBeNull();
  });
});
