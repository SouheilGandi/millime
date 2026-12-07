// lib/core/build_info.dart
// This file contains build-time configuration values for the Millime app
// The backendServer variable is now dynamically configured via BackendServerProvider
// for environment-specific URLs and runtime configuration changes

import 'package:flutter/material.dart';
import 'package:provider/provider.dart';
import '../providers/backend_server_provider.dart';

// Compile-time constants (these are set at build time and cannot be changed at runtime)
const String compilationDate = '2025-11-03';

const String version = '1.0.10';

// Environment-specific backend server URLs (compile-time defaults)
// These values are used as fallback when no runtime configuration is available

//authPort    8080
//apiPort     8081
//fllgPort    5000
//notifsPort  8083

String notifsPort = '8083';
String fllgsPort = '5000';
String apiPort = '8081';
String authPort = '8080';

const String _kDefaultDevelopmentUrl =
    "api.milleme.tech"; //'10.0.2.2'; //10.0.2.2 //localhost //api.milleme.tech

String backendfllg = '$_kDefaultDevelopmentUrl:$fllgsPort';

String notifsUrl = '$_kDefaultDevelopmentUrl:$notifsPort';

/// Backend server configuration constants class
/// Compile-time constants for URLs and ports (fallback when runtime config is unavailable)
class BackendServerConstants {
  /// Development environment configuration
  static const String developmentUrl = _kDefaultDevelopmentUrl;
  static const String developmentPort = ':8081';
  static const String authPort = ':8080';
  static const bool developmentUseHttps = false;

  /// Production environment configuration
  static const int productionPort = 443;
  static const bool productionUseHttps = true;

  /// Get the default URL for a given environment
  static String getDefaultUrlForEnvironment(BackendEnvironment environment) {
    switch (environment) {
      case BackendEnvironment.development1:
        return developmentUrl;
      case BackendEnvironment.development2:
        return developmentUrl;
      case BackendEnvironment.staging:
        return 'stagingUrl';
      case BackendEnvironment.production:
        return 'productionUrl';
    }
  }
}

/// Global backend server URL variable for backward compatibility
/// This is initialized with the compile-time default value
/// To use the runtime-configured value, access via BackendServerProvider
String backendServer = _kDefaultDevelopmentUrl;

/// Update the global backendServer variable (for backward compatibility)
/// Prefer using BackendServerProvider.setBackendServer() for new code
void updateBackendServer(String newUrl) {
  backendServer = newUrl;

  // Also update related URLs that depend on the backend server
  backendfllg = '$newUrl:$fllgsPort';
  notifsUrl = '$newUrl:$notifsPort';

  debugPrint('Backend server URL updated to: $newUrl');
  debugPrint('Backend FLGG URL updated to: $backendfllg');
  debugPrint('Notifications URL updated to: $notifsUrl');
}
