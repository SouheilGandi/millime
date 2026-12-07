import 'package:flutter/material.dart';

/// Model class representing a menu item in the dashboard menu
class DashboardMenuItem {
  final String titleKey; // Translation key
  final IconData icon;
  final String? route;
  final String? action; // For custom actions
  final List<DashboardMenuItem>? children;
  final bool requiresAuth; // Whether password verification is needed

  const DashboardMenuItem({
    required this.titleKey,
    required this.icon,
    this.route,
    this.action,
    this.children,
    this.requiresAuth = false,
  });

  bool get hasChildren => children != null && children!.isNotEmpty;
}
