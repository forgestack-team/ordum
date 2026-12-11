import { Component, DestroyRef, inject, OnInit, signal } from '@angular/core';
import { takeUntilDestroyed } from '@angular/core/rxjs-interop';
import { RouterLink } from '@angular/router';

import { Category } from '../../../core/models/category.model';
import { CategoriesService } from '../../../core/services/categories.service';

@Component({
  selector: 'app-categories-list',
  imports: [RouterLink],
  template: `
    <section aria-labelledby="categories-title" [attr.aria-busy]="loading()">
      <header>
        <div>
          <h1 id="categories-title">Categorias</h1>
          <p class="subtitle">Organize suas receitas e despesas.</p>
        </div>

        <a class="primary-action" routerLink="/categories/new">
          Nova categoria
        </a>
      </header>

      @if (loading()) {
        <div class="state-card" role="status">
          <p>Carregando categorias...</p>
        </div>
      } @else if (error()) {
        <div class="state-card error-card" role="alert">
          <p>{{ error() }}</p>
          <button type="button" (click)="loadCategories()">
            Tentar novamente
          </button>
        </div>
      } @else if (categories().length === 0) {
        <div class="state-card" role="status">
          <p>
            Nenhuma categoria cadastrada. Clique em Nova categoria para começar.
          </p>
        </div>
      } @else {
        <div class="table-card">
          <table>
            <caption>Categorias cadastradas</caption>
            <thead>
              <tr>
                <th scope="col">Nome</th>
                <th scope="col">Tipo</th>
              </tr>
            </thead>
            <tbody>
              @for (category of categories(); track category.id) {
                <tr>
                  <td class="category-name">{{ category.name }}</td>
                  <td>
                    <span
                      class="type-badge"
                      [class.income]="category.type === 'INCOME'"
                      [class.expense]="category.type === 'EXPENSE'"
                    >
                      {{ category.type === 'INCOME' ? 'Receita' : 'Despesa' }}
                    </span>
                  </td>
                </tr>
              }
            </tbody>
          </table>
        </div>
      }
    </section>
  `,
  styles: `
    :host {
      display: block;
      padding: clamp(1rem, 3vw, 2rem);
    }

    section {
      max-width: 70rem;
      margin: 0 auto;
    }

    header {
      display: flex;
      align-items: center;
      justify-content: space-between;
      flex-wrap: wrap;
      gap: 1rem;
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

    .primary-action,
    button {
      display: inline-flex;
      align-items: center;
      justify-content: center;
      box-sizing: border-box;
      min-height: 2.75rem;
      padding: 0.75rem 1.25rem;
      border: 1px solid transparent;
      border-radius: var(--radius-button);
      background: var(--color-primary);
      color: var(--color-surface);
      font: inherit;
      font-weight: 600;
      text-decoration: none;
      cursor: pointer;
    }

    .primary-action:hover,
    button:hover {
      background: var(--color-primary-hover);
    }

    a:focus-visible,
    button:focus-visible {
      outline: 3px solid var(--color-primary);
      outline-offset: 3px;
    }

    .state-card,
    .table-card {
      border: 1px solid var(--color-border);
      border-radius: var(--radius-card);
      background: var(--color-surface);
      box-shadow: var(--shadow-card);
    }

    .state-card {
      padding: 1.5rem;
      line-height: 1.6;
    }

    .state-card p {
      margin: 0;
    }

    .state-card button {
      margin-top: 1rem;
    }

    .error-card {
      background: var(--color-negative-pastel);
      color: var(--color-negative);
      border-color: var(--color-negative);
    }

    .table-card {
      overflow: hidden;
    }

    table {
      width: 100%;
      border-collapse: collapse;
      table-layout: fixed;
    }

    caption,
    th,
    td {
      padding: 1rem 1.5rem;
      text-align: left;
      overflow-wrap: anywhere;
    }

    caption {
      font-weight: 600;
      color: var(--color-text-strong);
    }

    th {
      background: var(--color-bg);
      color: var(--color-text-muted);
      font-size: 0.875rem;
    }

    th,
    td {
      border-bottom: 1px solid var(--color-border);
    }

    tbody tr:last-child td {
      border-bottom: 0;
    }

    .category-name {
      font-weight: 500;
    }

    .type-badge {
      display: inline-block;
      padding: 0.35rem 0.75rem;
      border-radius: var(--radius-pill);
      font-size: 0.875rem;
      font-weight: 600;
    }

    .income {
      background: var(--color-positive-pastel);
      color: var(--color-positive);
    }

    .expense {
      background: var(--color-negative-pastel);
      color: var(--color-negative);
    }

    @media (max-width: 480px) {
      caption,
      th,
      td {
        padding: 1rem 0.75rem;
      }
    }
  `,
})
export class CategoriesListComponent implements OnInit {
  private readonly service = inject(CategoriesService);
  private readonly destroyRef = inject(DestroyRef);

  // Os signals atualizam a tela quando os valores mudam.
  readonly categories = signal<Category[]>([]);
  readonly loading = signal(false);
  readonly error = signal('');

  ngOnInit(): void {
    this.loadCategories();
  }

  loadCategories(): void {
    // Evita consultas duplicadas enquanto uma chamada está em andamento.
    if (this.loading()) {
      return;
    }

    this.loading.set(true);
    this.error.set('');

    this.service
      .list()
      // Encerra a assinatura se o usuário sair desta tela.
      .pipe(takeUntilDestroyed(this.destroyRef))
      .subscribe({
        next: (categories) => {
          this.categories.set(categories);
          this.loading.set(false);
        },
        error: () => {
          this.error.set('Não foi possível carregar as categorias.');
          this.loading.set(false);
        },
      });
  }
}
