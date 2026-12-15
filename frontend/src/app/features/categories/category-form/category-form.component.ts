import { Component, DestroyRef, inject, signal } from '@angular/core';
import { takeUntilDestroyed } from '@angular/core/rxjs-interop';
import {
  AbstractControl,
  FormControl,
  FormGroup,
  ReactiveFormsModule,
  ValidationErrors,
  Validators,
} from '@angular/forms';
import { Router, RouterLink } from '@angular/router';

import { CategoryType } from '../../../core/models/category.model';
import { CategoriesService } from '../../../core/services/categories.service';

// Rejeita nomes vazios ou preenchidos somente com espaços.
function notBlank(control: AbstractControl): ValidationErrors | null {
  const value = control.value;

  return typeof value === 'string' && value.trim().length > 0
    ? null
    : { blank: true };
}

@Component({
  selector: 'app-category-form',
  imports: [ReactiveFormsModule, RouterLink],
  template: `
    <section aria-labelledby="category-form-title">
      <a class="back-link" routerLink="/categories">
        Voltar para categorias
      </a>

      <header>
        <h1 id="category-form-title">Nova categoria</h1>
        <p class="subtitle">Cadastre uma categoria de receita ou despesa.</p>
      </header>

      @if (error()) {
        <p class="feedback error-feedback" role="alert">
          {{ error() }}
        </p>
      }

      <form
        [formGroup]="form"
        (ngSubmit)="save()"
        [attr.aria-busy]="saving()"
        novalidate
      >
        <fieldset [disabled]="saving()">
          <legend>Dados da categoria</legend>

          <div class="field">
            <label for="category-name">Nome</label>
            <input
              id="category-name"
              type="text"
              formControlName="name"
              maxlength="80"
              autocomplete="off"
              placeholder="Ex.: Alimentação ou Salário"
              [attr.aria-invalid]="
                form.controls.name.touched && form.controls.name.invalid
              "
              [attr.aria-describedby]="
                form.controls.name.touched && form.controls.name.invalid
                  ? 'category-name-help category-name-error'
                  : 'category-name-help'
              "
            />

            <p id="category-name-help" class="field-help">
              Use até 80 caracteres.
            </p>

            @if (form.controls.name.touched && form.controls.name.invalid) {
              <p id="category-name-error" class="field-error">
                Informe um nome com texto e até 80 caracteres.
              </p>
            }
          </div>

          <div class="field">
            <label for="category-type">Tipo</label>
            <select
              id="category-type"
              formControlName="type"
              [attr.aria-invalid]="
                form.controls.type.touched && form.controls.type.invalid
              "
              [attr.aria-describedby]="
                form.controls.type.touched && form.controls.type.invalid
                  ? 'category-type-error'
                  : null
              "
            >
              <option value="">Selecione o tipo</option>
              <option value="INCOME">Receita</option>
              <option value="EXPENSE">Despesa</option>
            </select>

            @if (form.controls.type.touched && form.controls.type.invalid) {
              <p id="category-type-error" class="field-error">
                Selecione receita ou despesa.
              </p>
            }
          </div>

          <div class="actions">
            <button
              class="secondary-action"
              type="button"
              (click)="cancel()"
            >
              Cancelar
            </button>

            <button class="primary-action" type="submit">
              {{ saving() ? 'Salvando...' : 'Criar categoria' }}
            </button>
          </div>
        </fieldset>

        @if (saving()) {
          <p class="feedback loading-feedback" role="status">
            Salvando categoria...
          </p>
        }

        @if (saved()) {
          <p class="feedback success-feedback" role="status">
            Categoria cadastrada com sucesso.
            <a routerLink="/categories">Consultar categorias</a>
          </p>
        }
      </form>
    </section>
  `,
  styles: `
    :host {
      display: block;
      padding: clamp(1rem, 3vw, 2rem);
    }

    section {
      max-width: 44rem;
      margin: 0 auto;
    }

    .back-link {
      display: inline-block;
      margin-bottom: 1rem;
      color: var(--color-primary);
      font-weight: 500;
      text-underline-offset: 0.2em;
    }

    header {
      margin-bottom: 1.5rem;
    }

    h1 {
      font-size: clamp(1.5rem, 3vw, 2rem);
    }

    .subtitle {
      margin: 0.5rem 0 0;
      color: var(--color-text-muted);
      line-height: 1.5;
    }

    fieldset {
      min-width: 0;
      margin: 0;
      padding: 1.5rem;
      border: 1px solid var(--color-border);
      border-radius: var(--radius-card);
      background: var(--color-surface);
      box-shadow: var(--shadow-card);
    }

    legend {
      padding: 0 0.5rem;
      color: var(--color-text-strong);
      font-weight: 600;
    }

    .field {
      display: grid;
      gap: 0.5rem;
      margin-bottom: 1.25rem;
    }

    label {
      color: var(--color-text-strong);
      font-weight: 500;
    }

    input,
    select {
      box-sizing: border-box;
      width: 100%;
      min-height: 2.75rem;
      padding: 0.75rem;
      border: 1px solid var(--color-border);
      border-radius: var(--radius-button);
      background: var(--color-surface);
      color: var(--color-text-body);
      font: inherit;
    }

    input::placeholder {
      color: var(--color-text-muted);
    }

    [aria-invalid='true'] {
      border-color: var(--color-negative);
    }

    .field-help,
    .field-error {
      margin: 0;
      font-size: 0.875rem;
      line-height: 1.5;
    }

    .field-help {
      color: var(--color-text-muted);
    }

    .field-error {
      color: var(--color-negative);
    }

    .actions {
      display: flex;
      flex-wrap: wrap;
      justify-content: flex-end;
      gap: 0.75rem;
      padding-top: 1.25rem;
      border-top: 1px solid var(--color-border);
    }

    button {
      min-height: 2.75rem;
      padding: 0.75rem 1.25rem;
      border: 1px solid transparent;
      border-radius: var(--radius-button);
      font: inherit;
      font-weight: 600;
      cursor: pointer;
    }

    .primary-action {
      background: var(--color-primary);
      color: var(--color-surface);
    }

    .primary-action:hover {
      background: var(--color-primary-hover);
    }

    .secondary-action {
      background: var(--color-primary-soft);
      color: var(--color-primary-soft-text);
    }

    .secondary-action:hover {
      border-color: var(--color-primary);
    }

    a:focus-visible,
    button:focus-visible,
    input:focus-visible,
    select:focus-visible {
      outline: 3px solid var(--color-primary);
      outline-offset: 3px;
    }

    fieldset:disabled {
      opacity: 0.7;
    }

    fieldset:disabled button {
      cursor: wait;
    }

    .feedback {
      padding: 1rem;
      border: 1px solid currentColor;
      border-radius: var(--radius-button);
      line-height: 1.6;
      overflow-wrap: anywhere;
    }

    .error-feedback {
      background: var(--color-negative-pastel);
      color: var(--color-negative);
    }

    .success-feedback {
      background: var(--color-positive-pastel);
      color: var(--color-positive);
    }

    .success-feedback a {
      color: inherit;
      font-weight: 600;
      text-underline-offset: 0.2em;
    }

    .loading-feedback {
      background: var(--color-primary-soft);
      color: var(--color-primary-soft-text);
    }

    @media (max-width: 480px) {
      fieldset {
        padding: 1rem;
      }

      .actions button {
        flex: 1;
      }
    }
  `,
})
export class CategoryFormComponent {
  private readonly service = inject(CategoriesService);
  private readonly router = inject(Router);
  private readonly destroyRef = inject(DestroyRef);

  readonly saving = signal(false);
  readonly saved = signal(false);
  readonly error = signal('');

  // O formulário guarda os valores e as regras de cada campo.
  readonly form = new FormGroup({
    name: new FormControl('', {
      nonNullable: true,
      validators: [notBlank, Validators.maxLength(80)],
    }),
    type: new FormControl<CategoryType | ''>('', {
      nonNullable: true,
      validators: [
        Validators.required,
        Validators.pattern(/^(INCOME|EXPENSE)$/),
      ],
    }),
  });

  save(): void {
    // Evita enviar novamente enquanto o cadastro está em andamento.
    if (this.saving()) {
      return;
    }

    this.saved.set(false);
    this.error.set('');
    this.form.markAllAsTouched();

    const { name, type } = this.form.getRawValue();

    if (this.form.invalid || (type !== 'INCOME' && type !== 'EXPENSE')) {
      return;
    }

    this.saving.set(true);

    this.service
      .create({
        name: name.trim(),
        type,
      })
      .pipe(takeUntilDestroyed(this.destroyRef))
      .subscribe({
        next: () => {
          this.saving.set(false);
          this.saved.set(true);

          // Limpa os campos somente depois da confirmação da API.
          this.form.reset();
        },
        error: () => {
          this.saving.set(false);
          this.error.set(
            'Não foi possível cadastrar a categoria. Tente novamente.',
          );
        },
      });
  }

  cancel(): void {
    void this.router.navigate(['/categories']);
  }
}
