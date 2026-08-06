import { ComponentFixture, TestBed } from '@angular/core/testing';
import { provideNoopAnimations } from '@angular/platform-browser/animations';

import { Triagem } from './triagem';

describe('Triagem', () => {
  let component: Triagem;
  let fixture: ComponentFixture<Triagem>;

  beforeEach(async () => {
    await TestBed.configureTestingModule({
      imports: [Triagem],
      providers: [provideNoopAnimations()],
    }).compileComponents();

    fixture = TestBed.createComponent(Triagem);
    component = fixture.componentInstance;
    await fixture.whenStable();
  });

  it('should create', () => {
    expect(component).toBeTruthy();
  });
});
