import 'package:flutter/material.dart';
import 'package:go_router/go_router.dart';
import 'package:provider/provider.dart';

import '../../core/api/models.dart';
import '../../core/repositories/trade_repository.dart';
import '../../shared/async_view.dart';
import '../../shared/cu_text.dart';

class TradesScreen extends StatefulWidget {
  const TradesScreen({super.key});

  @override
  State<TradesScreen> createState() => _TradesScreenState();
}

class _TradesScreenState extends State<TradesScreen> {
  late Future<List<Trade>> _trades;

  @override
  void initState() {
    super.initState();
    _trades = context.read<TradeRepository>().mine();
  }

  void _reload() => setState(() => _trades = context.read<TradeRepository>().mine());

  @override
  Widget build(BuildContext context) {
    return Scaffold(
      appBar: AppBar(title: const Text('Trocas')),
      body: AsyncView<List<Trade>>(
        future: _trades,
        onRetry: _reload,
        builder: (context, trades) => trades.isEmpty
            ? const MessageView(icon: Icons.handshake_outlined, title: 'Nenhuma troca ainda')
            : RefreshIndicator(
                onRefresh: () async => _reload(),
                child: ListView.separated(
                  padding: const EdgeInsets.all(16),
                  itemCount: trades.length,
                  separatorBuilder: (_, _) => const SizedBox(height: 8),
                  itemBuilder: (context, index) {
                    final trade = trades[index];
                    return Card(
                      child: ListTile(
                        title: Text(trade.offerTitle),
                        subtitle: Text('${trade.iAmBuyer ? 'Você contratou de' : 'Você vendeu para'} ${trade.counterpartName}'
                            '${trade.reviewPending ? ' · avalie!' : ''}'),
                        trailing: Column(
                          mainAxisAlignment: MainAxisAlignment.center,
                          crossAxisAlignment: CrossAxisAlignment.end,
                          children: [
                            CuText(trade.iAmBuyer ? -trade.price : trade.price, signed: true),
                            Text(trade.status.label, style: Theme.of(context).textTheme.labelSmall),
                          ],
                        ),
                        onTap: () => context.go('/trocas/${trade.id}'),
                      ),
                    );
                  },
                ),
              ),
      ),
    );
  }
}
