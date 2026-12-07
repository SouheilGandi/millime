import 'dart:async';
import 'dart:convert';
import 'package:mqtt_client/mqtt_client.dart';
import 'package:mqtt_client/mqtt_server_client.dart';
import 'package:millime/core/utils/secure_topics.dart';
import 'package:millime/core/services/notification_storage.dart';
import 'package:millime/core/repository/auth_repository.dart';
import 'package:millime/models/notif.dart' as models;

/// MQTT Repository for handling real-time notifications.
/// Uses WebSocket over port 443 for firewall compatibility.
/// Notifications are fetched from backend API, only unread count is stored locally.
class NotificationRepository {
  final String _host;
  String _userTel;
  MqttServerClient? _client;
  final NotificationStorage _storage;
  
  // Stream controller for new notifications
  final StreamController<models.Notif> _notificationController = 
      StreamController<models.Notif>.broadcast();
      
  Stream<models.Notif> get onNotification => _notificationController.stream;
  
  // Connection state stream
  final StreamController<MqttConnectionState> _connectionStateController = 
      StreamController<MqttConnectionState>.broadcast();
      
  Stream<MqttConnectionState> get connectionState => _connectionStateController.stream;

  NotificationRepository(this._host, this._userTel, this._storage);

  /// Update userTel (needed when connecting after login)
  void updateUserTel(String userTel) {
    _userTel = userTel;
  }

  /// Connect to MQTT broker over WebSocket (port 443).
  Future<void> connect() async {
    // WebSocket URL format: wss://host:443/mqtt
    final clientId = 'millime_${_userTel}_${DateTime.now().millisecondsSinceEpoch}';
    _client = MqttServerClient(_host, clientId);

    // Enable WebSocket for mobile (bypasses firewall)
    _client!.useWebSocket = true;
    _client!.port = 443; // WSS port
    
    // Set MQTT protocol version
    _client!.setProtocolV311();
    _client!.keepAlivePeriod = 300; // 5 minutes
    _client!.autoReconnect = true;

    // Configure WebSocket protocols
    _client!.websocketProtocols = MqttClientConstants.protocolsSingleDefault;

    // Set connection message
    final connMessage = MqttConnectMessage()
        .withClientIdentifier(clientId)
        .startClean();
    _client!.connectionMessage = connMessage;

    try {
      await _client!.connect();
      
      // Subscribe to user-specific hashed topic
      final topic = SecureTopicGenerator.getUserTopic(_userTel);
      _client!.subscribe(topic, MqttQos.atLeastOnce);
      
      print('[NotificationRepository] Subscribed to topic: $topic');

      // Listen for messages
      _client!.updates!.listen(_handleMessages);
      
      // Emit initial connection state
      _connectionStateController.add(_client!.connectionStatus!.state);

    } catch (e) {
      print('[NotificationRepository] Connection failed: $e');
      rethrow;
    }
  }

  /// Handle incoming MQTT messages.
  /// Just notifies listeners, no local storage.
  void _handleMessages(List<MqttReceivedMessage<MqttMessage>> messages) {
    for (final message in messages) {
      try {
        final payload = (message.payload as MqttPublishMessage).payload.message;
        final jsonStr = utf8.decode(payload);
        
        print('[NotificationRepository] Received message: $jsonStr');
        
        // Parse notification from JSON
        final notifJson = json.decode(jsonStr);
        final notif = models.Notif.fromJson(notifJson);
        
        // Notify listeners only - no local storage
        _notificationController.add(notif);
        
      } catch (e) {
        print('[NotificationRepository] Error handling message: $e');
      }
    }
  }

  /// Mark a notification as read.
  Future<void> markAsRead(String notifId) async {
    await _storage.markAsRead(notifId);
  }

  /// Mark all notifications as read.
  Future<void> markAllAsRead() async {
    await _storage.markAllAsRead();
  }

  /// Get unread count from local storage.
  Future<int> getUnreadCount() async {
    return await _storage.getUnreadCount();
  }

  /// Get all notifications - returns empty list since we fetch from API.
  /// Kept for compatibility but now returns empty list.
  Future<List<models.Notif>> getNotifications() async {
    return [];
  }

  /// Fetch all notifications from backend API.
  /// Returns a tuple of notifications list and unread count.
  Future<({List<models.Notif> notifications, int unreadCount})> fetchNotificationsFromApi() async {
    try {
      final httpClient = AuthRepository.instance.httpClient;
      final backendUrl = httpClient.getBackendUrl();
      final url = '$backendUrl/notification';
      
      final response = await httpClient.getUrl(url);
      
      if (response.statusCode == 200 && response.contentLength! > 0) {
        final List<dynamic> jsonList = jsonDecode(utf8.decode(response.bodyBytes));
        final List<models.Notif> notifications = jsonList
            .map((e) => models.Notif.fromJson(e))
            .toList();
        
        // Update unread count based on fetched notifications
        final unreadCount = notifications.where((n) => !(n.lue ?? true)).length;
        await _storage.setUnreadCount(unreadCount);
        
        print('[NotificationRepository] Fetched ${notifications.length} notifications from API, unread: $unreadCount');
        return (notifications: notifications, unreadCount: unreadCount);
      }
      
      print('[NotificationRepository] API returned status: ${response.statusCode}');
      return (notifications: <models.Notif>[], unreadCount: 0);
    } catch (e) {
      print('[NotificationRepository] Error fetching from API: $e');
      return (notifications: <models.Notif>[], unreadCount: 0);
    }
  }

  /// Mark notification as read on backend API.
  /// Uses PATCH method with body: {'lue': 'true'}
  Future<bool> markAsReadOnApi(String notifId) async {
    try {
      final httpClient = AuthRepository.instance.httpClient;
      final backendUrl = httpClient.getBackendUrl();
      final url = '$backendUrl/notification/$notifId';
      
      final response = await httpClient.patchUrl(
        url,
        body: {'lue': 'true'},
      );
      
      if (response.statusCode <= 206) {
        print('[NotificationRepository] Marked notification $notifId as read on API');
        return true;
      }
      
      print('[NotificationRepository] API mark as read returned: ${response.statusCode}');
      return false;
    } catch (e) {
      print('[NotificationRepository] Error marking as read on API: $e');
      return false;
    }
  }

  /// Disconnect from MQTT broker.
  void disconnect() {
    _client?.disconnect();
    _notificationController.close();
    _connectionStateController.close();
  }

  /// Check if connected.
  bool isConnected() {
    return _client?.connectionStatus?.state == MqttConnectionState.connected;
  }
}
