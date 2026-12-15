import { inject, Injectable } from '@angular/core';
import { Observable } from 'rxjs';

import { Category, CategoryRequest } from '../models/category.model';
import { Api } from './api';

@Injectable({
  providedIn: 'root',
})
export class CategoriesService {
  private readonly api = inject(Api);

  // O serviço Api acrescenta /api antes deste caminho.
  private readonly endpoint = '/v1/categories';

  // Consulta as categorias persistidas no banco.
  list(): Observable<Category[]> {
    return this.api.get<Category[]>(this.endpoint);
  }

  // Envia nome e tipo; o banco gera o identificador.
  create(request: CategoryRequest): Observable<Category> {
    return this.api.post<Category>(this.endpoint, request);
  }
}
