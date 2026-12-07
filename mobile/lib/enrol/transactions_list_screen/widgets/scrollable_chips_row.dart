import 'package:flutter/material.dart';

import '../../../core/app_export.dart';
import '../provider/transactions_list_provider.dart';

/// Standalone StatefulWidget for scrollable chips row
/// Preserves scroll position when parent rebuilds
class ScrollableChipsRow extends StatefulWidget {
  final TransactionsListProvider provider;
  final List<Widget> chips;
  final bool showOverflowIndicator;

  const ScrollableChipsRow({
    super.key,
    required this.provider,
    required this.chips,
    this.showOverflowIndicator = true,
  });

  @override
  State<ScrollableChipsRow> createState() => _ScrollableChipsRowState();
}

class _ScrollableChipsRowState extends State<ScrollableChipsRow> {
  final ScrollController _scrollController = ScrollController();
  bool _hasOverflow = false;

  @override
  void initState() {
    super.initState();
    // Initialize overflow state based on chip count
    _hasOverflow = widget.showOverflowIndicator && widget.chips.length > 3;
  }

  @override
  void didUpdateWidget(ScrollableChipsRow oldWidget) {
    super.didUpdateWidget(oldWidget);
    // Update overflow state when chips change
    if (oldWidget.chips.length != widget.chips.length) {
      _hasOverflow = widget.showOverflowIndicator && widget.chips.length > 3;
    }
  }

  @override
  void dispose() {
    _scrollController.dispose();
    super.dispose();
  }

  void _checkScrollOverflow(ScrollMetrics metrics) {
    if (!widget.showOverflowIndicator) return;
    
    final hasOverflowNow = metrics.extentAfter > 2 || metrics.extentBefore > 2;
    if (hasOverflowNow != _hasOverflow) {
      setState(() {
        _hasOverflow = hasOverflowNow;
      });
    }
  }

  @override
  Widget build(BuildContext context) {
    return SizedBox(
      height: 32.h,
      child: Stack(
        clipBehavior: Clip.none,
        children: [
          // Scrollable chips row
          NotificationListener<ScrollNotification>(
            onNotification: (notification) {
              if (notification is ScrollUpdateNotification || 
                  notification is ScrollEndNotification) {
                final metrics = notification.metrics;
                _checkScrollOverflow(metrics);
              }
              return false;
            },
            child: SingleChildScrollView(
              controller: _scrollController,
              scrollDirection: Axis.horizontal,
              child: Row(
                mainAxisSize: MainAxisSize.min,
                children: widget.chips.expand((chip) {
                  return [
                    chip,
                    SizedBox(width: 8.h),
                  ];
                }).toList()..removeLast(),
              ),
            ),
          ),
          
          // Gradient fade indicator on the right (only when overflow)
          if (widget.showOverflowIndicator && _hasOverflow)
            Positioned(
              right: 0,
              top: 0,
              bottom: 0,
              child: IgnorePointer(
                child: Container(
                  width: 40.h,
                  decoration: BoxDecoration(
                    gradient: LinearGradient(
                      begin: Alignment.centerLeft,
                      end: Alignment.centerRight,
                      colors: [
                        appTheme.white_A700.withOpacity(0.0),
                        appTheme.white_A700.withOpacity(0.8),
                      ],
                    ),
                  ),
                ),
              ),
            ),
          
          // Arrow indicator on the right (only when overflow)
          if (widget.showOverflowIndicator && _hasOverflow)
            Positioned(
              right: 4.h,
              top: 0,
              bottom: 0,
              child: IgnorePointer(
                child: Icon(
                  Icons.chevron_right,
                  size: 16.h,
                  color: appTheme.gray_400,
                ),
              ),
            ),
        ],
      ),
    );
  }
}
