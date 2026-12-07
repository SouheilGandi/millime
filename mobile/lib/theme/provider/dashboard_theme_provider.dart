import 'package:flutter/material.dart';
import 'package:millime/theme/theme_helper.dart';
import 'package:shared_preferences/shared_preferences.dart';

class DashboardThemeProvider extends ChangeNotifier {
  static final DashboardThemeProvider _instance =
      DashboardThemeProvider._internal();
  factory DashboardThemeProvider() => _instance;
  DashboardThemeProvider._internal();

  static const String _themeKey = 'is_dark_mode';
  bool _isDarkMode = false;

  bool get isDarkMode => _isDarkMode;

  Future<void> initialize() async {
    final prefs = await SharedPreferences.getInstance();
    _isDarkMode = prefs.getBool(_themeKey) ?? false;
    ThemeHelper().setThemeMode(_isDarkMode);
    notifyListeners();
  }

  Future<void> setDarkMode(bool isDark) async {
    if (_isDarkMode == isDark) return;
    _isDarkMode = isDark;
    ThemeHelper().setThemeMode(isDark);
    notifyListeners();
    final prefs = await SharedPreferences.getInstance();
    await prefs.setBool(_themeKey, isDark);
  }
}
