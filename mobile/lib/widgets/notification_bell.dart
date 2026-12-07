import 'package:flutter/material.dart';
import 'package:provider/provider.dart';
import 'package:millime/core/app_export.dart';
import 'package:millime/core/providers/notification_provider.dart';

/// Notification bell widget with unread count badge.
/// Displays real-time notification count from the provider.
class NotificationBell extends StatelessWidget {
  final VoidCallback? onTap;
  final double size;
  final Color? iconColor;

  const NotificationBell({
    super.key,
    this.onTap,
    this.size = 24,
    this.iconColor,
  });

  @override
  Widget build(BuildContext context) {
    return Consumer<NotificationProvider>(
      builder: (context, provider, child) {
        return GestureDetector(
          onTap: onTap ?? () => _navigateToNotifications(context),
          child: Stack(
            alignment: Alignment.center,
            children: [
              // Notification icon
              SizedBox(
                width: size + 8,
                height: size + 8,
                child: Icon(
                  Icons.notifications,
                  size: size,
                  color: iconColor ?? Theme.of(context).iconTheme.color,
                ),
              ),
              
              // Unread count badge
              if (provider.unreadCount > 0)
                Positioned(
                  top: 0,
                  right: 0,
                  child: _buildBadge(context, provider.unreadCount),
                ),
            ],
          ),
        );
      },
    );
  }

  /// Build the unread count badge.
  Widget _buildBadge(BuildContext context, int count) {
    final theme = Theme.of(context);
    final isDark = theme.brightness == Brightness.dark;
    
    return Container(
      padding: const EdgeInsets.symmetric(horizontal: 6, vertical: 2),
      decoration: BoxDecoration(
        color: theme.colorScheme.error,
        borderRadius: BorderRadius.circular(10),
        border: Border.all(
          color: theme.scaffoldBackgroundColor,
          width: 1,
        ),
      ),
      constraints: const BoxConstraints(
        minWidth: 18,
        minHeight: 18,
      ),
      child: Text(
        _formatCount(count),
        style: TextStyle(
          color: theme.colorScheme.onError,
          fontSize: 10,
          fontWeight: FontWeight.bold,
        ),
        textAlign: TextAlign.center,
      ),
    );
  }

  /// Format count for display (show 9+ for counts > 9).
  String _formatCount(int count) {
    if (count > 99) return '99+';
    if (count > 9) return '9+';
    return count.toString();
  }

  /// Navigate to notifications screen.
  void _navigateToNotifications(BuildContext context) {
    NavigatorService.pushNamed(AppRoutes.notificationsListScreen);
  }
}

/// Compact notification indicator for app bars.
class NotificationIndicator extends StatelessWidget {
  final bool hasUnread;
  final VoidCallback? onTap;

  const NotificationIndicator({
    super.key,
    this.hasUnread = false,
    this.onTap,
  });

  @override
  Widget build(BuildContext context) {
    return Consumer<NotificationProvider>(
      builder: (context, provider, child) {
        final hasUnread = provider.unreadCount > 0;
        
        return IconButton(
          icon: Stack(
            alignment: Alignment.topRight,
            children: [
              Icon(
                Icons.notifications_none,
                color: Theme.of(context).iconTheme.color,
              ),
              if (hasUnread)
                Container(
                  width: 8,
                  height: 8,
                  decoration: BoxDecoration(
                    color: Theme.of(context).colorScheme.error,
                    shape: BoxShape.circle,
                  ),
                ),
            ],
          ),
          onPressed: onTap ?? () => NavigatorService.pushNamed(AppRoutes.notificationsListScreen),
        );
      },
    );
  }
}
