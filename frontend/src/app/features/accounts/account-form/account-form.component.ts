import { CommonModule } from '@angular/common';
import { Component, inject, OnInit, signal } from '@angular/core';
import { FormBuilder, ReactiveFormsModule, Validators } from '@angular/forms';
import { MatIconModule } from '@angular/material/icon';
import { ActivatedRoute, Router, RouterLink } from '@angular/router';
import { ACCOUNT_TYPE_LABELS, AccountType } from '../../../core/models/account.model';
import { AccountsService } from '../../../core/services/accounts.service';

@Component({
  selector: 'app-account-form',
  imports: [CommonModule, ReactiveFormsModule, MatIconModule, RouterLink],
  templateUrl: './account-form.component.html',
  styleUrl: './account-form.component.scss',
})
export class AccountFormComponent implements OnInit {
  private readonly fb = inject(FormBuilder);
  private readonly accountsService = inject(AccountsService);
  private readonly router = inject(Router);
  private readonly route = inject(ActivatedRoute);

  protected readonly accountId = this.route.snapshot.paramMap.get('id');
  protected readonly isEdit = this.accountId !== null;

  protected readonly submitting = signal(false);
  protected readonly error = signal<string | null>(null);

  protected readonly accountTypes: { value: AccountType; label: string }[] = [
    { value: 'CHECKING', label: ACCOUNT_TYPE_LABELS.CHECKING },
    { value: 'SAVINGS', label: ACCOUNT_TYPE_LABELS.SAVINGS },
    { value: 'CASH', label: ACCOUNT_TYPE_LABELS.CASH },
  ];

  protected readonly form = this.fb.nonNullable.group({
    name: ['', [Validators.required, Validators.pattern(/\S/), Validators.maxLength(100)]],
    institution: ['', [Validators.required, Validators.pattern(/\S/), Validators.maxLength(100)]],
    type: ['CHECKING' as AccountType, [Validators.required]],
    initialBalance: [0, [Validators.required]],
    referenceDate: [new Date().toISOString().slice(0, 10), [Validators.required]],
    visibleInDashboard: [true],
  });

  ngOnInit(): void {
    if (!this.isEdit) {
      return;
    }

    this.form.controls.initialBalance.disable();
    this.form.controls.referenceDate.disable();

    this.accountsService.list().subscribe({
      next: (accounts) => {
        const account = accounts.find((a) => a.id === this.accountId);

        if (!account) {
          this.error.set('Conta não encontrada.');
          return;
        }

        this.form.patchValue(account);
      },

      error: () => {
        this.error.set('Não foi possível carregar a conta.');
      },
    });
  }

  onSubmit(): void {
    if (this.form.invalid || this.submitting()) {
      this.form.markAllAsTouched();
      return;
    }

    this.submitting.set(true);
    this.error.set(null);

    const raw = this.form.getRawValue();
    const payload = {
      ...raw,
      name: raw.name.trim(),
      institution: raw.institution.trim(),
    };

    const request$ = this.isEdit
      ? this.accountsService.update(payload, this.accountId!)
      : this.accountsService.create(payload);
    request$.subscribe({
      next: () => {
        this.router.navigate(['/accounts']);
      },
      error: () => {
        this.error.set(
          this.isEdit
            ? 'Não é possível salvar a edição dos dados da conta. Verifique os dados e tente novamente.'
            : 'Não foi possível criar a conta. Verifique os dados e tente novamente.',
        );
        this.submitting.set(false);
      },
    });
  }
}
