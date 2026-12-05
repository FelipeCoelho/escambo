import { ChangeDetectionStrategy, Component, computed, input } from '@angular/core';
import { TradeStatus } from '../core/api/models';
import { TRADE_STATUS } from '../core/trade/trade-rules';

@Component({
  selector: 'app-trade-status',
  changeDetection: ChangeDetectionStrategy.OnPush,
  template: `<span [class]="'badge badge--' + meta().tone">{{ meta().label }}</span>`,
})
export class TradeStatusBadge {
  readonly status = input.required<TradeStatus>();
  protected readonly meta = computed(() => TRADE_STATUS[this.status()]);
}
