import 'package:flutter/material.dart';
import 'package:intl/date_symbol_data_local.dart';
import 'package:provider/provider.dart';

import 'app/app.dart';
import 'core/api/api_client.dart';
import 'core/config.dart';
import 'core/repositories/catalog_repository.dart';
import 'core/repositories/trade_repository.dart';
import 'core/repositories/wallet_repository.dart';
import 'core/session/session_controller.dart';

Future<void> main() async {
  WidgetsFlutterBinding.ensureInitialized();
  await initializeDateFormatting('pt_BR');

  final api = ApiClient(baseUrl: AppConfig.apiBaseUrl);
  final session = SessionController(api);

  runApp(
    MultiProvider(
      providers: [
        ChangeNotifierProvider.value(value: session),
        Provider(create: (_) => CatalogRepository(api)),
        Provider(create: (_) => WalletRepository(api)),
        Provider(create: (_) => TradeRepository(api)),
      ],
      child: EscamboApp(session: session),
    ),
  );
}
