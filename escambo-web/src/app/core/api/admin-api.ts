import { HttpClient } from '@angular/common/http';
import { Injectable, inject } from '@angular/core';
import { Observable } from 'rxjs';
import { API_BASE_URL } from './api-config';
import { Dispute, DisputeDecision, LedgerHealth, Page } from './models';

@Injectable({ providedIn: 'root' })
export class AdminApi {
  private readonly http = inject(HttpClient);
  private readonly baseUrl = `${inject(API_BASE_URL)}/admin`;

  health(): Observable<LedgerHealth> {
    return this.http.get<LedgerHealth>(`${this.baseUrl}/ledger/health`);
  }

  disputes(): Observable<Page<Dispute>> {
    return this.http.get<Page<Dispute>>(`${this.baseUrl}/disputes`);
  }

  resolve(tradeId: string, decision: DisputeDecision): Observable<Dispute> {
    return this.http.post<Dispute>(`${this.baseUrl}/trades/${encodeURIComponent(tradeId)}/resolution`, { decision });
  }

  setMemberStatus(memberId: string, status: 'ACTIVE' | 'SUSPENDED'): Observable<void> {
    return this.http.patch<void>(`${this.baseUrl}/members/${encodeURIComponent(memberId)}/status`, { status });
  }

  setOfferActive(offerId: string, active: boolean): Observable<void> {
    return this.http.patch<void>(`${this.baseUrl}/offers/${encodeURIComponent(offerId)}/active`, { active });
  }
}
