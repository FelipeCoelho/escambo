import 'dart:convert';

import 'package:flutter_test/flutter_test.dart';
import 'package:http/http.dart' as http;
import 'package:http/testing.dart';
import 'package:escambo_app/core/api/api_client.dart';
import 'package:escambo_app/core/api/api_exception.dart';
import 'package:escambo_app/core/session/session_controller.dart';

const _session = {
  'accessToken': 'jwt',
  'tokenType': 'Bearer',
  'expiresIn': 3600,
  'member': {'id': 'm1', 'name': 'Maria', 'neighborhood': 'Centro', 'skills': <String>[], 'role': 'MEMBER'},
};

http.Response _json(Object body, int status) =>
    http.Response.bytes(utf8.encode(jsonEncode(body)), status, headers: {'content-type': 'application/json'});

void main() {
  test('login exposes the token to the API client and expires', () async {
    var now = DateTime(2026, 12, 5, 12);
    final api = ApiClient(baseUrl: 'http://api.test/api/v1', httpClient: MockClient((_) async => _json(_session, 200)));
    final session = SessionController(api, clock: () => now);

    await session.login('maria@escambo.local', 'Troca2026demo');
    expect(session.member?.name, 'Maria');
    expect(api.tokenProvider?.call(), 'jwt');

    now = now.add(const Duration(hours: 2));
    expect(session.isAuthenticated, isFalse);
  });

  test('API errors keep the server message', () async {
    final api = ApiClient(
      baseUrl: 'http://api.test/api/v1',
      httpClient: MockClient((_) async => _json({'message': 'Saldo insuficiente'}, 422)),
    );

    expect(
      () => api.post('/trades', {'offerId': 'x'}),
      throwsA(isA<ApiException>().having((error) => error.message, 'message', 'Saldo insuficiente')),
    );
  });
}
