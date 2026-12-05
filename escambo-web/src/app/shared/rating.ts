import { ChangeDetectionStrategy, Component, computed, input } from '@angular/core';

/** Reputação "★ 4,9 (12)" — só exibe quando há avaliações. */
@Component({
  selector: 'app-rating',
  changeDetection: ChangeDetectionStrategy.OnPush,
  template: `
    @if (count() > 0) {
      <span class="rating" [attr.aria-label]="'Nota ' + label() + ' em ' + count() + ' avaliações'">
        <span aria-hidden="true">★</span> {{ label() }} <span class="muted">({{ count() }})</span>
      </span>
    } @else {
      <span class="rating muted">Sem avaliações</span>
    }
  `,
})
export class Rating {
  readonly average = input(0);
  readonly count = input(0);
  protected readonly label = computed(() => this.average().toLocaleString('pt-BR', { maximumFractionDigits: 1 }));
}
