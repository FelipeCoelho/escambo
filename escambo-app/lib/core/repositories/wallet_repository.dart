import '../api/api_client.dart';
import '../api/models.dart';

class WalletRepository {
  WalletRepository(this._api);

  final ApiClient _api;

  Future<Wallet> wallet() async => Wallet.fromJson((await _api.get('/wallet'))! as Map<String, Object?>);

  Future<List<StatementEntry>> statement() async =>
      parseItems(await _api.get('/wallet/statement', query: {'size': '50'}), StatementEntry.fromJson);
}
