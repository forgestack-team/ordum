import { Routes } from '@angular/router';

export const routes: Routes = [
  {
    path: '',
    loadComponent: () => import('./core/layout/shell.component').then((m) => m.ShellComponent),
    children: [
      {
        path: '',
        loadComponent: () => import('./features/dashboard/dashboard').then((m) => m.Dashboard),
      },
      {
        path: 'accounts',
        loadComponent: () =>
          import('./features/accounts/accounts-list/accounts-list.component').then(
            (m) => m.AccountsListComponent,
          ),
      },
      {
        path: 'accounts/new',
        loadComponent: () =>
          import('./features/accounts/account-form/account-form.component').then(
            (m) => m.AccountFormComponent,
          ),
      },
      {
        path: 'transactions',
        loadComponent: () =>
          import('./features/transactions/transactions-list/transactions-list.component').then(
            (m) => m.TransactionsListComponent,
          ),
      },
      {
        path: 'transactions/new',
        loadComponent: () =>
          import('./features/transactions/transaction-form/transaction-form.component').then(
            (m) => m.TransactionFormComponent,
          ),
      },
    ],
  },
];
