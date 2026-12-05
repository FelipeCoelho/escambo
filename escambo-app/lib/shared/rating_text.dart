import 'package:flutter/material.dart';

class RatingText extends StatelessWidget {
  const RatingText({super.key, required this.average, required this.count});

  final double average;
  final int count;

  @override
  Widget build(BuildContext context) {
    final style = Theme.of(context).textTheme.labelMedium;
    if (count == 0) {
      return Text('Sem avaliações', style: style);
    }
    return Text('★ ${average.toStringAsFixed(1).replaceAll('.', ',')} ($count)', style: style);
  }
}
