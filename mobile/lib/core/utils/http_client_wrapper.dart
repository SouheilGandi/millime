import 'dart:async';
import 'dart:convert';
import 'dart:io';
import 'package:flutter/material.dart';
import 'package:http/http.dart' as http;
import 'package:millime/core/build_info.dart';
import 'package:millime/core/services/token_service.dart';

/// HTTP Client Wrapper with comprehensive token refresh logic
class HttpClientWrapper {
  // static const String _tokenKey = 'auth_token';
  // static const String _refreshTokenKey = 'refresh_token';
  // static const String _tokenExpiryKey = 'token_expiry';
  // static const int _refreshBufferMinutes =
  //     5; // Refresh token 5 minutes before expiry

  final http.Client _client;
  final TokenService _tokenService = TokenService();

  /// Get backend server - always reads from global to support runtime updates
  String get _backendServer => backendServer;
  String? _realm;

  // Token refresh management
  // bool _isRefreshing = false;
  // final List<Completer<bool>> _refreshCompleters = [];

  // Cached token values for synchronous access
  // String? _cachedAccessToken;
  // String? _cachedRefreshToken;
  // DateTime? _cachedTokenExpiry;

  HttpClientWrapper({http.Client? client}) : _client = client ?? http.Client();

  /// Initialize with backend server and realm
  /// Now just sets the realm, backend server is read from global
  void setBackendServer(String backendServer, {String realm = 'millime'}) {
    _realm = realm;
  }

  String? get accessToken => _tokenService.currentAccessToken;
  String? get refreshToken => _tokenService.currentRefreshToken;

  bool get isAuthenticated => _tokenService.isAuthenticated;
  Future<String?> get validAccessToken async {
    return await _tokenService.getAccessToken();
  }

  /// Update tokens after successful login
  // void updateTokens(
  //   String accessToken,
  //   String refreshToken, {
  //   int expiresIn = 3600,
  // }) {
  //   final expiry = DateTime.now().add(Duration(seconds: expiresIn));
  //   _cachedAccessToken = accessToken;
  //   _cachedRefreshToken = refreshToken;
  //   _cachedTokenExpiry = expiry;
  //   _saveToken(accessToken, refreshToken, expiry);

  //   // Also update TokenService
  //   _tokenService.initialize(accessToken, refreshToken, expiresIn);
  // }

  /// Clear all stored tokens
  void clearTokens() {
    _tokenService.clear();
  }

  /// Get current access token (cached)

  /// Get SSO URL for authentication
  String getSSOUrl() {
    return "http://$_backendServer:8080/realms/$_realm";
  }

  /// Get backend server URL
  String getBackendUrl() {
    return "http://$_backendServer${BackendServerConstants.developmentPort}";
  }

  /// Get backend server URL
  String getBackend() {
    return "http://$_backendServer";
  }

  /// Manually refresh tokens
  Future<bool> refreshTokens() async {
    // Use TokenService for token refresh
    return await _tokenService.refreshToken();
  }

  /// Complete all pending refresh completers
  // void _completeAllCompleters(bool result) {
  //   for (final completer in _refreshCompleters) {
  //     if (!completer.isCompleted) {
  //       completer.complete(result);
  //     }
  //   }
  //   _refreshCompleters.clear();
  // }

  /// POST request with automatic token refresh
  Future<http.Response> postUrl(
    String url, {
    Map<String, String>? headers,
    Map<String, dynamic>? body,
    bool requiresAuth = true,
    bool useFormUrlEncoded = false,
  }) async {
    try {
      Map<String, String> requestHeaders = headers ?? {};

      // Add authentication if required
      if (requiresAuth) {
        debugPrint(
          'DEBUG: postUrl() - requiresAuth is true, fetching valid access token',
        );
        final token = await validAccessToken;
        debugPrint('DEBUG: postUrl() - validAccessToken returned: $token');

        if (token != null) {
          requestHeaders['Authorization'] = 'Bearer $token';
        }
      }

      // Only set default Content-Type if not already specified
      // Check case-insensitively for content-type
      bool hasContentType = requestHeaders.keys.any(
        (key) => key.toLowerCase() == 'content-type',
      );

      debugPrint('DEBUG: hasContentType = $hasContentType');
      debugPrint(
        'DEBUG: requestHeaders.keys = ${requestHeaders.keys.toList()}',
      );
      debugPrint('DEBUG: requestHeaders = $requestHeaders');

      if (!hasContentType) {
        if (useFormUrlEncoded) {
          requestHeaders['Content-Type'] = 'application/x-www-form-urlencoded';
          debugPrint(
            'DEBUG: Added default Content-Type: application/x-www-form-urlencoded',
          );
        } else {
          requestHeaders['Content-Type'] = 'application/json';
          debugPrint('DEBUG: Added default Content-Type: application/json');
        }
      } else {
        debugPrint('DEBUG: Content-Type already exists, preserving original');
      }

      // Only set default Accept if not already specified
      if (!requestHeaders.containsKey('Accept')) {
        requestHeaders['Accept'] = 'application/json';
      }

      // Handle body encoding based on content type (case-insensitive check)
      String? actualContentType;
      try {
        actualContentType = requestHeaders.keys.firstWhere(
          (key) => key.toLowerCase() == 'content-type',
        );
      } catch (e) {
        // No content-type header found
        actualContentType = null;
      }

      debugPrint('DEBUG: actualContentType = $actualContentType');
      if (actualContentType != null) {
        debugPrint(
          'DEBUG: Content-Type value = ${requestHeaders[actualContentType]}',
        );
      }

      dynamic encodedBody;
      if (actualContentType != null &&
          requestHeaders[actualContentType]!.toLowerCase() ==
              'application/x-www-form-urlencoded') {
        // For form-urlencoded, use the map directly (http package handles this)
        encodedBody = body;
        debugPrint('DEBUG: Using form-urlencoded encoding');
      } else {
        // For JSON, encode the body
        encodedBody = body != null ? jsonEncode(body) : null;
        debugPrint('DEBUG: Using JSON encoding');
      }

      final response = await _client.post(
        Uri.parse(url),
        headers: requestHeaders,
        body: encodedBody,
      );

      debugPrint('DEBUG: Final request headers: $requestHeaders');
      debugPrint('DEBUG: Final request body type: ${encodedBody.runtimeType}');

      // Handle 401 response - attempt token refresh
      if (response.statusCode == 401 && requiresAuth) {
        final refreshSuccess = await refreshTokens();
        if (refreshSuccess) {
          // Retry original request with new token
          final newToken = await validAccessToken;
          if (newToken != null) {
            requestHeaders['Authorization'] = 'Bearer $newToken';

            // Handle body encoding for retry (case-insensitive check)
            String? actualContentType = requestHeaders.keys.firstWhere(
              (key) => key.toLowerCase() == 'content-type',
            );

            dynamic encodedBody;
            if (actualContentType != null &&
                requestHeaders[actualContentType]!.toLowerCase() ==
                    'application/x-www-form-urlencoded') {
              encodedBody = body;
            } else {
              encodedBody = body != null ? jsonEncode(body) : null;
            }

            return await _client.post(
              Uri.parse(url),
              headers: requestHeaders,
              body: encodedBody,
            );
          }
        } else {
          // Refresh failed - user needs to login again
          throw AuthException(
            "TOKEN_REFRESH_FAILED",
            "Session expirée, veuillez vous reconnecter",
          );
        }
      }

      return response;
    } catch (e) {
      if (e is AuthException) rethrow;
      throw Exception('POST request failed: $e');
    }
  }

  /// GET request with automatic token refresh
  Future<http.Response> getUrl(
    String url, {
    Map<String, String>? headers,
    bool requiresAuth = true,
  }) async {
    try {
      Map<String, String> requestHeaders = headers ?? {};

      // Add authentication if required
      if (requiresAuth) {
        final token = await validAccessToken;
        if (token != null) {
          requestHeaders['Authorization'] = 'Bearer $token';
        }
      }

      requestHeaders.putIfAbsent('Content-Type', () => 'application/json');
      requestHeaders.putIfAbsent('Accept', () => 'application/json');

      final response = await _client.get(
        Uri.parse(url),
        headers: requestHeaders,
      );

      // Handle 401 response - attempt token refresh
      if (response.statusCode == 401 && requiresAuth) {
        final refreshSuccess = await refreshTokens();
        if (refreshSuccess) {
          // Retry original request with new token
          final newToken = await validAccessToken;
          if (newToken != null) {
            requestHeaders['Authorization'] = 'Bearer $newToken';
            return await _client.get(Uri.parse(url), headers: requestHeaders);
          }
        } else {
          // Refresh failed - user needs to login again
          throw AuthException(
            "TOKEN_REFRESH_FAILED",
            "Session expirée, veuillez vous reconnecter",
          );
        }
      }

      return response;
    } catch (e) {
      if (e is AuthException) rethrow;
      throw Exception('GET request failed: $e');
    }
  }

  /// PUT request with automatic token refresh
  Future<http.Response> putUrl(
    String url, {
    Map<String, String>? headers,
    Map<String, dynamic>? body,
    bool requiresAuth = true,
  }) async {
    try {
      Map<String, String> requestHeaders = headers ?? {};

      // Add authentication if required
      if (requiresAuth) {
        final token = await validAccessToken;
        if (token != null) {
          requestHeaders['Authorization'] = 'Bearer $token';
        }
      }

      // Only set default Content-Type if not already specified
      if (!requestHeaders.containsKey('Content-Type')) {
        requestHeaders['Content-Type'] = 'application/json';
      }

      // Only set default Accept if not already specified
      if (!requestHeaders.containsKey('Accept')) {
        requestHeaders['Accept'] = 'application/json';
      }

      final response = await _client.put(
        Uri.parse(url),
        headers: requestHeaders,
        body: body != null ? jsonEncode(body) : null,
      );

      // Handle 401 response - attempt token refresh
      if (response.statusCode == 401 && requiresAuth) {
        final refreshSuccess = await refreshTokens();
        if (refreshSuccess) {
          // Retry original request with new token
          final newToken = await validAccessToken;
          if (newToken != null) {
            requestHeaders['Authorization'] = 'Bearer $newToken';
            return await _client.put(
              Uri.parse(url),
              headers: requestHeaders,
              body: body != null ? jsonEncode(body) : null,
            );
          }
        } else {
          // Refresh failed - user needs to login again
          throw AuthException(
            "TOKEN_REFRESH_FAILED",
            "Session expirée, veuillez vous reconnecter",
          );
        }
      }

      return response;
    } catch (e) {
      if (e is AuthException) rethrow;
      throw Exception('PUT request failed: $e');
    }
  }

  /// PATCH request with automatic token refresh
  Future<http.Response> patchUrl(
    String url, {
    Map<String, String>? headers,
    Map<String, dynamic>? body,
    bool requiresAuth = true,
  }) async {
    try {
      Map<String, String> requestHeaders = headers ?? {};

      // Add authentication if required
      if (requiresAuth) {
        final token = await validAccessToken;
        if (token != null) {
          requestHeaders['Authorization'] = 'Bearer $token';
        }
      }

      // Only set default Content-Type if not already specified
      if (!requestHeaders.containsKey('Content-Type')) {
        requestHeaders['Content-Type'] = 'application/json';
      }

      // Only set default Accept if not already specified
      if (!requestHeaders.containsKey('Accept')) {
        requestHeaders['Accept'] = 'application/json';
      }

      final response = await _client.patch(
        Uri.parse(url),
        headers: requestHeaders,
        body: body != null ? jsonEncode(body) : null,
      );

      // Handle 401 response - attempt token refresh
      if (response.statusCode == 401 && requiresAuth) {
        final refreshSuccess = await refreshTokens();
        if (refreshSuccess) {
          // Retry original request with new token
          final newToken = await validAccessToken;
          if (newToken != null) {
            requestHeaders['Authorization'] = 'Bearer $newToken';
            return await _client.patch(
              Uri.parse(url),
              headers: requestHeaders,
              body: body != null ? jsonEncode(body) : null,
            );
          }
        } else {
          // Refresh failed - user needs to login again
          throw AuthException(
            "TOKEN_REFRESH_FAILED",
            "Session expirée, veuillez vous reconnecter",
          );
        }
      }

      return response;
    } catch (e) {
      if (e is AuthException) rethrow;
      throw Exception('PATCH request failed: $e');
    }
  }

  /// DELETE request with automatic token refresh
  Future<http.Response> deleteUrl(
    String url, {
    Map<String, String>? headers,
    bool requiresAuth = true,
  }) async {
    try {
      Map<String, String> requestHeaders = headers ?? {};

      // Add authentication if required
      if (requiresAuth) {
        final token = await validAccessToken;
        if (token != null) {
          requestHeaders['Authorization'] = 'Bearer $token';
        }
      }

      // Only set default Content-Type if not already specified
      if (!requestHeaders.containsKey('Content-Type')) {
        requestHeaders['Content-Type'] = 'application/json';
      }

      // Only set default Accept if not already specified
      if (!requestHeaders.containsKey('Accept')) {
        requestHeaders['Accept'] = 'application/json';
      }

      final response = await _client.delete(
        Uri.parse(url),
        headers: requestHeaders,
      );

      // Handle 401 response - attempt token refresh
      if (response.statusCode == 401 && requiresAuth) {
        final refreshSuccess = await refreshTokens();
        if (refreshSuccess) {
          // Retry original request with new token
          final newToken = await validAccessToken;
          if (newToken != null) {
            requestHeaders['Authorization'] = 'Bearer $newToken';
            return await _client.delete(
              Uri.parse(url),
              headers: requestHeaders,
            );
          }
        } else {
          // Refresh failed - user needs to login again
          throw AuthException(
            "TOKEN_REFRESH_FAILED",
            "Session expirée, veuillez vous reconnecter",
          );
        }
      }

      return response;
    } catch (e) {
      if (e is AuthException) rethrow;
      throw Exception('DELETE request failed: $e');
    }
  }

  /// Validate current token
  Future<bool> validateToken() async {
    return await _tokenService.validateToken();
  }

  /// Get token expiry information
  Future<Map<String, dynamic>?> getTokenInfo() async {
    return await _tokenService.getTokenInfo();
  }

  /// Check if token should be refreshed (within buffer time) - cached version
  // bool _shouldRefreshTokenCached() {
  //   if (_cachedTokenExpiry == null) return true;

  //   final bufferDuration = Duration(minutes: _refreshBufferMinutes);
  //   return DateTime.now().isAfter(_cachedTokenExpiry!.subtract(bufferDuration));
  // }

  /// Check if token is expired - cached version
  // bool _isTokenExpiredCached() {
  //   if (_cachedTokenExpiry == null) return true;
  //   return DateTime.now().isAfter(_cachedTokenExpiry!);
  // }

  // /// Load tokens from storage
  // Future<void> _loadTokensFromStorage() async {
  //   final prefs = await SharedPreferences.getInstance();
  //   _cachedAccessToken = prefs.getString(_tokenKey);
  //   _cachedRefreshToken = prefs.getString(_refreshTokenKey);

  //   final expiryString = prefs.getString(_tokenExpiryKey);
  //   if (expiryString != null) {
  //     try {
  //       _cachedTokenExpiry = DateTime.parse(expiryString);
  //     } catch (e) {
  //       _cachedTokenExpiry = null;
  //     }
  //   }
  // }

  /// Dispose resources
  void dispose() {
    _client.close();
    // _completeAllCompleters(false);
    // _refreshCompleters.clear();
  }

  // Private methods for token management

  // Future<void> _saveToken(
  //   String token,
  //   String refreshToken,
  //   DateTime expiry,
  // ) async {
  //   final prefs = await SharedPreferences.getInstance();
  //   await prefs.setString(_tokenKey, token);
  //   await prefs.setString(_refreshTokenKey, refreshToken);
  //   await prefs.setString(_tokenExpiryKey, expiry.toIso8601String());
  // }

  // Future<void> _clearTokens() async {
  //   final prefs = await SharedPreferences.getInstance();
  //   await prefs.remove(_tokenKey);
  //   await prefs.remove(_refreshTokenKey);
  //   await prefs.remove(_tokenExpiryKey);
  // }

  // Future<bool> _isTokenExpired() async {
  //   if (_cachedTokenExpiry == null) {
  //     await _loadTokensFromStorage();
  //   }
  //   if (_cachedTokenExpiry == null) return true;
  //   return DateTime.now().isAfter(_cachedTokenExpiry!);
  // }
}

/// Custom exception for authentication errors
class AuthException implements Exception {
  final String code;
  final String message;

  AuthException(this.code, this.message);

  @override
  String toString() => 'AuthException($code): $message';
}
