import { provideHttpClient } from '@angular/common/http';
import { provideHttpClientTesting } from '@angular/common/http/testing';
import { ComponentFixture, TestBed } from '@angular/core/testing';

import { provideAuthTesting } from '../../../../../testing/auth-testing';
import { CounterCall } from './counter-call';

describe('CounterCall', () => {
  let component: CounterCall;
  let fixture: ComponentFixture<CounterCall>;

  beforeEach(async () => {
    await TestBed.configureTestingModule({
      imports: [CounterCall],
      providers: [provideHttpClient(), provideHttpClientTesting(), provideAuthTesting(['recepcao'])],
    }).compileComponents();

    fixture = TestBed.createComponent(CounterCall);
    component = fixture.componentInstance;
    await fixture.whenStable();
  });

  it('should create', () => {
    expect(component).toBeTruthy();
  });

  it('renders the counter call station in entrant mode', () => {
    fixture.detectChanges();
    const host = fixture.nativeElement as HTMLElement;

    expect(host.querySelector('app-call-station')).toBeTruthy();
    expect(host.textContent).toContain('Balcão');
  });
});
