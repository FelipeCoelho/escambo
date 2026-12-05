import { ChangeDetectionStrategy, Component, effect, inject, input, signal } from '@angular/core';
import { CatalogApi } from '../../core/api/catalog-api';
import { toErrorMessage } from '../../core/api/error-message';
import { PublicProfile } from '../../core/api/models';
import { Alert } from '../../shared/alert';
import { Rating } from '../../shared/rating';

@Component({
  selector: 'app-member-page',
  imports: [Alert, Rating],
  changeDetection: ChangeDetectionStrategy.OnPush,
  template: `
    <app-alert [message]="error()" />
    @if (profile(); as profile) {
      <section class="panel narrow">
        <span class="avatar" aria-hidden="true">{{ profile.name.charAt(0) }}</span>
        <h1>{{ profile.name }}</h1>
        <p class="muted">{{ profile.neighborhood }}</p>
        <app-rating [average]="profile.averageRating" [count]="profile.reviewCount" />
        <ul class="chips">
          @for (skill of profile.skills; track skill) {
            <li class="chip">{{ skill }}</li>
          }
        </ul>
      </section>
    }
  `,
})
export class MemberPage {
  readonly id = input.required<string>();
  private readonly api = inject(CatalogApi);
  protected readonly profile = signal<PublicProfile | null>(null);
  protected readonly error = signal<string | null>(null);

  constructor() {
    effect(() =>
      this.api.member(this.id()).subscribe({
        next: (profile) => this.profile.set(profile),
        error: (err: unknown) => this.error.set(toErrorMessage(err)),
      }),
    );
  }
}
