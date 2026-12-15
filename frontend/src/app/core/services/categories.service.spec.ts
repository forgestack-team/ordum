import { provideHttpClient } from '@angular/common/http';
import {
  HttpTestingController,
  provideHttpClientTesting,
} from '@angular/common/http/testing';
import { TestBed } from '@angular/core/testing';

import { Category, CategoryRequest } from '../models/category.model';
import { CategoriesService } from './categories.service';

describe('CategoriesService', () => {
  let service: CategoriesService;
  let http: HttpTestingController;

  beforeEach(() => {
    TestBed.configureTestingModule({
      providers: [
        provideHttpClient(),
        provideHttpClientTesting(),
      ],
    });

    service = TestBed.inject(CategoriesService);
    http = TestBed.inject(HttpTestingController);
  });

  afterEach(() => {
    // Confere se nenhuma requisição ficou sem tratamento no teste.
    http.verify();
  });

  it('deve consultar as categorias no endpoint correto', () => {
    const categories: Category[] = [
      {
        id: '01900000-0000-7000-8000-000000000001',
        name: 'Alimentação',
        type: 'EXPENSE',
      },
    ];
    let result: Category[] | undefined;

    service.list().subscribe((response) => {
      result = response;
    });

    // Intercepta a chamada HTTP e devolve uma resposta simulada.
    const request = http.expectOne('/api/v1/categories');
    expect(request.request.method).toBe('GET');
    request.flush(categories);

    expect(result).toEqual(categories);
  });

  it('deve preservar uma lista vazia retornada pela API', () => {
    let result: Category[] | undefined;

    service.list().subscribe((response) => {
      result = response;
    });

    const request = http.expectOne('/api/v1/categories');
    request.flush([]);

    // Uma lista vazia não deve ser substituída por dados de exemplo.
    expect(result).toEqual([]);
  });

  it('deve enviar somente nome e tipo no cadastro', () => {
    const input: CategoryRequest = {
      name: 'Salário',
      type: 'INCOME',
    };
    const created: Category = {
      id: '01900000-0000-7000-8000-000000000002',
      ...input,
    };
    let result: Category | undefined;

    service.create(input).subscribe((response) => {
      result = response;
    });

    const request = http.expectOne('/api/v1/categories');
    expect(request.request.method).toBe('POST');
    expect(request.request.body).toEqual(input);
    expect(request.request.body.id).toBeUndefined();

    // Simula a resposta de criação com o identificador gerado no backend.
    request.flush(created, {
      status: 201,
      statusText: 'Created',
    });

    expect(result).toEqual(created);
  });

  it('deve propagar falha da API sem retornar uma lista vazia', () => {
    let errorStatus: number | undefined;
    let receivedSuccess = false;

    service.list().subscribe({
      next: () => {
        receivedSuccess = true;
      },
      error: (error) => {
        errorStatus = error.status;
      },
    });

    const request = http.expectOne('/api/v1/categories');
    request.flush(
      { message: 'Serviço indisponível' },
      { status: 503, statusText: 'Service Unavailable' },
    );

    expect(receivedSuccess).toBe(false);
    expect(errorStatus).toBe(503);
  });
});
