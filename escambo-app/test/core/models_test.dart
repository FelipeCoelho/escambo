import 'package:flutter_test/flutter_test.dart';
import 'package:escambo_app/core/api/models.dart';

void main() {
  Map<String, Object?> tradeJson({String status = 'RESERVADA', String role = 'COMPRADOR', String? deliveredAt}) => {
        'id': 't-1',
        'offerTitle': 'Conserto de vazamento',
        'price': 32,
        'status': status,
        'myRole': role,
        'counterpartName': 'João',
        'createdAt': '2026-12-05T12:00:00Z',
        'deliveredAt': deliveredAt,
        'autoConfirmAt': null,
        'buyerRequestedCancel': false,
        'sellerRequestedCancel': false,
        'reviewPending': false,
      };

  test('buyer confirms, seller delivers once', () {
    final asBuyer = Trade.fromJson(tradeJson());
    expect(asBuyer.canConfirm, isTrue);
    expect(asBuyer.canDeliver, isFalse);

    final asSeller = Trade.fromJson(tradeJson(role: 'VENDEDOR'));
    expect(asSeller.canDeliver, isTrue);
    expect(Trade.fromJson(tradeJson(role: 'VENDEDOR', deliveredAt: '2026-12-06T10:00:00Z')).canDeliver, isFalse);
  });

  test('closed trades allow no actions', () {
    final trade = Trade.fromJson(tradeJson(status: 'CONCLUIDA'));
    expect(trade.status, TradeStatus.concluida);
    expect(trade.canConfirm || trade.canRequestCancel || trade.canDispute, isFalse);
  });

  test('wallet simulates the credit limit like the backend', () {
    final wallet = Wallet.fromJson({
      'balance': 32,
      'reserved': 15,
      'available': 17,
      'creditLimit': 50,
      'floor': -50,
      'atLimit': false,
    });
    expect(wallet.canAfford(67), isTrue);
    expect(wallet.canAfford(67.01), isFalse);
  });
}
