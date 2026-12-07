import 'dart:convert';
import 'package:crypto/crypto.dart';

/// Generates GDPR-compliant opaque topic IDs for MQTT notifications.
/// This prevents phone numbers from appearing in broker logs.
class SecureTopicGenerator {
  /// Salt for hashing - should be stored securely in production
  /// Consider using Firebase Remote Config or secure storage
  static const String _salt = 'MILLIME_SECRET_SALT_2026';

  /// Generates an opaque, GDPR-compliant topic for a user.
  ///
  /// Uses SHA-256 hash with salt to create an opaque identifier.
  /// The resulting topic is 12 characters, e.g., "abc123def456"
  ///
  /// Example:
  /// ```dart
  /// final topic = SecureTopicGenerator.getUserTopic('21612345678');
  /// // Returns: notif/user/abc123def456
  /// ```
  static String getUserTopic(String userTel) {
    final input = 'user:$userTel:$_salt';
    final hash = sha256.convert(utf8.encode(input));
    
    // Return only first 12 chars for readability
    final topicHash = hash.toString().substring(0, 12);
    
    return 'notif/user/$topicHash';
  }

  /// Generates a full topic with prefix.
  static String getFullTopic(String userTel) {
    return getUserTopic(userTel);
  }

  /// Validates if a topic matches the expected format.
  static bool isValidTopic(String topic) {
    final pattern = RegExp(r'^notif/user/[a-f0-9]{12}$');
    return pattern.hasMatch(topic);
  }

  /// Extracts the hash portion from a topic.
  static String? extractHash(String topic) {
    if (!topic.startsWith('notif/user/')) return null;
    return topic.replaceFirst('notif/user/', '');
  }
}
