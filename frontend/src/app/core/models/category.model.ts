// Valores aceitos pela API para classificar uma categoria.
export type CategoryType = 'INCOME' | 'EXPENSE';

// Dados recebidos da API ao consultar ou cadastrar uma categoria.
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
