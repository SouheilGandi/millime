import 'package:flutter/material.dart';
import 'package:millime/core/app_export.dart';
import 'package:millime/models/notif.dart' as models;

/// Notification item widget for the notifications list
class NotificationItemWidget extends StatelessWidget {
  final models.Notif notification;
  final VoidCallback? onTap;

  const NotificationItemWidget({
    super.key,
    required this.notification,
    this.onTap,
  });

  @override
  Widget build(BuildContext context) {
    final isRead = notification.lue ?? false;
    final hasTransactionData = notification.transactionData != null;

    return GestureDetector(
      onTap: onTap,
      child: Container(
        padding: EdgeInsets.all(16.h),
        decoration: BoxDecoration(
          color: appTheme.white_A700,
          borderRadius: BorderRadius.circular(12.h),
          border: isRead
              ? null
              : Border.all(
                  color: appTheme.primaryColor.withValues(alpha: 0.3),
                  width: 1,
                ),
          boxShadow: [
            BoxShadow(
              color: appTheme.cyan_50_19,
              offset: const Offset(0, 2),
              blurRadius: 8,
            ),
          ],
        ),
        child: Row(
          crossAxisAlignment: CrossAxisAlignment.start,
          children: [
            // Icon
            _buildIcon(hasTransactionData),
            SizedBox(width: 12.h),
            // Content
            Expanded(
              child: Column(
                crossAxisAlignment: CrossAxisAlignment.start,
                children: [
                  // Title/Subject
                  _buildTitle(isRead),
                  SizedBox(height: 4.h),
                  // Message
                  _buildMessage(),
                  SizedBox(height: 8.h),
                  // Footer: Date + Amount (if transaction)
                  _buildFooter(hasTransactionData),
                ],
              ),
            ),
            // Unread indicator
            if (!isRead) _buildUnreadIndicator(),
          ],
        ),
      ),
    );
  }

  Widget _buildIcon(bool hasTransactionData) {
    IconData iconData;
    Color iconColor;

    if (hasTransactionData) {
      final typeOp =
          notification.transactionData?.typeOperation?.toLowerCase() ?? '';
      if (typeOp.contains('cashin') ||
          typeOp.contains('reception') ||
          typeOp.contains('recu')) {
        iconData = Icons.arrow_downward;
        iconColor = const Color(0xFF39AE99); // Green
      } else if (typeOp.contains('cashout') ||
          typeOp.contains('envoi') ||
          typeOp.contains('envoye')) {
        iconData = Icons.arrow_upward;
        iconColor = appTheme.red_A700; // Red
      } else {
        iconData = Icons.swap_horiz;
        iconColor = appTheme.primaryColor;
      }
    } else {
      final subject = notification.subject?.toLowerCase() ?? '';
      final message = notification.message?.toLowerCase() ?? '';

      if (subject.contains('alerte') ||
          message.contains('alerte') ||
          subject.contains('securite') ||
          message.contains('securite')) {
        iconData = Icons.warning_amber_rounded;
        iconColor = Colors.orange;
      } else if (subject.contains('succes') ||
          message.contains('succes') ||
          subject.contains('effectue') ||
          message.contains('effectue')) {
        iconData = Icons.check_circle_outline;
        iconColor = const Color(0xFF39AE99);
      } else {
        iconData = Icons.notifications_outlined;
        iconColor = appTheme.primaryColor;
      }
    }

    return Container(
      width: 40.h,
      height: 40.h,
      decoration: BoxDecoration(
        color: iconColor.withValues(alpha: 0.1),
        borderRadius: BorderRadius.circular(20.h),
      ),
      child: Icon(iconData, color: iconColor, size: 20.h),
    );
  }

  Widget _buildTitle(bool isRead) {
    String title = notification.subject ?? '';
    if (title.isEmpty) {
      title = notification.message ?? '';
      if (title.length > 50) {
        title = '${title.substring(0, 50)}...';
      }
    }

    return Text(
      title,
      style: TextStyleHelper.instance.body14SemiBoldManrope.copyWith(
        color: appTheme.black_900,
        fontWeight: isRead ? FontWeight.w500 : FontWeight.w600,
      ),
      maxLines: 1,
      overflow: TextOverflow.ellipsis,
    );
  }

  Widget _buildMessage() {
    final message = notification.message ?? '';
    if (message.isEmpty) return const SizedBox.shrink();

    return Text(
      message,
      style: TextStyleHelper.instance.body12RegularManrope.copyWith(
        color: appTheme.gray_600,
      ),
      maxLines: 2,
      overflow: TextOverflow.ellipsis,
    );
  }

  Widget _buildFooter(bool hasTransactionData) {
    return Row(
      children: [
        // Date
        Icon(Icons.access_time, size: 12.h, color: appTheme.gray_500),
        SizedBox(width: 4.h),
        Text(
          _formatDate(notification.notifDate),
          style: TextStyleHelper.instance.label10MediumInter.copyWith(
            color: appTheme.gray_500,
          ),
        ),

        // Transaction amount
        if (hasTransactionData) ...[
          SizedBox(width: 12.h),
          _buildTransactionAmount(),
        ],
      ],
    );
  }

  Widget _buildTransactionAmount() {
    final transactionData = notification.transactionData!;
    final amount = transactionData.amount ?? 0;
    final actualAmount = amount / 1000; // Convert from millimes

    // For now, always show as received (green) - can be enhanced later

    // Format amount
    final formattedAmount = '${actualAmount.toStringAsFixed(3)} DT';

    return Container(
      padding: EdgeInsets.symmetric(horizontal: 6.h, vertical: 2.h),
      decoration: BoxDecoration(
        color: const Color(0xFF39AE99).withValues(alpha: 0.1),
        borderRadius: BorderRadius.circular(4.h),
      ),
      child: Row(
        mainAxisSize: MainAxisSize.min,
        children: [
          Icon(
            Icons.arrow_downward,
            size: 10.h,
            color: const Color(0xFF39AE99),
          ),
          SizedBox(width: 4.h),
          Text(
            formattedAmount,
            style: TextStyleHelper.instance.label10MediumInter.copyWith(
              color: const Color(0xFF39AE99),
              fontWeight: FontWeight.w600,
            ),
          ),
        ],
      ),
    );
  }

  Widget _buildUnreadIndicator() {
    return Container(
      width: 8.h,
      height: 8.h,
      decoration: BoxDecoration(
        color: appTheme.primaryColor,
        shape: BoxShape.circle,
      ),
    );
  }

  String _formatDate(DateTime? date) {
    if (date == null) return '';

    final now = DateTime.now();
    final difference = now.difference(date);

    if (difference.inMinutes < 1) {
      return 'À l\'instant';
    } else if (difference.inMinutes < 60) {
      return 'Il y a ${difference.inMinutes} min';
    } else if (difference.inHours < 24) {
      return 'Il y a ${difference.inHours}h';
    } else if (difference.inDays < 7) {
      return 'Il y a ${difference.inDays}j';
    } else {
      return '${date.day}/${date.month}/${date.year}';
    }
  }
}
