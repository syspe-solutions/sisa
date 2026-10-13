import { provideHttpClient } from '@angular/common/http';
import { provideHttpClientTesting } from '@angular/common/http/testing';
import { ComponentFixture, TestBed } from '@angular/core/testing';

import { provideAuthTesting } from '../../../../../testing/auth-testing';
import { DoctorCall } from './doctor-call';

describe('DoctorCall', () => {
  let component: DoctorCall;
  let fixture: ComponentFixture<DoctorCall>;

  beforeEach(async () => {
    await TestBed.configureTestingModule({
      imports: [DoctorCall],
      providers: [provideHttpClient(), provideHttpClientTesting(), provideAuthTesting(['medicina'])],
    }).compileComponents();

    fixture = TestBed.createComponent(DoctorCall);
    component = fixture.componentInstance;
    await fixture.whenStable();
  });

  it('should create', () => {
    expect(component).toBeTruthy();
  });

  it('renders the call station in patient mode', () => {
    fixture.detectChanges();
    const host = fixture.nativeElement as HTMLElement;

    expect(host.querySelector('app-call-station')).toBeTruthy();
    expect(host.textContent).toContain('Consultório');
  });
});
