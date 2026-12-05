import { ChangeDetectionStrategy, Component, computed, effect, inject, input, signal } from '@angular/core';
import { Router, RouterLink } from '@angular/router';
import { CatalogApi } from '../../core/api/catalog-api';
import { toErrorMessage } from '../../core/api/error-message';
import { Offer, Wallet } from '../../core/api/models';
import { TradeApi } from '../../core/api/trade-api';
import { WalletApi } from '../../core/api/wallet-api';
import { AuthService } from '../../core/auth/auth-service';
import { CategoryStore } from '../../core/catalog/category-store';
import { purchaseImpact } from '../../core/trade/trade-rules';
import { Alert } from '../../shared/alert';
import { CuPipe } from '../../shared/cu.pipe';
import { Rating } from '../../shared/rating';

@Component({
  selector: 'app-offer-page',
  imports: [RouterLink, CuPipe, Rating, Alert],
  changeDetection: ChangeDetectionStrategy.OnPush,
  templateUrl: './offer-page.html',
})
export class OfferPage {
  readonly id = input.required<string>();

  private readonly catalog = inject(CatalogApi);
  private readonly walletApi = inject(WalletApi);
  private readonly tradeApi = inject(TradeApi);
  private readonly router = inject(Router);
  protected readonly auth = inject(AuthService);
  protected readonly categories = inject(CategoryStore);

  protected readonly offer = signal<Offer | null>(null);
  protected readonly wallet = signal<Wallet | null>(null);
  protected readonly error = signal<string | null>(null);
  protected readonly busy = signal(false);

  protected readonly isMine = computed(() => this.offer()?.seller.id === this.auth.member()?.id);
  protected readonly impact = computed(() => {
    const offer = this.offer();
    const wallet = this.wallet();
    return offer && wallet ? purchaseImpact(wallet, offer.price) : null;
  });

  constructor() {
    effect(() => {
      this.catalog.offer(this.id()).subscribe({
        next: (offer) => this.offer.set(offer),
        error: (err: unknown) => this.error.set(toErrorMessage(err)),
      });
      if (this.auth.isAuthenticated()) {
        this.walletApi.wallet().subscribe({ next: (wallet) => this.wallet.set(wallet) });
      }
    });
  }

  protected contract(): void {
    this.busy.set(true);
    this.error.set(null);
    this.tradeApi.contract(this.id()).subscribe({
      next: (trade) => void this.router.navigate(['/trocas', trade.id]),
      error: (err: unknown) => {
        this.error.set(toErrorMessage(err));
        this.busy.set(false);
      },
    });
  }
}
