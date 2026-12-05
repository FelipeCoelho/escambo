import 'package:flutter/material.dart';
import 'package:go_router/go_router.dart';
import 'package:provider/provider.dart';

import '../../core/api/models.dart';
import '../../core/repositories/catalog_repository.dart';
import '../../core/repositories/trade_repository.dart';
import '../../core/repositories/wallet_repository.dart';
import '../../core/session/session_controller.dart';
import '../../shared/async_view.dart';
import '../../shared/cu_text.dart';
import '../../shared/formatters.dart';
import '../../shared/rating_text.dart';

class OfferScreen extends StatefulWidget {
  const OfferScreen({super.key, required this.offerId});

  final String offerId;

  @override
  State<OfferScreen> createState() => _OfferScreenState();
}

class _OfferScreenState extends State<OfferScreen> {
  late Future<Offer> _offer;
  Wallet? _wallet;
  bool _busy = false;

  @override
  void initState() {
    super.initState();
    _offer = context.read<CatalogRepository>().offer(widget.offerId);
    _loadWallet();
  }

  Future<void> _loadWallet() async {
    if (!context.read<SessionController>().isAuthenticated) return;
    try {
      final wallet = await context.read<WalletRepository>().wallet();
      if (mounted) setState(() => _wallet = wallet);
    } on Exception {
      // A carteira é só informativa nesta tela; o backend valida o limite.
    }
  }

  Future<void> _contract(Offer offer) async {
    final session = context.read<SessionController>();
    if (!session.isAuthenticated) {
      context.push('/entrar?from=${Uri.encodeComponent('/ofertas/${offer.id}')}');
      return;
    }
    final messenger = ScaffoldMessenger.of(context);
    final trades = context.read<TradeRepository>();
    setState(() => _busy = true);
    try {
      final trade = await trades.contract(offer.id);
      if (mounted) context.go('/trocas/${trade.id}');
    } on Exception catch (error) {
      messenger.showSnackBar(SnackBar(content: Text(errorMessageOf(error))));
    } finally {
      if (mounted) setState(() => _busy = false);
    }
  }

  @override
  Widget build(BuildContext context) {
    final textTheme = Theme.of(context).textTheme;
    final me = context.watch<SessionController>().member;
    return Scaffold(
      appBar: AppBar(title: const Text('Oferta')),
      body: AsyncView<Offer>(
        future: _offer,
        builder: (context, offer) {
          final wallet = _wallet;
          final isMine = me?.id == offer.seller.id;
          final affordable = wallet?.canAfford(offer.price) ?? true;
          return ListView(
            padding: const EdgeInsets.all(16),
            children: [
              Text(offer.isService ? 'Serviço' : 'Produto', style: textTheme.labelMedium),
              Text(offer.title, style: textTheme.headlineSmall),
              const SizedBox(height: 8),
              Text(offer.description, style: textTheme.bodyLarge),
              const SizedBox(height: 12),
              Text('${offer.seller.name} · ${offer.neighborhood}', style: textTheme.titleSmall),
              RatingText(average: offer.seller.averageRating, count: offer.seller.reviewCount),
              const SizedBox(height: 24),
              CuText(offer.price, style: textTheme.headlineMedium),
              if (wallet != null && !isMine) ...[
                const SizedBox(height: 8),
                Text(
                  'Depois da compra seu disponível fica em ${formatCu(wallet.available - offer.price)} '
                  '(limite ${formatCu(wallet.floor)}).',
                  style: textTheme.bodySmall,
                ),
              ],
              const SizedBox(height: 16),
              if (isMine)
                const Text('Esta oferta é sua.')
              else ...[
                FilledButton(
                  onPressed: _busy || !affordable ? null : () => _contract(offer),
                  child: Text('${offer.isService ? 'Contratar' : 'Comprar'} por ${formatCu(offer.price)}'),
                ),
                const SizedBox(height: 8),
                Text(
                  affordable
                      ? 'Os CU ficam reservados e só vão para ${offer.seller.name} quando você confirmar a entrega.'
                      : 'Essa compra ultrapassa seu limite. Ofereça algo para ganhar CU primeiro.',
                  style: textTheme.bodySmall,
                ),
              ],
            ],
          );
        },
      ),
    );
  }
}
