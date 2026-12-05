import { DatePipe } from '@angular/common';
import { ChangeDetectionStrategy, Component, inject, signal } from '@angular/core';
import { RouterLink } from '@angular/router';
import { toErrorMessage } from '../../core/api/error-message';
import { StatementEntry, Wallet } from '../../core/api/models';
import { WalletApi } from '../../core/api/wallet-api';
import { CategoryStore } from '../../core/catalog/category-store';
import { Alert } from '../../shared/alert';
import { CuPipe } from '../../shared/cu.pipe';
import { EmptyState } from '../../shared/empty-state';

@Component({
  selector: 'app-wallet-page',
  imports: [RouterLink, DatePipe, CuPipe, Alert, EmptyState],
  changeDetection: ChangeDetectionStrategy.OnPush,
  template: `
    <h1>Carteira</h1>
    <app-alert [message]="error()" />
    @if (wallet(); as wallet) {
      <section class="stats" aria-label="Resumo da carteira">
        <div class="stat">
          <p class="stat__label">Saldo</p>
          <p class="stat__value" [class.negative]="wallet.balance < 0">{{ wallet.balance | cu }}</p>
        </div>
        <div class="stat">
          <p class="stat__label">Reservado</p>
          <p class="stat__value">{{ wallet.reserved | cu }}</p>
        </div>
        <div class="stat">
          <p class="stat__label">Disponível</p>
          <p class="stat__value" [class.negative]="wallet.available < 0">{{ wallet.available | cu }}</p>
        </div>
        <div class="stat">
          <p class="stat__label">Limite</p>
          <p class="stat__value">{{ wallet.floor | cu }}</p>
        </div>
      </section>
      @if (wallet.atLimit) {
        <p class="alert">Você chegou ao limite. <a routerLink="/minhas-ofertas">Ofereça um serviço ou produto</a> para voltar a contratar.</p>
      }
      @if (store.rules(); as rules) {
        <p class="small muted">
          Ficar negativo é como um "fiado" controlado: seu saldo volta a subir quando outras pessoas contratam você.
          Referência sugerida: 1 hora de trabalho ≈ {{ rules.suggestedHourlyReference | cu }}.
        </p>
      }
    }

    <h2>Extrato</h2>
    @if (entries(); as list) {
      <ul class="statement">
        @for (entry of list; track entry.id) {
          <li class="statement__row">
            <div>
              <p>{{ entry.description }}</p>
              <p class="small muted">{{ entry.createdAt | date: 'd MMM y, HH:mm' }}</p>
            </div>
            <a class="coin" [class.negative]="entry.amount < 0" [routerLink]="['/trocas', entry.tradeId]">{{ entry.amount | cu: true }}</a>
          </li>
        } @empty {
          <app-empty-state title="Nenhuma troca liquidada ainda" message="Os lançamentos aparecem aqui quando uma troca é confirmada." />
        }
      </ul>
    }
  `,
})
export class WalletPage {
  private readonly api = inject(WalletApi);
  protected readonly store = inject(CategoryStore);
  protected readonly wallet = signal<Wallet | null>(null);
  protected readonly entries = signal<StatementEntry[] | null>(null);
  protected readonly error = signal<string | null>(null);

  constructor() {
    this.api.wallet().subscribe({
      next: (wallet) => this.wallet.set(wallet),
      error: (err: unknown) => this.error.set(toErrorMessage(err)),
    });
    this.api.statement().subscribe({ next: (page) => this.entries.set(page.items) });
  }
}
