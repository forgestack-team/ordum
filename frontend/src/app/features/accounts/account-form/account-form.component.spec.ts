import { provideHttpClient } from '@angular/common/http';
import { HttpTestingController, provideHttpClientTesting } from '@angular/common/http/testing';
import { ComponentFixture, TestBed } from '@angular/core/testing';
import { provideRouter } from '@angular/router';
import { AccountFormComponent } from './account-form.component';

describe('AccountFormComponent', () => {
  let fixture: ComponentFixture<AccountFormComponent>;
  let component: AccountFormComponent;
  let httpTesting: HttpTestingController;

  beforeEach(async () => {
    await TestBed.configureTestingModule({
      imports: [AccountFormComponent],
      providers: [
        provideHttpClient(),
        provideHttpClientTesting(),
        provideRouter([{ path: 'accounts', component: AccountFormComponent }]),
      ],
    }).compileComponents();

    fixture = TestBed.createComponent(AccountFormComponent);
    component = fixture.componentInstance;
    httpTesting = TestBed.inject(HttpTestingController);
    fixture.detectChanges();
  });

  afterEach(() => {
    httpTesting.verify();
  });

  it('should not offer INVESTMENT as an account type', () => {
    const compiled = fixture.nativeElement as HTMLElement;
    const options = Array.from(compiled.querySelectorAll('#type option')).map((o) =>
      o.getAttribute('value'),
    );
    expect(options).toEqual(['CHECKING', 'SAVINGS', 'CASH']);
  });

  it('should reject whitespace-only name and institution without submitting', () => {
    component['form'].patchValue({
      name: '   ',
      institution: '   ',
      type: 'CHECKING',
      initialBalance: 100,
      referenceDate: '2026-12-11',
      visibleInDashboard: true,
    });

    component.onSubmit();

    expect(component['form'].invalid).toBe(true);
    httpTesting.expectNone('/api/v1/accounts');
  });

  it('should trim name and institution and send visibleInDashboard and referenceDate', () => {
    component['form'].patchValue({
      name: '  Conta Principal  ',
      institution: '  Nubank  ',
      type: 'CHECKING',
      initialBalance: 250,
      referenceDate: '2026-12-11',
      visibleInDashboard: false,
    });

    component.onSubmit();

    const req = httpTesting.expectOne('/api/v1/accounts');
    expect(req.request.method).toBe('POST');
    expect(req.request.body).toEqual({
      name: 'Conta Principal',
      institution: 'Nubank',
      type: 'CHECKING',
      initialBalance: 250,
      referenceDate: '2026-12-11',
      visibleInDashboard: false,
    });
    req.flush({ id: '1', ...req.request.body, balance: 250 });
  });
});
