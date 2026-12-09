export type TransactionType = 'INCOME' | 'EXPENSE' | 'TRANSFER';
export type TransactionStatus = 'CONFIRMED' | 'PENDING' | 'OVERDUE';
export type PaymentMethod =
  | 'PIX'
  | 'CREDIT_CARD'
  | 'DEBIT_CARD'
  | 'BANK_TRANSFER'
  | 'CASH'
  | 'BOLETO'
  | 'OTHER';

export interface Transaction {
  id: string; // UUIDv7
  description: string;
  amount: number;
  date: string; // YYYY-MM-DD
  accountId: string;
  accountName: string;
  categoryId: string;
  categoryName: string;
  type: TransactionType;
  status: TransactionStatus;
  paymentMethod: PaymentMethod;
  counterparty: string; // Remetente / Destinatário
  isRecurring?: boolean;
}

export interface CreateTransactionRequest {
  id: string; // UUIDv7
  description: string;
  amount: number;
  date: string;
  accountId: string;
  categoryId: string;
  type: TransactionType;
  status: TransactionStatus;
  paymentMethod: PaymentMethod;
  counterparty: string;
}

export interface TransactionFilters {
  accountId?: string;
  startDate?: string;
  endDate?: string;
  type?: TransactionType | '';
  status?: TransactionStatus | '';
}

export const TRANSACTION_TYPE_LABELS: Record<TransactionType, string> = {
  INCOME: 'Receita',
  EXPENSE: 'Despesa',
  TRANSFER: 'Transferência',
};

export const TRANSACTION_STATUS_LABELS: Record<TransactionStatus, string> = {
  CONFIRMED: 'Confirmado',
  PENDING: 'Pendente',
  OVERDUE: 'Atrasado',
};

export const PAYMENT_METHOD_LABELS: Record<PaymentMethod, string> = {
  PIX: 'Pix',
  CREDIT_CARD: 'Cartão de Crédito',
  DEBIT_CARD: 'Cartão de Débito',
  BANK_TRANSFER: 'Transferência Bancária',
  CASH: 'Dinheiro',
  BOLETO: 'Boleto',
  OTHER: 'Outro',
};
