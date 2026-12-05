import { DatePipe } from '@angular/common';
import { ChangeDetectionStrategy, Component, inject, signal } from '@angular/core';
import { RouterLink } from '@angular/router';
import { toErrorMessage } from '../../core/api/error-message';
import { Trade } from '../../core/api/models';
import { TradeApi } from '../../core/api/trade-api';
import { Alert } from '../../shared/alert';
import { CuPipe } from '../../shared/cu.pipe';
import { EmptyState } from '../../shared/empty-state';
import { TradeStatusBadge } from '../../shared/trade-status';

@Component({
  selector: 'app-trades-page',
  imports: [RouterLink, DatePipe, CuPipe, Alert, EmptyState, TradeStatusBadge],
  changeDetection: ChangeDetectionStrategy.OnPush,
  template: `
    <h1>Trocas</h1>
    <app-alert [message]="error()" />
    @if (trades(); as list) {
      <ul class="stack">
        @for (trade of list; track trade.id) {
          <li>
            <a class="card card--interactive trade-row" [routerLink]="['/trocas', trade.id]">
              <div>
                <p class="small muted">{{ trade.myRole === 'COMPRADOR' ? 'Você contratou' : 'Você vendeu para' }} · {{ trade.counterpartName }}</p>
                <h3 class="card__title">{{ trade.offerTitle }}</h3>
                <p class="small muted">{{ trade.createdAt | date: 'd MMM y' }}</p>
              </div>
              <div class="trade-row__side">
                <strong class="coin" [class.negative]="trade.myRole === 'COMPRADOR'">
                  {{ (trade.myRole === 'COMPRADOR' ? -trade.price : trade.price) | cu: true }}
                </strong>
                <app-trade-status [status]="trade.status" />
                @if (trade.reviewPending) {
                  <span class="badge badge--pending">Avalie</span>
                }
              </div>
            </a>
          </li>
        } @empty {
          <app-empty-state title="Nenhuma troca ainda" message="Encontre algo na vitrine ou publique sua primeira oferta.">
            <a class="button" routerLink="/">Ver vitrine</a>
          </app-empty-state>
        }
      </ul>
    }
  `,
})
export class TradesPage {
  protected readonly trades = signal<Trade[] | null>(null);
  protected readonly error = signal<string | null>(null);

  constructor() {
    inject(TradeApi).mine().subscribe({
      next: (page) => this.trades.set(page.items),
      error: (err: unknown) => this.error.set(toErrorMessage(err)),
    });
  }
}
