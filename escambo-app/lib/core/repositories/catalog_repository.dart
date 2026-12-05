import '../api/api_client.dart';
import '../api/models.dart';

class CatalogRepository {
  CatalogRepository(this._api);

  final ApiClient _api;
  Future<List<Category>>? _categories;

  Future<List<Category>> categories() => _categories ??= _loadCategories();

  Future<List<Category>> _loadCategories() async {
    try {
      return parseList(await _api.get('/categories'), Category.fromJson);
    } catch (_) {
      _categories = null;
      rethrow;
    }
  }

  Future<List<Offer>> search({String? category, String? text}) async =>
      parseItems(await _api.get('/offers', query: {'category': category ?? '', 'q': text ?? '', 'size': '30'}),
          Offer.fromJson);

  Future<Offer> offer(String offerId) async =>
      Offer.fromJson((await _api.get('/offers/${Uri.encodeComponent(offerId)}'))! as Map<String, Object?>);
}
