import 'package:flutter/material.dart';

/// Material 3 (Mantis): cores por papéis semânticos a partir de uma semente
/// verde-petróleo; cards Medium 12dp, campos Extra Small 4dp.
abstract final class AppTheme {
  static const seed = Color(0xFF0F766E);
  static const coin = Color(0xFFB7791F);

  static ThemeData light() => _build(Brightness.light);

  static ThemeData dark() => _build(Brightness.dark);

  static ThemeData _build(Brightness brightness) {
    final scheme = ColorScheme.fromSeed(seedColor: seed, brightness: brightness);
    return ThemeData(
      useMaterial3: true,
      colorScheme: scheme,
      cardTheme: const CardThemeData(
        elevation: 1,
        margin: EdgeInsets.zero,
        shape: RoundedRectangleBorder(borderRadius: BorderRadius.all(Radius.circular(12))),
      ),
      inputDecorationTheme: const InputDecorationTheme(
        filled: true,
        border: OutlineInputBorder(borderRadius: BorderRadius.all(Radius.circular(4))),
      ),
      snackBarTheme: const SnackBarThemeData(behavior: SnackBarBehavior.floating),
    );
  }
}
