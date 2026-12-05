import { Trade, Wallet } from '../api/models';
import { purchaseImpact, tradeActions } from './trade-rules';

const trade = (overrides: Partial<Trade>): Trade => ({
  id: 't',
  offerId: 'o',
  offerTitle: 'Conserto',
  price: 32,
  status: 'RESERVADA',
  myRole: 'COMPRADOR',
  counterpartId: 'j',
  counterpartName: 'João',
  createdAt: '2026-12-05T12:00:00Z',
  deliveredAt: null,
  autoConfirmAt: null,
  buyerRequestedCancel: false,
  sellerRequestedCancel: false,
  disputeReason: null,
  closedAt: null,
  reviewPending: false,
  reviews: [],
  ...overrides,
});

describe('trade rules', () => {
  it('only the seller delivers and only the buyer confirms', () => {
    expect(tradeActions.canConfirm(trade({}))).toBe(true);
    expect(tradeActions.canDeliver(trade({}))).toBe(false);
    expect(tradeActions.canDeliver(trade({ myRole: 'VENDEDOR' }))).toBe(true);
    expect(tradeActions.canDeliver(trade({ myRole: 'VENDEDOR', deliveredAt: '2026-12-06T00:00:00Z' }))).toBe(false);
  });

  it('cancel request is hidden once the viewer already asked', () => {
    expect(tradeActions.canRequestCancel(trade({ buyerRequestedCancel: true }))).toBe(false);
    expect(tradeActions.canRequestCancel(trade({ myRole: 'VENDEDOR', buyerRequestedCancel: true }))).toBe(true);
    expect(tradeActions.canRequestCancel(trade({ status: 'CONCLUIDA' }))).toBe(false);
  });

  it('simulates the credit limit like the backend', () => {
    const wallet: Wallet = { balance: 0, reserved: 0, available: 0, creditLimit: 50, floor: -50, atLimit: false };
    expect(purchaseImpact(wallet, 50)).toEqual({ availableAfter: -50, allowed: true });
    expect(purchaseImpact(wallet, 50.01).allowed).toBe(false);
    expect(purchaseImpact({ ...wallet, balance: 32, reserved: 15, available: 17 }, 15)).toEqual({ availableAfter: 2, allowed: true });
  });
});
