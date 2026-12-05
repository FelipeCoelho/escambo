import 'package:flutter/material.dart';
import 'package:go_router/go_router.dart';
import 'package:provider/provider.dart';

import '../../core/api/models.dart';
import '../../core/repositories/wallet_repository.dart';
import '../../shared/async_view.dart';
import '../../shared/cu_text.dart';
import '../../shared/formatters.dart';

class WalletScreen extends StatefulWidget {
  const WalletScreen({super.key});

  @override
  State<WalletScreen> createState() => _WalletScreenState();
}

class _WalletScreenState extends State<WalletScreen> {
  late Future<(Wallet, List<StatementEntry>)> _data;

  @override
  void initState() {
    super.initState();
    _data = _load();
  }

  Future<(Wallet, List<StatementEntry>)> _load() async {
    final repository = context.read<WalletRepository>();
    final wallet = repository.wallet();
    final statement = repository.statement();
    return (await wallet, await statement);
  }

  Future<void> _refresh() async {
    final next = _load();
    setState(() => _data = next);
    await next;
  }

  @override
  Widget build(BuildContext context) {
    final textTheme = Theme.of(context).textTheme;
    return Scaffold(
      appBar: AppBar(title: const Text('Carteira')),
      body: AsyncView<(Wallet, List<StatementEntry>)>(
        future: _data,
        onRetry: () => setState(() => _data = _load()),
        builder: (context, data) {
          final (wallet, entries) = data;
          return RefreshIndicator(
            onRefresh: _refresh,
            child: ListView(
              padding: const EdgeInsets.all(16),
              children: [
                Card(
                  child: Padding(
                    padding: const EdgeInsets.all(16),
                    child: Column(
                      crossAxisAlignment: CrossAxisAlignment.start,
                      children: [
                        Text('Disponível', style: textTheme.labelLarge),
                        CuText(wallet.available, style: textTheme.displaySmall),
                        const Divider(height: 24),
                        _row('Saldo', wallet.balance),
                        _row('Reservado', wallet.reserved),
                        _row('Limite', wallet.floor),
                      ],
                    ),
                  ),
                ),
                if (wallet.atLimit) ...[
                  const SizedBox(height: 12),
                  Text('Você chegou ao limite. Ofereça um serviço ou produto para voltar a contratar.',
                      style: textTheme.bodyMedium?.copyWith(color: Theme.of(context).colorScheme.error)),
                ],
                const SizedBox(height: 8),
                Text('Coin Unidos só circula no Escambo: não é dinheiro e não pode ser trocado por reais.',
                    style: textTheme.bodySmall),
                const SizedBox(height: 16),
                Text('Extrato', style: textTheme.titleMedium),
                if (entries.isEmpty)
                  const Padding(padding: EdgeInsets.all(16), child: Text('Nenhuma troca liquidada ainda.')),
                for (final entry in entries)
                  ListTile(
                    contentPadding: EdgeInsets.zero,
                    title: Text(entry.description),
                    subtitle: Text(formatDateTime(entry.createdAt)),
                    trailing: CuText(entry.amount, signed: true),
                    onTap: () => context.go('/trocas/${entry.tradeId}'),
                  ),
              ],
            ),
          );
        },
      ),
    );
  }

  Widget _row(String label, double value) => Padding(
        padding: const EdgeInsets.symmetric(vertical: 2),
        child: Row(mainAxisAlignment: MainAxisAlignment.spaceBetween, children: [Text(label), CuText(value)]),
      );
}
