import 'package:flutter/material.dart';
import 'package:provider/provider.dart';

import '../../core/api/models.dart';
import '../../core/repositories/catalog_repository.dart';
import '../../shared/async_view.dart';
import '../../shared/offer_tile.dart';

class ShowcaseScreen extends StatefulWidget {
  const ShowcaseScreen({super.key});

  @override
  State<ShowcaseScreen> createState() => _ShowcaseScreenState();
}

class _ShowcaseScreenState extends State<ShowcaseScreen> {
  final _search = TextEditingController();
  String? _category;
  late Future<List<Offer>> _offers;
  late Future<List<Category>> _categories;

  CatalogRepository get _repository => context.read<CatalogRepository>();

  @override
  void initState() {
    super.initState();
    _categories = _repository.categories();
    _offers = _load();
  }

  @override
  void dispose() {
    _search.dispose();
    super.dispose();
  }

  Future<List<Offer>> _load() => _repository.search(category: _category, text: _search.text);

  void _reload() => setState(() => _offers = _load());

  @override
  Widget build(BuildContext context) {
    return Scaffold(
      appBar: AppBar(title: const Text('Escambo')),
      body: Column(
        children: [
          Padding(
            padding: const EdgeInsets.fromLTRB(16, 8, 16, 0),
            child: SearchBar(
              controller: _search,
              hintText: 'Encanador, bolo, aula…',
              leading: const Icon(Icons.search),
              onSubmitted: (_) => _reload(),
            ),
          ),
          SizedBox(
            height: 56,
            child: FutureBuilder<List<Category>>(
              future: _categories,
              builder: (context, snapshot) => ListView(
                scrollDirection: Axis.horizontal,
                padding: const EdgeInsets.symmetric(horizontal: 16, vertical: 8),
                children: [
                  for (final category in snapshot.data ?? const <Category>[])
                    Padding(
                      padding: const EdgeInsets.only(right: 8),
                      child: FilterChip(
                        label: Text(category.name),
                        selected: _category == category.code,
                        onSelected: (selected) {
                          _category = selected ? category.code : null;
                          _reload();
                        },
                      ),
                    ),
                ],
              ),
            ),
          ),
          Expanded(
            child: AsyncView<List<Offer>>(
              future: _offers,
              onRetry: _reload,
              builder: (context, offers) => offers.isEmpty
                  ? const MessageView(
                      icon: Icons.storefront_outlined,
                      title: 'Nenhuma oferta encontrada',
                      message: 'Que tal ser a primeira pessoa a oferecer isso no bairro?',
                    )
                  : RefreshIndicator(
                      onRefresh: () async => _reload(),
                      child: ListView.separated(
                        padding: const EdgeInsets.all(16),
                        itemCount: offers.length,
                        separatorBuilder: (_, _) => const SizedBox(height: 12),
                        itemBuilder: (context, index) => OfferTile(offer: offers[index]),
                      ),
                    ),
            ),
          ),
        ],
      ),
    );
  }
}
