import { CommonModule, CurrencyPipe } from '@angular/common';
import { Component, inject, OnInit, signal } from '@angular/core';
import { MatIconModule } from '@angular/material/icon';
import { RouterLink } from '@angular/router';
import { ACCOUNT_TYPE_LABELS, Account } from '../../../core/models/account.model';
import { AccountsService } from '../../../core/services/accounts.service';

@Component({
  selector: 'app-accounts-list',
  imports: [CommonModule, CurrencyPipe, MatIconModule, RouterLink],
  templateUrl: './accounts-list.component.html',
  styleUrl: './accounts-list.component.scss',
})
export class AccountsListComponent implements OnInit {
  private readonly accountsService = inject(AccountsService);

  protected readonly accounts = signal<Account[]>([]);
  protected readonly loading = signal(true);
  protected readonly error = signal<string | null>(null);
  protected readonly typeLabels = ACCOUNT_TYPE_LABELS;

  ngOnInit(): void {
    this.accountsService.list().subscribe({
      next: (data) => {
        this.accounts.set(data);
        this.loading.set(false);
      },
      error: () => {
        this.error.set('Não foi possível carregar as contas disponíveis.');
        this.loading.set(false);
      },
    });
  }
}
