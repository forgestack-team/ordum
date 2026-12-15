export type CategoryType = 'INCOME' | 'EXPENSE';

export interface Category {
  id: string;
  name: string;
  type: CategoryType;
}

// Dados enviados no cadastro. O identificador é gerado pelo banco.
export interface CategoryRequest {
  name: string;
  type: CategoryType;
}
