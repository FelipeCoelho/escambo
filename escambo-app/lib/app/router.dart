import 'package:go_router/go_router.dart';

import '../core/session/session_controller.dart';
import '../features/auth/login_screen.dart';
import '../features/auth/register_screen.dart';
import '../features/offer/offer_screen.dart';
import '../features/profile/profile_screen.dart';
import '../features/showcase/showcase_screen.dart';
import '../features/trades/trade_screen.dart';
import '../features/trades/trades_screen.dart';
import '../features/wallet/wallet_screen.dart';
import 'app_shell.dart';

const _protectedPrefixes = ['/carteira', '/trocas', '/perfil'];

GoRouter buildRouter(SessionController session) {
  return GoRouter(
    initialLocation: '/',
    refreshListenable: session,
    redirect: (context, state) {
      final isProtected = _protectedPrefixes.any(state.matchedLocation.startsWith);
      return isProtected && !session.isAuthenticated
          ? '/entrar?from=${Uri.encodeComponent(state.uri.toString())}'
          : null;
    },
    routes: [
      StatefulShellRoute.indexedStack(
        builder: (context, state, navigationShell) => AppShell(navigationShell: navigationShell),
        branches: [
          StatefulShellBranch(routes: [GoRoute(path: '/', builder: (context, state) => const ShowcaseScreen())]),
          StatefulShellBranch(routes: [GoRoute(path: '/carteira', builder: (context, state) => const WalletScreen())]),
          StatefulShellBranch(routes: [
            GoRoute(
              path: '/trocas',
              builder: (context, state) => const TradesScreen(),
              routes: [
                GoRoute(path: ':id', builder: (context, state) => TradeScreen(tradeId: state.pathParameters['id']!)),
              ],
            ),
          ]),
          StatefulShellBranch(routes: [GoRoute(path: '/perfil', builder: (context, state) => const ProfileScreen())]),
        ],
      ),
      GoRoute(path: '/ofertas/:id', builder: (context, state) => OfferScreen(offerId: state.pathParameters['id']!)),
      GoRoute(path: '/entrar', builder: (context, state) => LoginScreen(from: state.uri.queryParameters['from'])),
      GoRoute(path: '/cadastro', builder: (context, state) => const RegisterScreen()),
    ],
  );
}
