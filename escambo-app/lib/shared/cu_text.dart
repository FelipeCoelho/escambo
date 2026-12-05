import 'package:flutter/material.dart';

import '../app/theme.dart';
import 'formatters.dart';

/// Valor em CU com a cor da moeda (negativo em vermelho de erro do esquema).
class CuText extends StatelessWidget {
  const CuText(this.value, {super.key, this.signed = false, this.style});

  final double value;
  final bool signed;
  final TextStyle? style;

  @override
  Widget build(BuildContext context) {
    final color = value < 0 ? Theme.of(context).colorScheme.error : AppTheme.coin;
    final base = style ?? Theme.of(context).textTheme.titleMedium;
    return Text(formatCu(value, signed: signed), style: base?.copyWith(color: color, fontWeight: FontWeight.w700));
  }
}
