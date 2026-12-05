import { ChangeDetectionStrategy, Component, input } from '@angular/core';

@Component({
  selector: 'app-alert',
  changeDetection: ChangeDetectionStrategy.OnPush,
  template: `
    @if (message()) {
      <p class="alert" [class.alert--success]="tone() === 'success'" [attr.role]="tone() === 'error' ? 'alert' : 'status'">
        {{ message() }}
      </p>
    }
  `,
})
export class Alert {
  readonly message = input<string | null>(null);
  readonly tone = input<'error' | 'success'>('error');
}
