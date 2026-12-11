import { provideHttpClient } from '@angular/common/http';
import { HttpTestingController, provideHttpClientTesting } from '@angular/common/http/testing';
import { ComponentFixture, TestBed } from '@angular/core/testing';
import { Dashboard } from './dashboard';

describe('Dashboard Component', () => {
  let fixture: ComponentFixture<Dashboard>;
  let httpTesting: HttpTestingController;

  beforeEach(async () => {
    await TestBed.configureTestingModule({
      imports: [Dashboard],
      providers: [provideHttpClient(), provideHttpClientTesting()],
    }).compileComponents();

    httpTesting = TestBed.inject(HttpTestingController);
  });

  afterEach(() => {
    httpTesting.verify();
  });

  it('should create the component', () => {
    fixture = TestBed.createComponent(Dashboard);
    expect(fixture.componentInstance).toBeTruthy();
  });

  it('should set status to Online when API responds successfully', () => {
    fixture = TestBed.createComponent(Dashboard);
    fixture.detectChanges();

    const req = httpTesting.expectOne('/api/v1/ping');
    req.flush('pong');
    const summaryReq = httpTesting.expectOne('/api/v1/dashboard/summary');
    summaryReq.flush(null);

    fixture.detectChanges();

    const compiled = fixture.nativeElement as HTMLElement;
    expect(compiled.querySelector('.status-online')?.textContent?.trim()).toContain('Online');
  });

  it('should set status to Offline when API responds with error', () => {
    fixture = TestBed.createComponent(Dashboard);
    fixture.detectChanges();

    const req = httpTesting.expectOne('/api/v1/ping');
    req.flush('', { status: 500, statusText: 'Erro' });
    const summaryReq = httpTesting.expectOne('/api/v1/dashboard/summary');
    summaryReq.flush('', { status: 500, statusText: 'Erro' });

    fixture.detectChanges();

    const compiled = fixture.nativeElement as HTMLElement;
    expect(compiled.querySelector('.status-offline')?.textContent?.trim()).toContain('Offline');
  });

  it('should display a warning banner when summary query fails', () => {
    fixture = TestBed.createComponent(Dashboard);
    fixture.detectChanges();

    const req = httpTesting.expectOne('/api/v1/ping');
    req.flush('pong');
    const summaryReq = httpTesting.expectOne('/api/v1/dashboard/summary');
    summaryReq.flush('', { status: 500, statusText: 'Erro' });

    fixture.detectChanges();

    const compiled = fixture.nativeElement as HTMLElement;
    const warning = compiled.querySelector('.alert-warning');
    expect(warning?.textContent).toContain('dados de exemplo');
  });
});
