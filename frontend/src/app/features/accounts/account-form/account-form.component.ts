import { CommonModule } from '@angular/common';
import { Component, inject, signal } from '@angular/core';
import { FormBuilder, ReactiveFormsModule, Validators } from '@angular/forms';
import { MatIconModule } from '@angular/material/icon';
import { Router, RouterLink } from '@angular/router';
import { ACCOUNT_TYPE_LABELS, AccountType } from '../../../core/models/account.model';
import { AccountsService } from '../../../core/services/accounts.service';

@Component({
  selector: 'app-account-form',
  imports: [CommonModule, ReactiveFormsModule, MatIconModule, RouterLink],
  templateUrl: './account-form.component.html',
  styleUrl: './account-form.component.scss',
})
export class AccountFormComponent {
  private readonly fb = inject(FormBuilder);
  private readonly accountsService = inject(AccountsService);
  private readonly router = inject(Router);

  protected readonly submitting = signal(false);
  protected readonly error = signal<string | null>(null);

  protected readonly accountTypes: { value: AccountType; label: string }[] = [
    { value: 'CHECKING', label: ACCOUNT_TYPE_LABELS.CHECKING },
    { value: 'SAVINGS', label: ACCOUNT_TYPE_LABELS.SAVINGS },
    { value: 'INVESTMENT', label: ACCOUNT_TYPE_LABELS.INVESTMENT },
    { value: 'CASH', label: ACCOUNT_TYPE_LABELS.CASH },
  ];

  protected readonly form = this.fb.nonNullable.group({
    name: ['', [Validators.required, Validators.maxLength(100)]],
    institution: ['', [Validators.required, Validators.maxLength(100)]],
    type: ['CHECKING' as AccountType, [Validators.required]],
    initialBalance: [0, [Validators.required]],
    includeInTotalBalance: [true],
  });

  onSubmit(): void {
    if (this.form.invalid || this.submitting()) {
      this.form.markAllAsTouched();
      return;
    }

    this.submitting.set(true);
    this.error.set(null);

    this.accountsService.create(this.form.getRawValue()).subscribe({
      next: () => {
        this.router.navigate(['/accounts']);
      },
      error: () => {
        this.error.set('Não foi possível criar a conta. Verifique os dados e tente novamente.');
        this.submitting.set(false);
      },
    });
  }
}
