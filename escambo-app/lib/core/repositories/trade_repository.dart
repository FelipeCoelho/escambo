import '../api/api_client.dart';
import '../api/models.dart';

class TradeRepository {
  TradeRepository(this._api);

  final ApiClient _api;

  Future<Trade> contract(String offerId) async => _trade(await _api.post('/trades', {'offerId': offerId}));

  Future<List<Trade>> mine() async => parseItems(await _api.get('/trades', query: {'size': '50'}), Trade.fromJson);

  Future<Trade> get(String tradeId) async => _trade(await _api.get(_path(tradeId)));

  Future<Trade> deliver(String tradeId) async => _trade(await _api.post('${_path(tradeId)}/delivery'));

  Future<Trade> confirm(String tradeId) async => _trade(await _api.post('${_path(tradeId)}/confirmation'));

  Future<Trade> requestCancel(String tradeId) async => _trade(await _api.post('${_path(tradeId)}/cancellation'));

  Future<Trade> dispute(String tradeId, String reason) async =>
      _trade(await _api.post('${_path(tradeId)}/dispute', {'reason': reason}));

  Future<void> review(String tradeId, int rating, String comment) async {
    await _api.post('${_path(tradeId)}/reviews', {'rating': rating, 'comment': comment});
  }

  Future<List<ChatMessage>> messages(String tradeId) async =>
      parseList(await _api.get('${_path(tradeId)}/messages'), ChatMessage.fromJson);

  Future<void> send(String tradeId, String text) async {
    await _api.post('${_path(tradeId)}/messages', {'text': text});
  }

  static String _path(String tradeId) => '/trades/${Uri.encodeComponent(tradeId)}';

  static Trade _trade(Object? json) => Trade.fromJson(json! as Map<String, Object?>);
}
