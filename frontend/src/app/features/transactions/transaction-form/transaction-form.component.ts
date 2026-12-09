import { CommonModule } from '@angular/common';
import { Component, inject, OnInit, signal } from '@angular/core';
import { FormBuilder, ReactiveFormsModule, Validators } from '@angular/forms';
import { MatIconModule } from '@angular/material/icon';
import { Router, RouterLink } from '@angular/router';
import { Account } from '../../../core/models/account.model';
import { Category } from '../../../core/models/category.model';
import {
  PAYMENT_METHOD_LABELS,
  PaymentMethod,
  TRANSACTION_STATUS_LABELS,
  TRANSACTION_TYPE_LABELS,
  TransactionStatus,
  TransactionType,
} from '../../../core/models/transaction.model';
import { AccountsService } from '../../../core/services/accounts.service';
import { CategoriesService } from '../../../core/services/categories.service';
import { TransactionsService } from '../../../core/services/transactions.service';
import { generateUuidV7 } from '../../../core/utils/uuid';

@Component({
  selector: 'app-transaction-form',
  imports: [CommonModule, ReactiveFormsModule, MatIconModule, RouterLink],
  templateUrl: './transaction-form.component.html',
  styleUrl: './transaction-form.component.scss',
})
export class TransactionFormComponent implements OnInit {
  private readonly fb = inject(FormBuilder);
  private readonly transactionsService = inject(TransactionsService);
  private readonly accountsService = inject(AccountsService);
  private readonly categoriesService = inject(CategoriesService);
  private readonly router = inject(Router);

  protected readonly accounts = signal<Account[]>([]);
  protected readonly categories = signal<Category[]>([]);
  protected readonly accountsError = signal<string | null>(null);
  protected readonly categoriesError = signal<string | null>(null);
  protected readonly submitting = signal(false);
  protected readonly error = signal<string | null>(null);

  protected readonly transactionTypes: { value: TransactionType; label: string }[] = [
    { value: 'EXPENSE', label: TRANSACTION_TYPE_LABELS.EXPENSE },
    { value: 'INCOME', label: TRANSACTION_TYPE_LABELS.INCOME },
    { value: 'TRANSFER', label: TRANSACTION_TYPE_LABELS.TRANSFER },
  ];

  protected readonly transactionStatuses: { value: TransactionStatus; label: string }[] = [
    { value: 'CONFIRMED', label: TRANSACTION_STATUS_LABELS.CONFIRMED },
    { value: 'PENDING', label: TRANSACTION_STATUS_LABELS.PENDING },
    { value: 'OVERDUE', label: TRANSACTION_STATUS_LABELS.OVERDUE },
  ];

  protected readonly paymentMethods: { value: PaymentMethod; label: string }[] = [
    { value: 'PIX', label: PAYMENT_METHOD_LABELS.PIX },
    { value: 'CREDIT_CARD', label: PAYMENT_METHOD_LABELS.CREDIT_CARD },
    { value: 'DEBIT_CARD', label: PAYMENT_METHOD_LABELS.DEBIT_CARD },
    { value: 'BANK_TRANSFER', label: PAYMENT_METHOD_LABELS.BANK_TRANSFER },
    { value: 'CASH', label: PAYMENT_METHOD_LABELS.CASH },
    { value: 'BOLETO', label: PAYMENT_METHOD_LABELS.BOLETO },
    { value: 'OTHER', label: PAYMENT_METHOD_LABELS.OTHER },
  ];

  protected readonly form = this.fb.nonNullable.group({
    description: ['', [Validators.required, Validators.maxLength(150)]],
    amount: [0, [Validators.required, Validators.min(0.01)]],
    date: [new Date().toISOString().slice(0, 10), [Validators.required]],
    accountId: ['', [Validators.required]],
    categoryId: ['', [Validators.required]],
    type: ['EXPENSE' as TransactionType, [Validators.required]],
    status: ['CONFIRMED' as TransactionStatus, [Validators.required]],
    paymentMethod: ['PIX' as PaymentMethod, [Validators.required]],
    counterparty: ['', [Validators.required, Validators.maxLength(120)]],
  });

  ngOnInit(): void {
    this.loadAccounts();
    this.loadCategories();
  }

  protected loadAccounts(): void {
    this.accountsError.set(null);
    this.accountsService.list().subscribe({
      next: (data) => this.accounts.set(data),
      error: () => this.accountsError.set('Não foi possível carregar as contas.'),
    });
  }

  protected loadCategories(): void {
    this.categoriesError.set(null);
    this.categoriesService.list().subscribe({
      next: (data) => this.categories.set(data),
      error: () => this.categoriesError.set('Não foi possível carregar as categorias.'),
    });
  }

  onSubmit(): void {
    if (this.form.invalid || this.submitting()) {
      this.form.markAllAsTouched();
      return;
    }

    this.submitting.set(true);
    this.error.set(null);

    const payload = {
      id: generateUuidV7(),
      ...this.form.getRawValue(),
    };

    this.transactionsService.create(payload).subscribe({
      next: () => {
        this.router.navigate(['/transactions']);
      },
      error: () => {
        this.error.set('Não foi possível criar o lançamento. Verifique os dados e tente novamente.');
        this.submitting.set(false);
      },
    });
  }
}
