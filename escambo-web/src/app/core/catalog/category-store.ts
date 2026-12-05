import { Injectable, computed, inject } from '@angular/core';
import { toSignal } from '@angular/core/rxjs-interop';
import { catchError, of } from 'rxjs';
import { CatalogApi } from '../api/catalog-api';
import { Category, EconomyRules } from '../api/models';

/** Categorias e regras da economia carregadas uma vez e compartilhadas. */
@Injectable({ providedIn: 'root' })
export class CategoryStore {
  private readonly api = inject(CatalogApi);

  readonly categories = toSignal(this.api.categories().pipe(catchError(() => of<Category[]>([]))), {
    initialValue: [] as Category[],
  });

  readonly rules = toSignal(this.api.rules().pipe(catchError(() => of<EconomyRules | null>(null))), {
    initialValue: null,
  });

  private readonly names = computed(() => new Map(this.categories().map((category) => [category.code, category.name])));

  nameOf(code: string): string {
    return this.names().get(code) ?? code;
  }
}
