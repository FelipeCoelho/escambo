/// Configuração por `--dart-define` (sem segredos no binário).
///
/// - Web (CORS liberado para a porta 5200): `flutter run -d chrome --web-port 5200`
/// - Emulador Android: `flutter run --dart-define=API_BASE_URL=http://10.0.2.2:8080/api/v1`
abstract final class AppConfig {
  static const apiBaseUrl = String.fromEnvironment('API_BASE_URL', defaultValue: 'http://localhost:8080/api/v1');
}
