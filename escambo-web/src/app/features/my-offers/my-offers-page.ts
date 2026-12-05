import { ChangeDetectionStrategy, Component, inject, signal } from '@angular/core';
import { NonNullableFormBuilder, ReactiveFormsModule, Validators } from '@angular/forms';
import { CatalogApi } from '../../core/api/catalog-api';
import { toErrorMessage } from '../../core/api/error-message';
import { Offer, OfferType } from '../../core/api/models';
import { CategoryStore } from '../../core/catalog/category-store';
import { Alert } from '../../shared/alert';
import { CuPipe } from '../../shared/cu.pipe';
import { EmptyState } from '../../shared/empty-state';

@Component({
  selector: 'app-my-offers-page',
  imports: [ReactiveFormsModule, CuPipe, Alert, EmptyState],
  changeDetection: ChangeDetectionStrategy.OnPush,
  templateUrl: './my-offers-page.html',
})
export class MyOffersPage {
  private readonly api = inject(CatalogApi);
  protected readonly store = inject(CategoryStore);
  protected readonly offers = signal<Offer[]>([]);
  protected readonly editingId = signal<string | null>(null);
  protected readonly error = signal<string | null>(null);
  protected readonly notice = signal<string | null>(null);

  protected readonly form = inject(NonNullableFormBuilder).group({
    type: ['SERVICO' as OfferType, Validators.required],
    title: ['', [Validators.required, Validators.maxLength(80)]],
    description: ['', [Validators.required, Validators.maxLength(1000)]],
    categoryCode: ['', Validators.required],
    price: [10, [Validators.required, Validators.min(0.01)]],
    hours: [1],
    active: [true],
  });

  constructor() {
    this.reload();
  }

  /** Ajuda a calibrar o preço: 1 hora ≈ 10 CU (sugestão, não regra). */
  protected applyReference(): void {
    const reference = this.store.rules()?.suggestedHourlyReference ?? 10;
    this.form.patchValue({ price: Math.round(Number(this.form.getRawValue().hours) * reference * 100) / 100 });
  }

  protected edit(offer: Offer): void {
    this.editingId.set(offer.id);
    this.form.patchValue({ ...offer, hours: 1 });
  }

  protected cancelEdit(): void {
    this.editingId.set(null);
    this.form.reset();
  }

  private static readonly FIELD_LABELS: Record<string, string> = {
    title: 'Título',
    description: 'Descrição',
    categoryCode: 'Categoria',
    price: 'Preço',
  };

  protected showError(name: keyof typeof this.form.controls): boolean {
    const control = this.form.controls[name];
    return control.invalid && control.touched;
  }

  protected save(): void {
    if (this.form.invalid) {
      this.form.markAllAsTouched();
      const missing = Object.entries(this.form.controls)
        .filter(([, control]) => control.invalid)
        .map(([name]) => MyOffersPage.FIELD_LABELS[name] ?? name);
      this.notice.set(null);
      this.error.set(`Revise os campos: ${missing.join(', ')}.`);
      return;
    }
    const { hours: _hours, ...value } = this.form.getRawValue();
    const request = { ...value, price: Number(value.price), photoUrl: null };
    const editingId = this.editingId();
    const call = editingId ? this.api.update(editingId, request) : this.api.publish(request);
    call.subscribe({
      next: () => {
        this.notice.set(editingId ? 'Oferta atualizada.' : 'Oferta publicada na vitrine!');
        this.error.set(null);
        this.cancelEdit();
        this.reload();
      },
      error: (err: unknown) => this.error.set(toErrorMessage(err)),
    });
  }

  protected toggle(offer: Offer): void {
    const { type, title, description, categoryCode, price, photoUrl } = offer;
    this.api
      .update(offer.id, { type, title, description, categoryCode, price, photoUrl, active: !offer.active })
      .subscribe({ next: () => this.reload(), error: (err: unknown) => this.error.set(toErrorMessage(err)) });
  }

  private reload(): void {
    this.api.myOffers().subscribe({ next: (offers) => this.offers.set(offers) });
  }
}
