import { HttpClient, HttpParams } from '@angular/common/http';
import { Injectable, inject } from '@angular/core';
import { Observable } from 'rxjs';
import { API_BASE_URL } from './api-config';
import { Page, StatementEntry, Wallet } from './models';

@Injectable({ providedIn: 'root' })
export class WalletApi {
  private readonly http = inject(HttpClient);
  private readonly baseUrl = `${inject(API_BASE_URL)}/wallet`;

  wallet(): Observable<Wallet> {
    return this.http.get<Wallet>(this.baseUrl);
  }

  statement(page = 0, size = 20): Observable<Page<StatementEntry>> {
    const params = new HttpParams().set('page', page).set('size', size);
    return this.http.get<Page<StatementEntry>>(`${this.baseUrl}/statement`, { params });
  }
}
