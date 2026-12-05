import 'package:flutter/foundation.dart';

import '../api/api_client.dart';
import '../api/models.dart';

/// Sessão em memória (some ao fechar o app); notifica o roteador.
class SessionController extends ChangeNotifier {
  SessionController(this._api, {DateTime Function()? clock}) : _clock = clock ?? DateTime.now {
    _api.tokenProvider = () => _validSession?.accessToken;
  }

  final ApiClient _api;
  final DateTime Function() _clock;
  Session? _session;

  Session? get _validSession => (_session?.isValidAt(_clock()) ?? false) ? _session : null;

  bool get isAuthenticated => _validSession != null;

  Member? get member => _validSession?.member;

  Future<void> login(String email, String password) async {
    _start(await _api.post('/auth/login', {'email': email, 'password': password}));
  }

  Future<void> register({
    required String email,
    required String password,
    required String name,
    required String neighborhood,
    required List<String> skills,
  }) async {
    _start(await _api.post('/auth/register', {
      'email': email,
      'password': password,
      'name': name,
      'phone': null,
      'neighborhood': neighborhood,
      'skills': skills,
    }));
  }

  void logout() {
    _session = null;
    notifyListeners();
  }

  void _start(Object? json) {
    _session = Session.fromJson(json! as Map<String, Object?>, _clock());
    notifyListeners();
  }
}
