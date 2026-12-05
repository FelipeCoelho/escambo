import 'package:flutter/material.dart';

import '../core/api/models.dart';

class TradeStatusChip extends StatelessWidget {
  const TradeStatusChip({super.key, required this.status});

  final TradeStatus status;

  @override
  Widget build(BuildContext context) {
    final scheme = Theme.of(context).colorScheme;
    final (background, foreground) = switch (status) {
      TradeStatus.concluida => (scheme.primaryContainer, scheme.onPrimaryContainer),
      TradeStatus.emDisputa => (scheme.errorContainer, scheme.onErrorContainer),
      TradeStatus.cancelada => (scheme.surfaceContainerHighest, scheme.onSurfaceVariant),
      TradeStatus.reservada => (scheme.tertiaryContainer, scheme.onTertiaryContainer),
    };
    return Chip(
      label: Text(status.label),
      backgroundColor: background,
      labelStyle: TextStyle(color: foreground),
      side: BorderSide.none,
      visualDensity: VisualDensity.compact,
    );
  }
}
