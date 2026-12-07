import 'package:flutter/material.dart';

import '../../core/app_export.dart';

class CustomBottomAppBarItem {
  CustomBottomAppBarItem({this.icon, this.title, this.routeName});
  final String? icon;
  final String? title;
  final String? routeName;
}

class CustomBottomAppBar extends StatelessWidget {
  const CustomBottomAppBar({
    super.key,
    required this.bottomBarItemList,
    required this.onItemTapped,
    this.selectedIndex = 0,
    this.onFabTapped,
    this.fabIcon,
    this.fabText,
  });

  /// List of bottom bar navigation items
  final List<CustomBottomAppBarItem> bottomBarItemList;

  /// Currently selected navigation index
  final int selectedIndex;

  /// Callback function when a navigation item is tapped
  final Function(int) onItemTapped;

  /// Callback function when FAB is tapped
  final VoidCallback? onFabTapped;

  /// Icon path for the floating action button
  final String? fabIcon;

  /// Text label for the floating action button
  final String? fabText;

  @override
  Widget build(BuildContext context) {
    return BottomAppBar(
      height: 75.h,
      color: appTheme.gray_200,
      shape: CircularNotchedRectangle(),
      notchMargin: 18.h,
      child: Stack(
        children: [
          Positioned(
            bottom: 0,
            left: 0,
            right: 0,
            child: Container(
              height: 96.h,
              padding: EdgeInsets.symmetric(horizontal: 10.h),
              child: Row(
                mainAxisAlignment: MainAxisAlignment.spaceAround,
                crossAxisAlignment: CrossAxisAlignment.end,
                children: _buildNavigationItems(),
              ),
            ),
          ),
        ],
      ),
    );
  }

  List<Widget> _buildNavigationItems() {
    List<Widget> items = [];
    int itemCount = bottomBarItemList.length;
    int fabPosition = itemCount ~/ 2;

    for (int i = 0; i < itemCount; i++) {
      if (i == fabPosition) {
        // Add spacing for FAB
        items.add(SizedBox(width: 60.h));
      }

      items.add(
        _buildNavigationItem(bottomBarItemList[i], i == selectedIndex, i),
      );
    }

    return items;
  }

  Widget _buildNavigationItem(
    CustomBottomAppBarItem item,
    bool isSelected,
    int index,
  ) {
    return GestureDetector(
      onTap: () {
        onItemTapped(index);
      },
      child: Container(
        padding: EdgeInsets.symmetric(horizontal: 4.h),
        child: Column(
          mainAxisSize: MainAxisSize.min,
          children: [
            CustomImageView(
              imagePath: item.icon ?? '',
              height: 26.h,
              width: 26.h,
              color: isSelected ? appTheme.blue_gray_700 : appTheme.black_900,
            ),
            SizedBox(height: item.title != null ? 4.h : 0),
            if (item.title != null)
              Text(
                item.title!,
                style: TextStyleHelper.instance.body12RegularDMSans.copyWith(
                  fontSize: 10.fSize,
                  color: isSelected
                      ? appTheme.blue_gray_700
                      : appTheme.black_900,
                ),
              ),
          ],
        ),
      ),
    );
  }
}
