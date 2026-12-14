export type AccountType = 'CHECKING' | 'SAVINGS' | 'CASH';

export interface Account {
  id: string;
  name: string;
  type: AccountType;
  balance: number;
  institution: string;
  referenceDate?: string;
  visibleInDashboard: boolean;
  color?: string;
}

export interface CreateAccountRequest {
  name: string;
  institution: string;
  type: AccountType;
  initialBalance: number;
  referenceDate: string;
  visibleInDashboard: boolean;
}

export const ACCOUNT_TYPE_LABELS: Record<AccountType, string> = {
  CHECKING: 'Conta Corrente',
  SAVINGS: 'Poupança',
  CASH: 'Dinheiro',
};
