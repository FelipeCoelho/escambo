import { ChangeDetectionStrategy, Component, inject, signal } from '@angular/core';
import { NonNullableFormBuilder, ReactiveFormsModule, Validators } from '@angular/forms';
import { Observable } from 'rxjs';
import { AdminApi } from '../../core/api/admin-api';
import { toErrorMessage } from '../../core/api/error-message';
import { Dispute, DisputeDecision, LedgerHealth } from '../../core/api/models';
import { Alert } from '../../shared/alert';
import { CuPipe } from '../../shared/cu.pipe';
import { EmptyState } from '../../shared/empty-state';

@Component({
  selector: 'app-admin-page',
  imports: [ReactiveFormsModule, CuPipe, Alert, EmptyState],
  changeDetection: ChangeDetectionStrategy.OnPush,
  templateUrl: './admin-page.html',
})
export class AdminPage {
  private readonly api = inject(AdminApi);
  protected readonly health = signal<LedgerHealth | null>(null);
  protected readonly disputes = signal<Dispute[]>([]);
  protected readonly error = signal<string | null>(null);
  protected readonly notice = signal<string | null>(null);
  protected readonly moderation = inject(NonNullableFormBuilder).group({
    memberId: ['', Validators.required],
    offerId: [''],
  });

  constructor() {
    this.reload();
  }

  protected resolve(dispute: Dispute, decision: DisputeDecision): void {
    this.run(this.api.resolve(dispute.tradeId, decision), 'Disputa resolvida.');
  }

  protected suspend(): void {
    this.run(this.api.setMemberStatus(this.moderation.getRawValue().memberId, 'SUSPENDED'), 'Membro suspenso.');
  }

  protected reactivate(): void {
    this.run(this.api.setMemberStatus(this.moderation.getRawValue().memberId, 'ACTIVE'), 'Membro reativado.');
  }

  protected deactivateOffer(): void {
    this.run(this.api.setOfferActive(this.moderation.getRawValue().offerId, false), 'Oferta retirada da vitrine.');
  }

  private run(action: Observable<unknown>, success: string): void {
    this.error.set(null);
    action.subscribe({
      next: () => {
        this.notice.set(success);
        this.reload();
      },
      error: (err: unknown) => this.error.set(toErrorMessage(err)),
    });
  }

  private reload(): void {
    this.api.health().subscribe({ next: (health) => this.health.set(health) });
    this.api.disputes().subscribe({
      next: (page) => this.disputes.set(page.items),
      error: (err: unknown) => this.error.set(toErrorMessage(err)),
    });
  }
}
