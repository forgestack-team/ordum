import { CommonModule, CurrencyPipe, DatePipe } from '@angular/common';
import { Component, inject, OnInit, signal } from '@angular/core';
import { FormBuilder, ReactiveFormsModule } from '@angular/forms';
import { MatIconModule } from '@angular/material/icon';
import { RouterLink } from '@angular/router';
import { Account } from '../../../core/models/account.model';
import {
  PAYMENT_METHOD_LABELS,
  TRANSACTION_STATUS_LABELS,
  TRANSACTION_TYPE_LABELS,
  Transaction,
  TransactionStatus,
  TransactionType,
} from '../../../core/models/transaction.model';
import { AccountsService } from '../../../core/services/accounts.service';
import { TransactionsService } from '../../../core/services/transactions.service';

@Component({
  selector: 'app-transactions-list',
  imports: [CommonModule, CurrencyPipe, DatePipe, ReactiveFormsModule, MatIconModule, RouterLink],
  templateUrl: './transactions-list.component.html',
  styleUrl: './transactions-list.component.scss',
})
export class TransactionsListComponent implements OnInit {
  private readonly fb = inject(FormBuilder);
  private readonly transactionsService = inject(TransactionsService);
  private readonly accountsService = inject(AccountsService);

  protected readonly transactions = signal<Transaction[]>([]);
  protected readonly accounts = signal<Account[]>([]);
  protected readonly loading = signal(true);
  protected readonly error = signal<string | null>(null);

  protected readonly typeLabels = TRANSACTION_TYPE_LABELS;
  protected readonly statusLabels = TRANSACTION_STATUS_LABELS;
  protected readonly paymentLabels = PAYMENT_METHOD_LABELS;

  protected readonly filtersForm = this.fb.nonNullable.group({
    accountId: [''],
    startDate: [''],
    endDate: [''],
    type: ['' as TransactionType | ''],
    status: ['' as TransactionStatus | ''],
  });

  ngOnInit(): void {
    this.accountsService.list().subscribe({
      next: (data) => this.accounts.set(data),
      error: () => this.accounts.set([]),
    });

    this.loadTransactions();
  }

  loadTransactions(): void {
    this.loading.set(true);
    this.error.set(null);

    this.transactionsService.list(this.filtersForm.getRawValue()).subscribe({
      next: (data) => {
        this.transactions.set(data);
        this.loading.set(false);
      },
      error: () => {
        this.error.set('Não foi possível carregar os lançamentos.');
        this.loading.set(false);
      },
    });
  }

  clearFilters(): void {
    this.filtersForm.reset({
      accountId: '',
      startDate: '',
      endDate: '',
      type: '',
      status: '',
    });
    this.loadTransactions();
  }
}
