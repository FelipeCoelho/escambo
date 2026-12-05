import { ChangeDetectionStrategy, Component, effect, inject, input, signal } from '@angular/core';
import { NonNullableFormBuilder, ReactiveFormsModule } from '@angular/forms';
import { Router, RouterLink } from '@angular/router';
import { CatalogApi } from '../../core/api/catalog-api';
import { toErrorMessage } from '../../core/api/error-message';
import { Offer, Page } from '../../core/api/models';
import { AuthService } from '../../core/auth/auth-service';
import { CategoryStore } from '../../core/catalog/category-store';
import { Alert } from '../../shared/alert';
import { EmptyState } from '../../shared/empty-state';
import { OfferCard } from '../../shared/offer-card';

@Component({
  selector: 'app-showcase-page',
  imports: [ReactiveFormsModule, RouterLink, OfferCard, EmptyState, Alert],
  changeDetection: ChangeDetectionStrategy.OnPush,
  templateUrl: './showcase-page.html',
})
export class ShowcasePage {
  /** Filtros na URL (withComponentInputBinding): a busca pode ser compartilhada. */
  readonly q = input('');
  readonly category = input('');
  readonly neighborhood = input('');

  private readonly api = inject(CatalogApi);
  private readonly router = inject(Router);
  protected readonly auth = inject(AuthService);
  protected readonly store = inject(CategoryStore);
  protected readonly result = signal<Page<Offer> | null>(null);
  protected readonly loading = signal(false);
  protected readonly error = signal<string | null>(null);
  protected readonly filters = inject(NonNullableFormBuilder).group({ q: [''], neighborhood: [''] });

  constructor() {
    effect(() => {
      const criteria = { q: this.q(), category: this.category(), neighborhood: this.neighborhood() };
      this.filters.setValue({ q: criteria.q, neighborhood: criteria.neighborhood }, { emitEvent: false });
      this.load(criteria);
    });
  }

  protected search(): void {
    void this.router.navigate([], { queryParams: this.filters.getRawValue(), queryParamsHandling: 'merge' });
  }

  protected selectCategory(code: string): void {
    void this.router.navigate([], {
      queryParams: { category: this.category() === code ? null : code },
      queryParamsHandling: 'merge',
    });
  }

  private load(criteria: { q: string; category: string; neighborhood: string }): void {
    this.loading.set(true);
    this.error.set(null);
    this.api.search({ ...criteria, size: 24 }).subscribe({
      next: (page) => {
        this.result.set(page);
        this.loading.set(false);
      },
      error: (err: unknown) => {
        this.error.set(toErrorMessage(err));
        this.loading.set(false);
      },
    });
  }
}
