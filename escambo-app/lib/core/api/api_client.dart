import 'dart:async';
import 'dart:convert';

import 'package:http/http.dart' as http;

import 'api_exception.dart';

typedef TokenProvider = String? Function();

/// Cliente HTTP único: base URL, JSON, token Bearer e mensagens de erro amigáveis.
class ApiClient {
  ApiClient({required this.baseUrl, http.Client? httpClient}) : _http = httpClient ?? http.Client();

  static const _timeout = Duration(seconds: 15);
  static const networkErrorMessage = 'Não foi possível falar com o Escambo. Verifique sua conexão.';
  static const genericErrorMessage = 'Algo deu errado. Tente novamente.';

  final String baseUrl;
  final http.Client _http;
  TokenProvider? tokenProvider;

  Future<Object?> get(String path, {Map<String, String>? query}) => _send('GET', path, query: query);

  Future<Object?> post(String path, [Object? body]) => _send('POST', path, body: body ?? const <String, Object?>{});

  Future<Object?> put(String path, Object body) => _send('PUT', path, body: body);

  Future<Object?> _send(String method, String path, {Map<String, String>? query, Object? body}) async {
    final filteredQuery = {
      for (final entry in (query ?? const <String, String>{}).entries)
        if (entry.value.trim().isNotEmpty) entry.key: entry.value,
    };
    final uri = Uri.parse('$baseUrl$path').replace(queryParameters: filteredQuery.isEmpty ? null : filteredQuery);
    final token = tokenProvider?.call();
    final request = http.Request(method, uri)
      ..headers.addAll({
        'Accept': 'application/json',
        'Content-Type': 'application/json',
        if (token != null) 'Authorization': 'Bearer $token',
      });
    if (body != null) {
      request.body = jsonEncode(body);
    }

    final http.Response response;
    try {
      final streamed = await _http.send(request).timeout(_timeout);
      response = await http.Response.fromStream(streamed).timeout(_timeout);
    } on TimeoutException {
      throw const ApiException(0, networkErrorMessage);
    } on http.ClientException {
      throw const ApiException(0, networkErrorMessage);
    }

    final decoded = response.bodyBytes.isEmpty ? null : jsonDecode(utf8.decode(response.bodyBytes));
    if (response.statusCode >= 200 && response.statusCode < 300) {
      return decoded;
    }
    throw ApiException(response.statusCode, _messageFrom(decoded));
  }

  static String _messageFrom(Object? decoded) => switch (decoded) {
        {'message': final String message} => message,
        _ => genericErrorMessage,
      };
}
