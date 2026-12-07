import 'dart:async';

import 'package:flutter/material.dart';
import 'package:flutter_secure_storage/flutter_secure_storage.dart';
import 'package:http/http.dart' as http;
import 'dart:convert';

import 'package:millime/core/build_info.dart';
import 'package:millime/core/utils/navigator_service.dart';
import 'package:millime/routes/app_routes.dart';

/// Centralized service for managing authentication tokens
/// Provides global access to tokens with automatic refresh capabilities
class TokenService {
  static final TokenService _instance = TokenService._internal();

  factory TokenService() => _instance;

  TokenService._internal();

  late final FlutterSecureStorage _secureStorage = const FlutterSecureStorage();

  bool _initialized = false;
  Completer<bool>? _refreshCompleter;

  String? _accessToken;
  String? _refreshToken;
  DateTime? _tokenExpiry;

  static const String _accessTokenKey = 'access_token';
  static const String _refreshTokenKey = 'refresh_token';
  static const String _tokenExpiryKey = 'token_expiry';

  String get _authServer => backendServer;

  String? get currentAccessToken => _accessToken;
  String? get currentRefreshToken => _refreshToken;

  Future<void> init() async {
    if (_initialized) return;
    await _loadTokensFromStorage();
    _initialized = true;
  }

  /// Load tokens from secure storage
  Future<void> _loadTokensFromStorage() async {
    try {
      _accessToken = await _secureStorage.read(key: _accessTokenKey);
      _refreshToken = await _secureStorage.read(key: _refreshTokenKey);

      final expiryString = await _secureStorage.read(key: _tokenExpiryKey);
      if (expiryString != null) {
        _tokenExpiry = DateTime.tryParse(expiryString);
      }
    } catch (e) {
      debugPrint('Error loading tokens from secure storage: $e');
    }
  }

  /// Save tokens to secure storage
  Future<void> _saveTokensToStorage() async {
    try {
      if (_accessToken != null) {
        await _secureStorage.write(key: _accessTokenKey, value: _accessToken!);
      }
      if (_refreshToken != null) {
        await _secureStorage.write(
          key: _refreshTokenKey,
          value: _refreshToken!,
        );
      }
      if (_tokenExpiry != null) {
        await _secureStorage.write(
          key: _tokenExpiryKey,
          value: _tokenExpiry!.toIso8601String(),
        );
      }
    } catch (e) {
      debugPrint('Error saving tokens to secure storage: $e');
    }
  }

  /// Clear tokens from secure storage
  Future<void> _clearTokensFromStorage() async {
    try {
      await _secureStorage.delete(key: _accessTokenKey);
      await _secureStorage.delete(key: _refreshTokenKey);
      await _secureStorage.delete(key: _tokenExpiryKey);
    } catch (e) {
      debugPrint('Error clearing tokens from secure storage: $e');
    }
  }

  /// Initialize with tokens from successful authentication
  ///
  /// Parameters:
  /// - accessToken: The access token from authentication
  /// - refreshToken: The refresh token from authentication
  /// - expiresIn: Token expiry duration in seconds
  Future<void> initialize(
    String accessToken,
    String refreshToken,
    int expiresIn,
  ) async {
    await init();

    _accessToken = accessToken;
    _refreshToken = refreshToken;
    _tokenExpiry = DateTime.now().add(Duration(seconds: expiresIn));

    await _saveTokensToStorage();
  }

  /// Clear all tokens (used during logout)
  Future<void> clear() async {
    await init();

    _accessToken = null;
    _refreshToken = null;
    _tokenExpiry = null;

    await _clearTokensFromStorage();
  }

  /// Get current access token with automatic refresh if needed
  ///
  /// Returns: Current valid access token or null if not authenticated
  Future<String?> getAccessToken() async {
    await init();

    if (_accessToken == null) {
      return null;
    }

    if (_shouldRefreshToken()) {
      final success = await refreshToken();
      if (!success) {
        return null;
      }
    }

    return _accessToken;
  }

  /// Check if token should be refreshed
  ///
  /// Returns: true if token is expired or about to expire
  bool _shouldRefreshToken() {
    if (_tokenExpiry == null) {
      return true;
    }

    // Refresh 5 minutes before expiry to ensure continuous authentication
    final buffer = const Duration(minutes: 5);
    return DateTime.now().isAfter(_tokenExpiry!.subtract(buffer));
  }

  /// Refresh the access token using the refresh token
  ///
  /// Returns: true if refresh was successful, false otherwise
  Future<bool> refreshToken() async {
    await init();

    if (_refreshCompleter != null) {
      return _refreshCompleter!.future;
    }

    final completer = Completer<bool>();
    _refreshCompleter = completer;

    try {
      if (_refreshToken == null || _refreshToken!.isEmpty) {
        debugPrint('No refresh token available - clearing session');
        await clear();
        if (!completer.isCompleted) completer.complete(false);
        return false;
      }

      final tokenEndpoint =
          'http://$_authServer${BackendServerConstants.authPort}/realms/millime/protocol/openid-connect/token';

      debugPrint(
        'Attempting token refresh. Refresh token tail: '
        '${_refreshToken!.substring(_refreshToken!.length - 6)}',
      );

      final response = await http.post(
        Uri.parse(tokenEndpoint),
        headers: {
          'Content-Type': 'application/x-www-form-urlencoded',
          'Accept': 'application/json',
        },
        body: {
          'client_id': 'flutter-client',
          'grant_type': 'refresh_token',
          'refresh_token': _refreshToken!,
        },
      );

      if (response.statusCode != 200) {
        debugPrint(
          'Token refresh failed: ${response.statusCode} - ${response.body}',
        );
        await clear();
        if (!completer.isCompleted) completer.complete(false);
        return false;
      }

      final tokenData = jsonDecode(response.body);

      _accessToken = tokenData['access_token'];
      _refreshToken = tokenData['refresh_token'] ?? _refreshToken;
      _tokenExpiry = DateTime.now().add(
        Duration(seconds: tokenData['expires_in'] ?? 3600),
      );

      await _saveTokensToStorage();

      debugPrint(
        'Token refresh successful. New refresh token tail: '
        '${_refreshToken != null && _refreshToken!.length >= 6 ? _refreshToken!.substring(_refreshToken!.length - 6) : _refreshToken}',
      );

      if (!completer.isCompleted) completer.complete(true);
      return true;
    } catch (e) {
      debugPrint('Token refresh error: $e');
      await clear();
      if (!completer.isCompleted) completer.complete(false);
      return false;
    } finally {
      _refreshCompleter = null;
    }
  }

  /// Check if user is currently authenticated
  ///
  /// Returns: true if authenticated with valid tokens
  bool get isAuthenticated {
    return _accessToken != null && !_isTokenExpired();
  }

  /// Check if the current token is expired
  ///
  /// Returns: true if token is expired
  bool _isTokenExpired() {
    if (_tokenExpiry == null) {
      return true;
    }
    return DateTime.now().isAfter(_tokenExpiry!);
  }

  Future<bool> validateToken() async {
    await init();

    if (_accessToken == null) return false;
    return !_isTokenExpired();
  }

  Future<Map<String, dynamic>?> getTokenInfo() async {
    await init();

    if (_tokenExpiry == null) {
      return null;
    }

    final now = DateTime.now();
    final timeRemaining = _tokenExpiry!.difference(now);

    return {
      'expiresAt': _tokenExpiry!.toIso8601String(),
      'timeRemaining': timeRemaining.inSeconds,
      'isExpired': timeRemaining.isNegative,
      'shouldRefresh': _shouldRefreshToken(),
    };
  }
}
