class ApiException implements Exception {
  const ApiException(this.statusCode, this.message);

  /// 0 = falha de rede/CORS, sem resposta do servidor.
  final int statusCode;
  final String message;

  @override
  String toString() => 'ApiException($statusCode): $message';
}
