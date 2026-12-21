import { HttpClient } from '@angular/common/http';
import { inject, Injectable } from '@angular/core';
import { Observable } from 'rxjs';
import { Account, CreateAccountRequest } from '../models/account.model';

@Injectable({ providedIn: 'root' })
export class AccountsService {
  private readonly http = inject(HttpClient);
  private readonly baseUrl = '/api/v1/accounts';

  list(): Observable<Account[]> {
    return this.http.get<Account[]>(this.baseUrl);
  }

  create(payload: CreateAccountRequest): Observable<Account> {
    return this.http.post<Account>(this.baseUrl, payload);
  }

  update(payload: CreateAccountRequest, id: string): Observable<Account> {
    return this.http.put<Account>(`${this.baseUrl}/${id}`, payload);
  }
}
