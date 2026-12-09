export type AccountType = 'CHECKING' | 'SAVINGS' | 'INVESTMENT' | 'CASH';

export interface Account {
  id: string;
  name: string;
  type: AccountType;
  balance: number;
  institution: string;
  includeInTotalBalance: boolean;
  color?: string;
}

export interface CreateAccountRequest {
  name: string;
  institution: string;
  type: AccountType;
  initialBalance: number;
  includeInTotalBalance: boolean;
}

export const ACCOUNT_TYPE_LABELS: Record<AccountType, string> = {
  CHECKING: 'Conta Corrente',
  SAVINGS: 'Poupança',
  INVESTMENT: 'Investimento',
  CASH: 'Dinheiro',
};
