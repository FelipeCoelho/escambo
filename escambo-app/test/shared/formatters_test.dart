import 'package:flutter_test/flutter_test.dart';
import 'package:intl/date_symbol_data_local.dart';
import 'package:escambo_app/shared/formatters.dart';

void main() {
  setUpAll(() => initializeDateFormatting('pt_BR'));

  test('formats Coin Unidos without currency symbol', () {
    expect(formatCu(32), '32 CU');
    expect(formatCu(12.5), '12,50 CU');
    expect(formatCu(32, signed: true), '+32 CU');
    expect(formatCu(-15, signed: true), '-15 CU');
  });
}
