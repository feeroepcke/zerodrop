import 'dart:convert';

import 'package:http/http.dart' as http;

class ApiException implements Exception {
  const ApiException(this.message, {this.statusCode});
  final String message;
  final int? statusCode;
  @override
  String toString() => message;
}

class ApiClient {
  ApiClient({http.Client? client, String? baseUrl})
    : _client = client ?? http.Client(),
      baseUrl =
          baseUrl ??
          const String.fromEnvironment(
            'API_BASE_URL',
            defaultValue: 'http://localhost:8080/api',
          );

  final http.Client _client;
  final String baseUrl;

  Future<dynamic> get(String path, [Map<String, String>? query]) async {
    final uri = Uri.parse('$baseUrl$path').replace(queryParameters: query);
    try {
      final response = await _client
          .get(uri)
          .timeout(const Duration(seconds: 20));
      return _decode(response);
    } catch (error) {
      if (error is ApiException) rethrow;
      throw ApiException('Não foi possível conectar à API em $baseUrl.');
    }
  }

  Future<dynamic> post(String path, Map<String, dynamic> body) async {
    final uri = Uri.parse('$baseUrl$path');
    try {
      final response = await _client
          .post(
            uri,
            headers: {'Content-Type': 'application/json'},
            body: jsonEncode(body),
          )
          .timeout(const Duration(seconds: 20));
      return _decode(response);
    } catch (error) {
      if (error is ApiException) rethrow;
      throw ApiException('Não foi possível conectar à API em $baseUrl.');
    }
  }

  dynamic _decode(http.Response response) {
    final body = response.body.isEmpty
        ? null
        : jsonDecode(utf8.decode(response.bodyBytes));
    if (response.statusCode >= 200 && response.statusCode < 300) return body;
    final message = body is Map<String, dynamic>
        ? (body['message']?.toString() ?? 'Erro ao consultar a API.')
        : 'Erro ao consultar a API.';
    throw ApiException(message, statusCode: response.statusCode);
  }
}
