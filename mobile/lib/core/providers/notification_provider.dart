import 'package:flutter/foundation.dart';
import 'package:mqtt_client/mqtt_client.dart';
import 'package:millime/core/services/notification_storage.dart';
import 'package:millime/core/repositories/notification_repository.dart';
import 'package:millime/models/notif.dart' as models;

enum ConnectionState { disconnected, connecting, connected, error }

class NotificationProvider with ChangeNotifier {
  final NotificationRepository _repository;
  final NotificationStorage _storage;

  List<models.Notif> _notifications = [];
  int _unreadCount = 0;
  bool _isConnected = false;
  bool _isLoading = false;

  // Connection state
  ConnectionState _connectionState = ConnectionState.disconnected;

  // Callbacks for dashboard updates
  Function(double newBalance)? onBalanceUpdate;
  Function(models.TransactionData transaction)? onTransactionReceived;

  NotificationProvider(this._repository, this._storage) {
    _initialize();
  }

  /// Initialize storage and load initial state.
  Future<void> _initialize() async {
    await _storage.init();
    await _loadInitialState();
    _listenToConnectionState();
  }

  Future<void> _loadInitialState() async {
    // Start with 0 unread count - will be updated after API refresh
    _unreadCount = 0;
    notifyListeners();
  }

  /// Listen to real-time notifications.
  void _listenToConnectionState() {
    _repository.connectionState.listen((state) {
      _connectionState = _mapMqttState(state);
      _isConnected = state == MqttConnectionState.connected;
      notifyListeners();
    });

    _repository.onNotification.listen((notif) {
      _notifications.insert(0, notif);
      // Update unread count if notification is unread
      if (!(notif.lue ?? true)) {
        _unreadCount++;
      }

      // Trigger dashboard updates if transaction data exists
      if (notif.transactionData != null) {
        // Update balance if provided
        if (notif.transactionData!.soldeDestinataireApres != null) {
          debugPrint(
            '[NotificationProvider] Balance update from notification: ${notif.transactionData!.soldeDestinataireApres}',
          );
          onBalanceUpdate?.call(notif.transactionData!.soldeDestinataireApres!);
        }

        // Add to transactions list
        debugPrint(
          '[NotificationProvider] Transaction received from notification: ${notif.transactionData!.typeOperation}',
        );
        onTransactionReceived?.call(notif.transactionData!);
      }

      notifyListeners();
    });
  }

  /// Map MQTT connection state to app state.
  ConnectionState _mapMqttState(MqttConnectionState state) {
    switch (state) {
      case MqttConnectionState.connected:
        return ConnectionState.connected;
      case MqttConnectionState.connecting:
        return ConnectionState.connecting;
      case MqttConnectionState.faulted:
        return ConnectionState.error;
      case MqttConnectionState.disconnected:
      case MqttConnectionState.disconnecting:
        return ConnectionState.disconnected;
    }
  }

  Future<void> connect(String host, String userTel) async {
    try {
      // Update the userTel in the repository if a valid one is provided
      if (userTel.isNotEmpty) {
        _repository.updateUserTel(userTel);
      }
      await _repository.connect();
    } catch (e) {
      debugPrint('[NotificationProvider] Connection failed: $e');
      rethrow;
    }
  }

  /// Disconnect from MQTT broker.
  void disconnect() {
    _repository.disconnect();
  }

  /// Mark notification as read.
  /// Updates both locally and on backend API.
  Future<void> markAsRead(String notifId) async {
    // First, mark locally
    await _repository.markAsRead(notifId);

    // Also mark on backend API
    _repository.markAsReadOnApi(notifId);

    final index = _notifications.indexWhere(
      (n) => n.notifId.toString() == notifId,
    );
    if (index >= 0) {
      _notifications[index].lue = true;
      if (_unreadCount > 0) {
        _unreadCount--;
      }
      notifyListeners();
    }
  }

  /// Mark all notifications as read.
  Future<void> markAllAsRead() async {
    await _repository.markAllAsRead();
    for (var notif in _notifications) {
      notif.lue = true;
    }
    _unreadCount = 0;
    notifyListeners();
  }

  Future<void> refresh({String? userTel}) async {
    _isLoading = true;
    notifyListeners();

    try {
      // Fetch from API - returns both notifications and unread count
      final result = await _repository.fetchNotificationsFromApi();
      List<models.Notif> allNotifications = result.notifications;

      // Filter by userTel if provided (client-side filtering for backward compatibility)
      if (userTel != null && userTel.isNotEmpty) {
        allNotifications = allNotifications
            .where((n) => n.destinataire == userTel)
            .toList();
      }

      // Sort notifications by date (newest first)
      models.Notif.sort(allNotifications);

      _notifications = allNotifications;
      // Calculate unread count based on filtered notifications for current user
      _unreadCount = allNotifications.where((n) => !(n.lue ?? true)).length;
    } catch (e) {
      debugPrint('[NotificationProvider] Error refreshing notifications: $e');
      // On error, show empty list
      _notifications = [];
      _unreadCount = 0;
    } finally {
      _isLoading = false;
      notifyListeners();
    }
  }

  /// Set callbacks for dashboard updates
  void setDashboardCallbacks({
    Function(double)? onBalanceUpdate,
    Function(models.TransactionData)? onTransactionReceived,
  }) {
    this.onBalanceUpdate = onBalanceUpdate;
    this.onTransactionReceived = onTransactionReceived;
    debugPrint('[NotificationProvider] Dashboard callbacks registered');
  }

  /// Get all notifications.
  List<models.Notif> get notifications => _notifications;

  /// Get unread count.
  int get unreadCount => _unreadCount;

  /// Get connection state.
  ConnectionState get connectionState => _connectionState;

  /// Check if connected.
  bool get isConnected => _isConnected;

  /// Check if loading.
  bool get isLoading => _isLoading;

  /// Clear all notifications (logout).
  Future<void> clearAll() async {
    await _storage.clear();
    _notifications = [];
    _unreadCount = 0;
    // Reset callbacks
    onBalanceUpdate = null;
    onTransactionReceived = null;
    notifyListeners();
  }

  /// Force clear all notifications (for debugging/reset)
  Future<void> forceClearAll() async {
    await _storage.clear();
    _notifications = [];
    _unreadCount = 0;
    notifyListeners();
    debugPrint('[NotificationProvider] All notifications cleared');
  }
}
