import { HttpClient, HttpParams } from '@angular/common/http';
import { Injectable, inject } from '@angular/core';
import { Observable } from 'rxjs';
import { API_BASE_URL } from './api-config';
import { ChatMessage, Page, Review, Trade } from './models';

@Injectable({ providedIn: 'root' })
export class TradeApi {
  private readonly http = inject(HttpClient);
  private readonly baseUrl = `${inject(API_BASE_URL)}/trades`;

  contract(offerId: string): Observable<Trade> {
    return this.http.post<Trade>(this.baseUrl, { offerId });
  }

  mine(page = 0, size = 30): Observable<Page<Trade>> {
    const params = new HttpParams().set('page', page).set('size', size);
    return this.http.get<Page<Trade>>(this.baseUrl, { params });
  }

  get(tradeId: string): Observable<Trade> {
    return this.http.get<Trade>(this.url(tradeId));
  }

  deliver(tradeId: string): Observable<Trade> {
    return this.http.post<Trade>(`${this.url(tradeId)}/delivery`, {});
  }

  confirm(tradeId: string): Observable<Trade> {
    return this.http.post<Trade>(`${this.url(tradeId)}/confirmation`, {});
  }

  requestCancel(tradeId: string): Observable<Trade> {
    return this.http.post<Trade>(`${this.url(tradeId)}/cancellation`, {});
  }

  dispute(tradeId: string, reason: string): Observable<Trade> {
    return this.http.post<Trade>(`${this.url(tradeId)}/dispute`, { reason });
  }

  review(tradeId: string, rating: number, comment: string): Observable<Review> {
    return this.http.post<Review>(`${this.url(tradeId)}/reviews`, { rating, comment });
  }

  messages(tradeId: string): Observable<ChatMessage[]> {
    return this.http.get<ChatMessage[]>(`${this.url(tradeId)}/messages`);
  }

  send(tradeId: string, text: string): Observable<ChatMessage> {
    return this.http.post<ChatMessage>(`${this.url(tradeId)}/messages`, { text });
  }

  private url(tradeId: string): string {
    return `${this.baseUrl}/${encodeURIComponent(tradeId)}`;
  }
}
