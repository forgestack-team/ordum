import { provideHttpClient } from '@angular/common/http';
import {
  HttpTestingController,
  provideHttpClientTesting,
} from '@angular/common/http/testing';
import { ComponentFixture, TestBed } from '@angular/core/testing';
import { provideRouter } from '@angular/router';

import { CategoriesListComponent } from './categories-list.component';

describe('CategoriesListComponent', () => {
  let fixture: ComponentFixture<CategoriesListComponent>;
  let http: HttpTestingController;

  beforeEach(async () => {
    await TestBed.configureTestingModule({
      imports: [CategoriesListComponent],
      providers: [
        provideRouter([]),
        provideHttpClient(),
        provideHttpClientTesting(),
      ],
    }).compileComponents();

    fixture = TestBed.createComponent(CategoriesListComponent);
    http = TestBed.inject(HttpTestingController);

    // Inicializa a tela e dispara a consulta de categorias.
    fixture.detectChanges();
  });

  afterEach(() => {
    // Confere se todas as chamadas HTTP foram tratadas.
    http.verify();
  });

  it('deve mostrar carregamento enquanto aguarda a API', () => {
    const request = http.expectOne('/api/v1/categories');

    expect(request.request.method).toBe('GET');
    expect(fixture.nativeElement.textContent).toContain(
      'Carregando categorias...',
    );
    expect(fixture.nativeElement.textContent).not.toContain(
      'Nenhuma categoria cadastrada.',
    );

    // Finaliza a chamada que estava aguardando resposta.
    request.flush([]);
    fixture.detectChanges();

    expect(fixture.nativeElement.textContent).not.toContain(
      'Carregando categorias...',
    );
  });

  it('deve apresentar os nomes e os tipos das categorias retornadas', () => {
    const request = http.expectOne('/api/v1/categories');

    request.flush([
      {
        id: '01900000-0000-7000-8000-000000000001',
        name: 'Salário',
        type: 'INCOME',
      },
      {
        id: '01900000-0000-7000-8000-000000000002',
        name: 'Alimentação',
        type: 'EXPENSE',
      },
    ]);

    fixture.detectChanges();

    const rows: NodeListOf<HTMLTableRowElement> =
      fixture.nativeElement.querySelectorAll('tbody tr');

    // Confere os valores que o usuário enxerga na tabela.
    expect(rows.length).toBe(2);
    expect(rows[0].textContent).toContain('Salário');
    expect(rows[0].textContent).toContain('Receita');
    expect(rows[1].textContent).toContain('Alimentação');
    expect(rows[1].textContent).toContain('Despesa');
    expect(
      fixture.nativeElement.querySelector('[role="alert"]'),
    ).toBeNull();
  });

  it('deve apresentar lista vazia quando a API retornar nenhuma categoria', () => {
    const request = http.expectOne('/api/v1/categories');

    request.flush([]);
    fixture.detectChanges();

    expect(fixture.nativeElement.textContent).toContain(
      'Nenhuma categoria cadastrada.',
    );
    expect(
      fixture.nativeElement.querySelector('table'),
    ).toBeNull();
    expect(
      fixture.nativeElement.querySelector('[role="alert"]'),
    ).toBeNull();

    const link: HTMLAnchorElement =
      fixture.nativeElement.querySelector('a');

    expect(link.getAttribute('href')).toBe('/categories/new');
  });

  it('deve diferenciar erro de lista vazia e permitir tentar novamente', () => {
    const request = http.expectOne('/api/v1/categories');

    // Simula indisponibilidade do servidor na primeira consulta.
    request.flush(
      { message: 'Serviço indisponível' },
      { status: 503, statusText: 'Service Unavailable' },
    );

    fixture.detectChanges();

    expect(
      fixture.nativeElement.querySelector('[role="alert"]').textContent,
    ).toContain('Não foi possível carregar as categorias.');

    expect(fixture.nativeElement.textContent).not.toContain(
      'Nenhuma categoria cadastrada.',
    );

    const retryButton: HTMLButtonElement =
      fixture.nativeElement.querySelector('button');

    expect(retryButton.textContent).toContain('Tentar novamente');

    // Clica no botão para comprovar que ele dispara outra consulta.
    retryButton.click();
    fixture.detectChanges();

    expect(fixture.nativeElement.textContent).toContain(
      'Carregando categorias...',
    );
    expect(
      fixture.nativeElement.querySelector('[role="alert"]'),
    ).toBeNull();

    const retry = http.expectOne('/api/v1/categories');

    expect(retry.request.method).toBe('GET');

    retry.flush([
      {
        id: '01900000-0000-7000-8000-000000000003',
        name: 'Transporte',
        type: 'EXPENSE',
      },
    ]);

    fixture.detectChanges();

    expect(fixture.nativeElement.textContent).toContain('Transporte');
    expect(fixture.nativeElement.textContent).not.toContain(
      'Carregando categorias...',
    );
    expect(
      fixture.nativeElement.querySelector('[role="alert"]'),
    ).toBeNull();
  });
});
