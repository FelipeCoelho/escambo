import 'package:flutter/material.dart';
import 'package:provider/provider.dart';

import '../../core/api/models.dart';
import '../../core/repositories/trade_repository.dart';
import '../../shared/async_view.dart';
import '../../shared/cu_text.dart';
import '../../shared/formatters.dart';
import '../../shared/trade_status_chip.dart';

class TradeScreen extends StatefulWidget {
  const TradeScreen({super.key, required this.tradeId});

  final String tradeId;

  @override
  State<TradeScreen> createState() => _TradeScreenState();
}

class _TradeScreenState extends State<TradeScreen> {
  final _message = TextEditingController();
  late Future<Trade> _trade;
  List<ChatMessage> _messages = const [];
  bool _busy = false;

  TradeRepository get _repository => context.read<TradeRepository>();

  @override
  void initState() {
    super.initState();
    _trade = _repository.get(widget.tradeId);
    _loadMessages();
  }

  @override
  void dispose() {
    _message.dispose();
    super.dispose();
  }

  Future<void> _loadMessages() async {
    try {
      final messages = await _repository.messages(widget.tradeId);
      if (mounted) setState(() => _messages = messages);
    } on Exception {
      // Conversa indisponível não impede o restante da tela.
    }
  }

  Future<void> _run(Future<Trade> Function() action, String success) async {
    final messenger = ScaffoldMessenger.of(context);
    setState(() => _busy = true);
    try {
      final updated = await action();
      if (!mounted) return;
      setState(() => _trade = Future.value(updated));
      messenger.showSnackBar(SnackBar(content: Text(success)));
    } on Exception catch (error) {
      messenger.showSnackBar(SnackBar(content: Text(errorMessageOf(error))));
    } finally {
      if (mounted) setState(() => _busy = false);
    }
  }

  Future<void> _send() async {
    final text = _message.text.trim();
    if (text.isEmpty) return;
    final messenger = ScaffoldMessenger.of(context);
    try {
      await _repository.send(widget.tradeId, text);
      _message.clear();
      await _loadMessages();
    } on Exception catch (error) {
      messenger.showSnackBar(SnackBar(content: Text(errorMessageOf(error))));
    }
  }

  Future<void> _dispute() async {
    final controller = TextEditingController();
    final reason = await showDialog<String>(
      context: context,
      builder: (dialogContext) => AlertDialog(
        title: const Text('Tive um problema'),
        content: TextField(controller: controller, maxLines: 3, decoration: const InputDecoration(labelText: 'O que aconteceu?')),
        actions: [
          TextButton(onPressed: () => Navigator.of(dialogContext).pop(), child: const Text('Voltar')),
          FilledButton(onPressed: () => Navigator.of(dialogContext).pop(controller.text.trim()), child: const Text('Abrir disputa')),
        ],
      ),
    );
    controller.dispose();
    if (reason == null || reason.isEmpty || !mounted) return;
    await _run(() => _repository.dispute(widget.tradeId, reason), 'Disputa aberta. A administração vai analisar.');
  }

  Future<void> _review() async {
    final rating = await showDialog<int>(
      context: context,
      builder: (dialogContext) => SimpleDialog(
        title: const Text('Sua nota para a troca'),
        children: [
          for (final value in [5, 4, 3, 2, 1])
            SimpleDialogOption(onPressed: () => Navigator.of(dialogContext).pop(value), child: Text('${'★' * value}  $value')),
        ],
      ),
    );
    if (rating == null || !mounted) return;
    final messenger = ScaffoldMessenger.of(context);
    try {
      await _repository.review(widget.tradeId, rating, '');
      if (!mounted) return;
      setState(() => _trade = _repository.get(widget.tradeId));
      messenger.showSnackBar(const SnackBar(content: Text('Obrigado pela avaliação!')));
    } on Exception catch (error) {
      messenger.showSnackBar(SnackBar(content: Text(errorMessageOf(error))));
    }
  }

  @override
  Widget build(BuildContext context) {
    final textTheme = Theme.of(context).textTheme;
    return Scaffold(
      appBar: AppBar(title: const Text('Troca')),
      body: AsyncView<Trade>(
        future: _trade,
        onRetry: () => setState(() => _trade = _repository.get(widget.tradeId)),
        builder: (context, trade) => Column(
          children: [
            Expanded(
              child: ListView(
                padding: const EdgeInsets.all(16),
                children: [
                  Row(
                    children: [
                      Expanded(child: Text(trade.offerTitle, style: textTheme.headlineSmall)),
                      TradeStatusChip(status: trade.status),
                    ],
                  ),
                  Text('${trade.iAmBuyer ? 'Você contratou de' : 'Você vendeu para'} ${trade.counterpartName}'),
                  CuText(trade.price, style: textTheme.headlineMedium),
                  if (trade.deliveredAt != null) Text('Entregue em ${formatDateTime(trade.deliveredAt!)}'),
                  if (trade.autoConfirmAt != null)
                    Text('Confirmação automática em ${formatDateTime(trade.autoConfirmAt!)}', style: textTheme.bodySmall),
                  const SizedBox(height: 16),
                  Wrap(
                    spacing: 8,
                    runSpacing: 8,
                    children: [
                      if (trade.canDeliver)
                        FilledButton(
                          onPressed: _busy ? null : () => _run(() => _repository.deliver(trade.id), 'Entrega registrada.'),
                          child: const Text('Marcar como entregue'),
                        ),
                      if (trade.canConfirm)
                        FilledButton(
                          onPressed: _busy ? null : () => _run(() => _repository.confirm(trade.id), 'CU liberados!'),
                          child: Text('Confirmar e liberar ${formatCu(trade.price)}'),
                        ),
                      if (trade.canRequestCancel)
                        OutlinedButton(
                          onPressed: _busy
                              ? null
                              : () => _run(() => _repository.requestCancel(trade.id), 'Pedido de cancelamento registrado.'),
                          child: const Text('Pedir cancelamento'),
                        ),
                      if (trade.canDispute)
                        TextButton(onPressed: _busy ? null : _dispute, child: const Text('Tive um problema')),
                      if (trade.reviewPending)
                        FilledButton.tonal(onPressed: _review, child: Text('Avaliar ${trade.counterpartName}')),
                    ],
                  ),
                  const Divider(height: 32),
                  Text('Conversa', style: textTheme.titleMedium),
                  if (_messages.isEmpty) const Text('Combine dia e hora por aqui.'),
                  for (final message in _messages)
                    Align(
                      alignment: message.mine ? Alignment.centerRight : Alignment.centerLeft,
                      child: Card(
                        color: message.mine
                            ? Theme.of(context).colorScheme.primaryContainer
                            : Theme.of(context).colorScheme.surfaceContainerHighest,
                        child: Padding(
                          padding: const EdgeInsets.all(12),
                          child: Column(
                            crossAxisAlignment: CrossAxisAlignment.start,
                            children: [
                              Text(message.text),
                              Text('${message.mine ? 'Você' : message.senderName} · ${formatDateTime(message.sentAt)}',
                                  style: textTheme.labelSmall),
                            ],
                          ),
                        ),
                      ),
                    ),
                ],
              ),
            ),
            SafeArea(
              child: Padding(
                padding: const EdgeInsets.fromLTRB(16, 0, 8, 8),
                child: Row(
                  children: [
                    Expanded(
                      child: TextField(
                        controller: _message,
                        textInputAction: TextInputAction.send,
                        decoration: const InputDecoration(hintText: 'Escreva uma mensagem'),
                        onSubmitted: (_) => _send(),
                      ),
                    ),
                    IconButton(tooltip: 'Enviar', onPressed: _send, icon: const Icon(Icons.send)),
                  ],
                ),
              ),
            ),
          ],
        ),
      ),
    );
  }
}
