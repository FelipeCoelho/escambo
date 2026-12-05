import { Trade, TradeStatus, Wallet } from '../api/models';

export const TRADE_STATUS: Record<TradeStatus, { label: string; tone: 'pending' | 'success' | 'muted' | 'alert' }> = {
  RESERVADA: { label: 'CU reservados', tone: 'pending' },
  CONCLUIDA: { label: 'Concluída', tone: 'success' },
  CANCELADA: { label: 'Cancelada', tone: 'muted' },
  EM_DISPUTA: { label: 'Em disputa', tone: 'alert' },
};

/** Espelha as transições do backend, que continua sendo a fonte da regra. */
export const tradeActions = {
  canDeliver: (trade: Trade) => trade.myRole === 'VENDEDOR' && trade.status === 'RESERVADA' && !trade.deliveredAt,
  canConfirm: (trade: Trade) => trade.myRole === 'COMPRADOR' && trade.status === 'RESERVADA',
  canRequestCancel: (trade: Trade) =>
    trade.status === 'RESERVADA' &&
    !(trade.myRole === 'COMPRADOR' ? trade.buyerRequestedCancel : trade.sellerRequestedCancel),
  canDispute: (trade: Trade) => trade.status === 'RESERVADA',
};

/** Simula o efeito de uma compra na carteira, como o backend valida (RN06). */
export function purchaseImpact(wallet: Wallet, price: number): { availableAfter: number; allowed: boolean } {
  const availableAfter = Math.round((wallet.available - price) * 100) / 100;
  return { availableAfter, allowed: availableAfter >= wallet.floor };
}
