import 'package:flutter/material.dart';
import 'package:millime/localizationMillime/localization/app_localization.dart';
import 'package:millime/core/app_export.dart';
import 'package:millime/core/providers/notification_provider.dart';
import 'package:millime/models/notif.dart' as models;

import 'widgets/notification_item_widget.dart';

/// Filter type for notifications
enum NotificationFilter { all, unread }

/// Notifications list screen
/// Displays all notifications when user taps notification bell on dashboard
class NotificationsListScreen extends StatefulWidget {
  const NotificationsListScreen({super.key});

  static Widget builder(BuildContext context) {
    return ChangeNotifierProvider.value(
      value: context.read<NotificationProvider>(),
      child: NotificationsListScreen(),
    );
  }

  @override
  State<NotificationsListScreen> createState() =>
      _NotificationsListScreenState();
}

class _NotificationsListScreenState extends State<NotificationsListScreen>
    with SingleTickerProviderStateMixin {
  late TabController _tabController;

  @override
  void initState() {
    super.initState();
    _tabController = TabController(length: 2, vsync: this);
    WidgetsBinding.instance.addPostFrameCallback((_) {
      _loadNotifications();
    });
  }

  void _loadNotifications() {
    // Get userTel from AuthProvider and pass it to refresh
    final authProvider = context.read<AuthProvider>();
    final userTel = authProvider.currentPhoneNumber;
    context.read<NotificationProvider>().refresh(userTel: userTel);
  }

  @override
  void dispose() {
    _tabController.dispose();
    super.dispose();
  }

  @override
  Widget build(BuildContext context) {
    return Scaffold(
      backgroundColor: appTheme.gray_50_01,
      appBar: _buildAppBar(context),
      body: Consumer<NotificationProvider>(
        builder: (context, provider, child) {
          return Column(
            children: [
              //_buildTabBar(),
              Expanded(
                child: TabBarView(
                  controller: _tabController,
                  children: [
                    _buildNotificationList(provider, NotificationFilter.all),
                    _buildNotificationList(provider, NotificationFilter.unread),
                  ],
                ),
              ),
            ],
          );
        },
      ),
    );
  }

  PreferredSizeWidget _buildAppBar(BuildContext context) {
    return AppBar(
      backgroundColor: appTheme.white_A700,
      leading: IconButton(
        color: appTheme.black_900,
        icon: Icon(Icons.arrow_back),
        onPressed: () {
          NavigatorService.goBack();
        },
      ),
      title: Text(
        'key_notif'.tr,
        style: TextStyleHelper.instance.title18SemiBoldSyne.copyWith(
          letterSpacing: 2,
        ),
      ),
      actions: [
        // Clear all button
        Consumer<NotificationProvider>(
          builder: (context, provider, child) {
            if (provider.notifications.isNotEmpty) {
              return IconButton(
                icon: Icon(
                  Icons.delete_outline,
                  color: appTheme.gray_600,
                  size: 20.h,
                ),
                onPressed: () => _showClearConfirmation(context, provider),
                tooltip: 'key_supp_notif'.tr,
              );
            }
            return const SizedBox.shrink();
          },
        ),
        Consumer<NotificationProvider>(
          builder: (context, provider, child) {
            final unreadCount = provider.notifications
                .where((n) => !(n.lue ?? false))
                .length;
            if (unreadCount > 0) {
              return TextButton(
                onPressed: () {
                  provider.markAllAsRead();
                },
                child: Text(
                  'key_tout_lu'.tr,
                  style: TextStyleHelper.instance.label11MediumInter.copyWith(
                    color: appTheme.primaryColor,
                  ),
                ),
              );
            }
            return const SizedBox.shrink();
          },
        ),
        SizedBox(width: 8.h),
      ],
    );
  }

  Widget _buildNotificationList(
    NotificationProvider provider,
    NotificationFilter filter,
  ) {
    List<models.Notif> filteredNotifications = _getFilteredNotifications(
      provider,
      filter,
    );

    if (provider.isLoading) {
      return Center(
        child: CircularProgressIndicator(color: appTheme.primaryColor),
      );
    }

    if (filteredNotifications.isEmpty) {
      return _buildEmptyState(filter);
    }

    return RefreshIndicator(
      onRefresh: () {
        final authProvider = context.read<AuthProvider>();
        final userTel = authProvider.currentPhoneNumber;
        return provider.refresh(userTel: userTel);
      },
      color: appTheme.primaryColor,
      child: ListView.separated(
        padding: EdgeInsets.all(16.h),
        itemCount: filteredNotifications.length,
        separatorBuilder: (context, index) => SizedBox(height: 12.h),
        itemBuilder: (context, index) {
          final notification = filteredNotifications[index];
          return NotificationItemWidget(
            notification: notification,
            onTap: () => _handleNotificationTap(notification, provider),
          );
        },
      ),
    );
  }

  List<models.Notif> _getFilteredNotifications(
    NotificationProvider provider,
    NotificationFilter filter,
  ) {
    // First filter by type, then filter out invalid notifications
    List<models.Notif> baseList;
    switch (filter) {
      case NotificationFilter.unread:
        baseList = provider.notifications
            .where((n) => !(n.lue ?? false))
            .toList();
        break;
      case NotificationFilter.all:
        baseList = provider.notifications;
    }

    // Filter out invalid notifications (no message and no subject)
    return baseList
        .where(
          (n) =>
              (n.message != null && n.message!.isNotEmpty) ||
              (n.subject != null && n.subject!.isNotEmpty),
        )
        .toList();
  }

  Widget _buildEmptyState(NotificationFilter filter) {
    String message;
    IconData icon;

    switch (filter) {
      case NotificationFilter.unread:
        message = 'key_aucune_notif_non_lue'.tr;
        icon = Icons.notifications_off_outlined;
        break;
      case NotificationFilter.all:
        message = 'key_aucune_notif'.tr;
        icon = Icons.notifications_none;
        break;
    }

    return Center(
      child: Column(
        mainAxisAlignment: MainAxisAlignment.center,
        children: [
          Icon(icon, size: 64.h, color: appTheme.gray_400),
          SizedBox(height: 16.h),
          Text(
            message,
            style: TextStyleHelper.instance.body14RegularSyne.copyWith(
              color: appTheme.gray_600,
            ),
          ),
        ],
      ),
    );
  }

  void _handleNotificationTap(
    models.Notif notification,
    NotificationProvider provider,
  ) {
    // Mark as read if not already
    if (!(notification.lue ?? false)) {
      provider.markAsRead(notification.notifId ?? '');
    }

    // If notification has transaction data, navigate to transaction details
    if (notification.transactionData != null) {
      // Could navigate to transaction details screen if needed
      // For now, just mark as read
    }
  }

  void _showClearConfirmation(
    BuildContext context,
    NotificationProvider provider,
  ) {
    showDialog(
      context: context,
      builder: (context) => AlertDialog(
        title: const Text('Supprimer les notifications'),
        content: const Text(
          'Êtes-vous sûr de vouloir supprimer toutes les notifications?',
        ),
        actions: [
          TextButton(
            onPressed: () => Navigator.pop(context),
            child: Text('key_annuler'.tr),
          ),
          TextButton(
            onPressed: () {
              provider.forceClearAll();
              Navigator.pop(context);
            },
            style: TextButton.styleFrom(foregroundColor: appTheme.errorColor),
            child: Text('key_supprimer'.tr),
          ),
        ],
      ),
    );
  }
}
