import { provideHttpClient } from '@angular/common/http';
import {
  HttpTestingController,
  provideHttpClientTesting,
} from '@angular/common/http/testing';
import { ComponentFixture, TestBed } from '@angular/core/testing';
import { provideRouter } from '@angular/router';

import { CategoryFormComponent } from './category-form.component';

describe('CategoryFormComponent', () => {
  let fixture: ComponentFixture<CategoryFormComponent>;
  let component: CategoryFormComponent;
  let http: HttpTestingController;

  beforeEach(async () => {
    await TestBed.configureTestingModule({
      imports: [CategoryFormComponent],
      providers: [
        provideRouter([]),
        provideHttpClient(),
        provideHttpClientTesting(),
      ],
    }).compileComponents();

    fixture = TestBed.createComponent(CategoryFormComponent);
    component = fixture.componentInstance;
    http = TestBed.inject(HttpTestingController);

    fixture.detectChanges();
  });

  afterEach(() => {
    // Confere se nenhuma chamada HTTP ficou sem tratamento.
    http.verify();
  });

  function submitForm(): void {
    // Dispara o envio pelo formulário, como ao clicar em Criar categoria.
    const form: HTMLFormElement =
      fixture.nativeElement.querySelector('form');

    form.dispatchEvent(
      new Event('submit', { bubbles: true, cancelable: true }),
    );

    fixture.detectChanges();
  }

  it('deve mostrar os campos obrigatórios sem enviar dados', () => {
    submitForm();

    expect(
      fixture.nativeElement.querySelector('#category-name-error'),
    ).not.toBeNull();

    expect(
      fixture.nativeElement.querySelector('#category-type-error'),
    ).not.toBeNull();

    http.expectNone('/api/v1/categories');
  });

  it('deve rejeitar nome preenchido somente com espaços', () => {
    component.form.setValue({
      name: '   ',
      type: 'EXPENSE',
    });

    submitForm();

    expect(
      fixture.nativeElement.querySelector('#category-name-error'),
    ).not.toBeNull();

    // O nome inválido deve ser bloqueado antes de chegar à API.
    http.expectNone('/api/v1/categories');
  });

  it('deve rejeitar nome com mais de 80 caracteres', () => {
    component.form.setValue({
      name: 'a'.repeat(81),
      type: 'INCOME',
    });

    submitForm();

    expect(
      fixture.nativeElement.querySelector('#category-name-error'),
    ).not.toBeNull();

    http.expectNone('/api/v1/categories');
  });

  it('deve aceitar nome com exatamente 80 caracteres', () => {
    const name = 'a'.repeat(80);

    component.form.setValue({
      name,
      type: 'INCOME',
    });

    submitForm();

    const request = http.expectOne('/api/v1/categories');

    expect(request.request.body).toEqual({
      name,
      type: 'INCOME',
    });

    request.flush(
      {
        id: '01900000-0000-7000-8000-000000000001',
        name,
        type: 'INCOME',
      },
      { status: 201, statusText: 'Created' },
    );
  });

  it('deve remover espaços das extremidades e mostrar sucesso após salvar', () => {
    component.form.setValue({
      name: '  Alimentação  ',
      type: 'EXPENSE',
    });

    submitForm();

    const request = http.expectOne('/api/v1/categories');

    expect(request.request.method).toBe('POST');
    expect(request.request.body).toEqual({
      name: 'Alimentação',
      type: 'EXPENSE',
    });

    // Enquanto aguarda a API, bloqueia os campos e não anuncia sucesso.
    const fieldset: HTMLFieldSetElement =
      fixture.nativeElement.querySelector('fieldset');

    expect(fieldset.disabled).toBe(true);
    expect(fixture.nativeElement.textContent).toContain(
      'Salvando categoria...',
    );
    expect(fixture.nativeElement.textContent).not.toContain(
      'Categoria cadastrada com sucesso.',
    );

    // Uma segunda tentativa não pode gerar outro cadastro simultâneo.
    submitForm();
    http.expectNone('/api/v1/categories');

    request.flush(
      {
        id: '01900000-0000-7000-8000-000000000002',
        name: 'Alimentação',
        type: 'EXPENSE',
      },
      { status: 201, statusText: 'Created' },
    );

    fixture.detectChanges();

    expect(fixture.nativeElement.textContent).toContain(
      'Categoria cadastrada com sucesso.',
    );
    expect(fieldset.disabled).toBe(false);
    expect(component.form.getRawValue()).toEqual({
      name: '',
      type: '',
    });
  });

  it('deve preservar os dados e permitir nova tentativa quando a API falhar', () => {
    component.form.setValue({
      name: 'Salário',
      type: 'INCOME',
    });

    submitForm();

    const request = http.expectOne('/api/v1/categories');

    // Simula falha do servidor durante o cadastro.
    request.flush(
      { message: 'Serviço indisponível' },
      { status: 503, statusText: 'Service Unavailable' },
    );

    fixture.detectChanges();

    expect(
      fixture.nativeElement.querySelector('[role="alert"]').textContent,
    ).toContain('Não foi possível cadastrar a categoria.');

    expect(component.form.getRawValue()).toEqual({
      name: 'Salário',
      type: 'INCOME',
    });

    expect(
      fixture.nativeElement.querySelector('fieldset').disabled,
    ).toBe(false);

    expect(fixture.nativeElement.textContent).not.toContain(
      'Categoria cadastrada com sucesso.',
    );

    // Confirma que o usuário consegue tentar novamente sem redigitar.
    submitForm();

    const retry = http.expectOne('/api/v1/categories');

    expect(retry.request.body).toEqual({
      name: 'Salário',
      type: 'INCOME',
    });

    retry.flush(
      {
        id: '01900000-0000-7000-8000-000000000003',
        name: 'Salário',
        type: 'INCOME',
      },
      { status: 201, statusText: 'Created' },
    );

    fixture.detectChanges();

    expect(
      fixture.nativeElement.querySelector('[role="alert"]'),
    ).toBeNull();

    expect(fixture.nativeElement.textContent).toContain(
      'Categoria cadastrada com sucesso.',
    );
  });
});
