import 'package:intl/intl.dart';

final _cu = NumberFormat.decimalPatternDigits(locale: 'pt_BR', decimalDigits: 0);
final _cuDecimal = NumberFormat.decimalPatternDigits(locale: 'pt_BR', decimalDigits: 2);

/// "32 CU", "12,50 CU", "+32 CU" — CU não é dinheiro, sem símbolo de moeda.
String formatCu(double value, {bool signed = false}) {
  final isWhole = value == value.roundToDouble();
  final text = (isWhole ? _cu : _cuDecimal).format(value);
  return '${signed && value > 0 ? '+' : ''}$text CU';
}

String formatDateTime(DateTime value) => DateFormat("d MMM '·' HH:mm", 'pt_BR').format(value.toLocal());
