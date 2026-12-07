import 'package:shared_preferences/shared_preferences.dart';

/// Local storage for notifications using shared preferences only.
/// Keeps track of unread count for notification badge.
/// Notifications themselves are fetched from the backend API.
class NotificationStorage {
  static const String _unreadCountKey = 'unread_count';

  static NotificationStorage? _instance;
  SharedPreferences? _prefs;

  NotificationStorage._();

  factory NotificationStorage() {
    return _instance ??= NotificationStorage._();
  }

  /// Initialize storage (call once at app start)
  Future<void> init() async {
    _prefs = await SharedPreferences.getInstance();
  }

  /// Get unread count.
  Future<int> getUnreadCount() async {
    if (_prefs == null) await init();
    return _prefs!.getInt(_unreadCountKey) ?? 0;
  }

  /// Update unread count directly.
  Future<void> setUnreadCount(int count) async {
    if (_prefs == null) await init();
    await _prefs!.setInt(_unreadCountKey, count);
  }

  /// Mark notification as read - updates unread count.
  Future<void> markAsRead(String id) async {
    final currentCount = await getUnreadCount();
    if (currentCount > 0) {
      await setUnreadCount(currentCount - 1);
    }
  }

  /// Mark all as read - sets unread count to 0.
  Future<void> markAllAsRead() async {
    await setUnreadCount(0);
  }

  /// Clear storage (logout).
  Future<void> clear() async {
    if (_prefs != null) {
      await _prefs!.remove(_unreadCountKey);
    }
    _instance = null;
  }
}
