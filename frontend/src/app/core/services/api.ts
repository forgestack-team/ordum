import { HttpClient } from '@angular/common/http';
import { inject, Injectable } from '@angular/core';
import { API_BASE_URL } from '../config/api.config';

@Injectable({
  providedIn: 'root',
})
export class Api {
  private readonly http = inject(HttpClient);
  private readonly baseUrl = API_BASE_URL;

  // Consulta dados da API e recebe uma resposta JSON.
  get<T>(endpoint: string) {
    return this.http.get<T>(`${this.baseUrl}${endpoint}`);
  }

  // Envia dados para a API e recebe uma resposta JSON.
  post<T>(endpoint: string, body: unknown) {
    return this.http.post<T>(`${this.baseUrl}${endpoint}`, body);
  }

  // Consulta endpoints que retornam texto, como o ping.
  getText(endpoint: string) {
    return this.http.get(`${this.baseUrl}${endpoint}`, {
      responseType: 'text',
    });
  }
}
