import { HttpClient, HttpParams } from '@angular/common/http';
import { Injectable, inject } from '@angular/core';
import { Observable, shareReplay } from 'rxjs';
import { API_BASE_URL } from './api-config';
import { Category, EconomyRules, Offer, OfferRequest, Page, PublicProfile } from './models';

export interface OfferSearch {
  category?: string;
  neighborhood?: string;
  q?: string;
  page?: number;
  size?: number;
}

@Injectable({ providedIn: 'root' })
export class CatalogApi {
  private readonly http = inject(HttpClient);
  private readonly baseUrl = inject(API_BASE_URL);

  private readonly categories$ = this.http
    .get<Category[]>(`${this.baseUrl}/categories`)
    .pipe(shareReplay({ bufferSize: 1, refCount: false }));

  private readonly rules$ = this.http
    .get<EconomyRules>(`${this.baseUrl}/economy/rules`)
    .pipe(shareReplay({ bufferSize: 1, refCount: false }));

  categories(): Observable<Category[]> {
    return this.categories$;
  }

  rules(): Observable<EconomyRules> {
    return this.rules$;
  }

  search(search: OfferSearch): Observable<Page<Offer>> {
    const params = Object.entries(search)
      .filter(([, value]) => value !== undefined && value !== null && `${value}`.trim() !== '')
      .reduce((acc, [key, value]) => acc.set(key, `${value}`), new HttpParams());
    return this.http.get<Page<Offer>>(`${this.baseUrl}/offers`, { params });
  }

  offer(offerId: string): Observable<Offer> {
    return this.http.get<Offer>(`${this.baseUrl}/offers/${encodeURIComponent(offerId)}`);
  }

  myOffers(): Observable<Offer[]> {
    return this.http.get<Offer[]>(`${this.baseUrl}/me/offers`);
  }

  publish(request: OfferRequest): Observable<Offer> {
    return this.http.post<Offer>(`${this.baseUrl}/offers`, request);
  }

  update(offerId: string, request: OfferRequest): Observable<Offer> {
    return this.http.put<Offer>(`${this.baseUrl}/offers/${encodeURIComponent(offerId)}`, request);
  }

  member(memberId: string): Observable<PublicProfile> {
    return this.http.get<PublicProfile>(`${this.baseUrl}/members/${encodeURIComponent(memberId)}`);
  }
}
