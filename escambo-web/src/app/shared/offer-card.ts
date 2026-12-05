import { ChangeDetectionStrategy, Component, inject, input } from '@angular/core';
import { RouterLink } from '@angular/router';
import { Offer } from '../core/api/models';
import { CategoryStore } from '../core/catalog/category-store';
import { CuPipe } from './cu.pipe';
import { Rating } from './rating';

@Component({
  selector: 'app-offer-card',
  imports: [RouterLink, CuPipe, Rating],
  changeDetection: ChangeDetectionStrategy.OnPush,
  template: `
    <a class="card card--interactive offer-card" [routerLink]="['/ofertas', offer().id]">
      <span class="chip">{{ offer().type === 'SERVICO' ? 'Serviço' : 'Produto' }} · {{ categories.nameOf(offer().categoryCode) }}</span>
      <h3 class="card__title">{{ offer().title }}</h3>
      <p class="card__text clamp">{{ offer().description }}</p>
      <div class="offer-card__footer">
        <div>
          <p class="small">{{ offer().seller.name }} · {{ offer().neighborhood }}</p>
          <app-rating [average]="offer().seller.averageRating" [count]="offer().seller.reviewCount" />
        </div>
        <strong class="coin">{{ offer().price | cu }}</strong>
      </div>
    </a>
  `,
})
export class OfferCard {
  readonly offer = input.required<Offer>();
  protected readonly categories = inject(CategoryStore);
}
