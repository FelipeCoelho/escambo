import { DatePipe } from '@angular/common';
import { ChangeDetectionStrategy, Component, DestroyRef, effect, inject, input, signal } from '@angular/core';
import { NonNullableFormBuilder, ReactiveFormsModule, Validators } from '@angular/forms';
import { RouterLink } from '@angular/router';
import { Observable, interval } from 'rxjs';
import { toErrorMessage } from '../../core/api/error-message';
import { ChatMessage, Trade } from '../../core/api/models';
import { TradeApi } from '../../core/api/trade-api';
import { tradeActions } from '../../core/trade/trade-rules';
import { Alert } from '../../shared/alert';
import { CuPipe } from '../../shared/cu.pipe';
import { TradeStatusBadge } from '../../shared/trade-status';

const CHAT_REFRESH_MS = 10_000;

@Component({
  selector: 'app-trade-page',
  imports: [ReactiveFormsModule, RouterLink, DatePipe, CuPipe, Alert, TradeStatusBadge],
  changeDetection: ChangeDetectionStrategy.OnPush,
  templateUrl: './trade-page.html',
})
export class TradePage {
  readonly id = input.required<string>();

  private readonly api = inject(TradeApi);
  private readonly fb = inject(NonNullableFormBuilder);
  protected readonly actions = tradeActions;
  protected readonly trade = signal<Trade | null>(null);
  protected readonly messages = signal<ChatMessage[]>([]);
  protected readonly error = signal<string | null>(null);
  protected readonly notice = signal<string | null>(null);
  protected readonly busy = signal(false);
  protected readonly ratings = [5, 4, 3, 2, 1];

  protected readonly chatForm = this.fb.group({ text: ['', [Validators.required, Validators.maxLength(1000)]] });
  protected readonly reviewForm = this.fb.group({
    rating: [5, Validators.required],
    comment: ['', Validators.maxLength(500)],
  });
  protected readonly disputeForm = this.fb.group({ reason: ['', [Validators.required, Validators.maxLength(1000)]] });

  constructor() {
    effect(() => {
      const tradeId = this.id();
      this.api.get(tradeId).subscribe({
        next: (trade) => this.trade.set(trade),
        error: (err: unknown) => this.error.set(toErrorMessage(err)),
      });
      this.loadMessages(tradeId);
    });
    const polling = interval(CHAT_REFRESH_MS).subscribe(() => this.loadMessages(this.id()));
    inject(DestroyRef).onDestroy(() => polling.unsubscribe());
  }

  protected deliver(): void {
    this.run(this.api.deliver(this.id()), 'Entrega registrada. A outra parte já pode confirmar.');
  }

  protected confirm(): void {
    this.run(this.api.confirm(this.id()), 'Entrega confirmada! Os CU foram liberados.');
  }

  protected requestCancel(): void {
    this.run(this.api.requestCancel(this.id()), 'Pedido de cancelamento registrado.');
  }

  protected dispute(): void {
    this.run(this.api.dispute(this.id(), this.disputeForm.getRawValue().reason), 'Disputa aberta. A administração vai analisar.');
  }

  protected sendMessage(): void {
    const text = this.chatForm.getRawValue().text.trim();
    this.api.send(this.id(), text).subscribe({
      next: (message) => {
        this.messages.update((list) => [...list, message]);
        this.chatForm.reset();
      },
      error: (err: unknown) => this.error.set(toErrorMessage(err)),
    });
  }

  protected review(): void {
    const { rating, comment } = this.reviewForm.getRawValue();
    this.busy.set(true);
    this.api.review(this.id(), Number(rating), comment).subscribe({
      next: () => {
        this.notice.set('Obrigado pela avaliação!');
        this.reload();
      },
      error: (err: unknown) => this.fail(err),
    });
  }

  private run(action: Observable<Trade>, success: string): void {
    this.busy.set(true);
    this.error.set(null);
    this.notice.set(null);
    action.subscribe({
      next: (trade) => {
        this.trade.set(trade);
        this.notice.set(success);
        this.busy.set(false);
      },
      error: (err: unknown) => this.fail(err),
    });
  }

  private reload(): void {
    this.api.get(this.id()).subscribe((trade) => {
      this.trade.set(trade);
      this.busy.set(false);
    });
  }

  private loadMessages(tradeId: string): void {
    this.api.messages(tradeId).subscribe({ next: (list) => this.messages.set(list) });
  }

  private fail(err: unknown): void {
    this.error.set(toErrorMessage(err));
    this.busy.set(false);
  }
}
