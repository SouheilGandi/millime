// ignore_for_file: non_constant_identifier_names

import 'package:flutter/material.dart';

AppColors get appTheme => ThemeHelper().themeColor();
ThemeData get theme => ThemeHelper().themeData();

/// Abstract base class for app colors
abstract class AppColors {
  // App Colors
  Color get blue_gray_700;
  Color get cyan_300;
  Color get white_A700;
  Color get cyan_900;
  Color get teal_400;
  Color get blue_gray_700_01;
  Color get teal_900;
  Color get cyan_200_16;
  Color get cyan_100;
  Color get black_900;
  Color get teal_400_01;
  Color get gray_600;
  Color get gray_200;
  Color get pink_900;
  Color get deep_orange_100;
  Color get red_A700;
  Color get cyan_50_19;
  Color get gray_50;
  Color get blue_gray_900;
  Color get teal_300;
  Color get gray_50_01;
  Color get gray_400;
  Color get customLightGray;

  // Additional Colors
  Color get transparentCustom;
  Color get whiteCustom;
  Color get greyCustom;
  Color get color26FFFF;
  Color get color7FFFFF;
  Color get color190000;
  Color get color8C0000;

  // Color Shades
  Color get grey200;
  Color get grey100;

  // App Colors
  Color get blue_gray_100_66;
  Color get gray_700;
  Color get gray_900;
  Color get blue_gray_900_01;
  Color get gray_500;
  Color get deep_purple_800_11;
  Color get colorFF6BA8;
  Color get colorFF9BC4;
  Color get blue_gray_100;
  Color get blue_gray_100_01;
  Color get blue_gray_50;
  Color get gray_300;
  Color get redCustom;
  Color get color161567;
  Color get colorFF52D1;
  Color get colorFCFFCF9;
  Color get colorF98600;
  Color get colorFEE2E2;

  // ===== SEMANTIC COLOR SYSTEM =====
  Color get primaryColor;
  Color get primaryVariant;
  Color get secondaryColor;
  Color get breakColor;
  Color get backgroundColor;
  Color get surfaceColor;
  Color get onPrimary;
  Color get backgroundErrColor;
  Color get onBackground;
  Color get onSurface;
  Color get onSurfaceVariant;
  Color get errorColor;
  Color get errorContainer;
  Color get successColor;
  Color get warningColor;
  Color get borderColor;
  Color get dividerColor;
  Color get disabledColor;
  Color get overlayLight;
  Color get overlayDark;
  Color get transparent;
}

/// Helper class for managing themes and colors.

// ignore_for_file: must_be_immutable
class ThemeHelper {
  // The current app theme
  var _appTheme = "lightCode";

  // Singleton instance
  static final ThemeHelper _instance = ThemeHelper._internal();
  factory ThemeHelper() => _instance;
  ThemeHelper._internal();

  // A map of custom color themes supported by the app
  final Map<String, AppColors> _supportedCustomColor = {
    'lightCode': LightCodeColors(),
    'darkCode': DarkCodeColors(),
  };

  // A map of color schemes supported by the app
  final Map<String, ColorScheme> _supportedColorScheme = {
    'lightCode': ColorSchemes.lightCodeColorScheme,
    'darkCode': ColorSchemes.darkCodeColorScheme,
  };

  /// Set the current theme mode
  void setThemeMode(bool isDark) {
    _appTheme = isDark ? 'darkCode' : 'lightCode';
  }

  /// Returns the colors for the current theme.
  AppColors _getThemeColors() {
    return _supportedCustomColor[_appTheme] ?? LightCodeColors();
  }

  /// Returns the current theme data.
  ThemeData _getThemeData() {
    final isDark = _appTheme == 'darkCode';
    var colorScheme =
        _supportedColorScheme[_appTheme] ?? ColorSchemes.lightCodeColorScheme;

    // Get the colors for the current theme
    final colors = _getThemeColors();

    return ThemeData(
      visualDensity: VisualDensity.standard,
      colorScheme: colorScheme,
      brightness: isDark ? Brightness.dark : Brightness.light,
      // Apply scaffold background color based on theme
      scaffoldBackgroundColor: colors.backgroundColor,
      // Apply app bar theme
      appBarTheme: AppBarTheme(
        backgroundColor: colors.surfaceColor,
        foregroundColor: colors.onBackground,
        elevation: 0,
        centerTitle: true,
      ),
      // Apply card theme
      cardTheme: CardThemeData(color: colors.surfaceColor, elevation: 0),
      // Apply text theme with appropriate colors
      textTheme: TextTheme(
        bodyLarge: TextStyle(color: colors.onBackground),
        bodyMedium: TextStyle(color: colors.onBackground),
        bodySmall: TextStyle(color: colors.onSurfaceVariant),
        titleLarge: TextStyle(color: colors.onBackground),
        titleMedium: TextStyle(color: colors.onBackground),
        titleSmall: TextStyle(color: colors.onBackground),
        labelLarge: TextStyle(color: colors.onBackground),
        labelMedium: TextStyle(color: colors.onSurfaceVariant),
        labelSmall: TextStyle(color: colors.onSurfaceVariant),
        headlineLarge: TextStyle(color: colors.onBackground),
        headlineMedium: TextStyle(color: colors.onBackground),
        headlineSmall: TextStyle(color: colors.onBackground),
        displayLarge: TextStyle(color: colors.onBackground),
        displayMedium: TextStyle(color: colors.onBackground),
        displaySmall: TextStyle(color: colors.onBackground),
      ),
      // Apply icon theme
      iconTheme: IconThemeData(color: colors.onSurfaceVariant),
      // Apply divider theme
      dividerTheme: DividerThemeData(color: colors.dividerColor, thickness: 1),
      // Apply input decoration theme
      inputDecorationTheme: InputDecorationTheme(
        filled: true,
        fillColor: colors.surfaceColor,
        labelStyle: TextStyle(color: colors.onSurfaceVariant),
        hintStyle: TextStyle(color: colors.onSurfaceVariant),
      ),
      // Apply list tile theme
      listTileTheme: ListTileThemeData(
        textColor: colors.onBackground,
        iconColor: colors.onSurfaceVariant,
      ),
      // Apply bottom navigation bar theme
      bottomNavigationBarTheme: BottomNavigationBarThemeData(
        backgroundColor: colors.surfaceColor,
        selectedItemColor: colors.primaryColor,
        unselectedItemColor: colors.onSurfaceVariant,
      ),
      // Apply dialog theme
      dialogTheme: DialogThemeData(
        backgroundColor: colors.surfaceColor,
        titleTextStyle: TextStyle(
          color: colors.onBackground,
          fontSize: 20,
          fontWeight: FontWeight.bold,
        ),
        contentTextStyle: TextStyle(
          color: colors.onSurfaceVariant,
          fontSize: 16,
        ),
      ),
      // Apply snackbar theme
      snackBarTheme: SnackBarThemeData(
        backgroundColor: colors.onBackground,
        contentTextStyle: TextStyle(color: colors.backgroundColor),
      ),
      // Apply switch theme
      switchTheme: SwitchThemeData(
        thumbColor: WidgetStateProperty.resolveWith((states) {
          if (states.contains(WidgetState.selected)) {
            return colors.primaryColor;
          }
          return colors.onSurfaceVariant;
        }),
        trackColor: WidgetStateProperty.resolveWith((states) {
          if (states.contains(WidgetState.selected)) {
            return colors.primaryColor.withValues(alpha: 0.5);
          }
          return colors.borderColor;
        }),
      ),
    );
  }

  /// Returns the colors for the current theme.
  AppColors themeColor() => _getThemeColors();

  /// Returns the current theme data.
  ThemeData themeData() => _getThemeData();
}

class ColorSchemes {
  static final lightCodeColorScheme = ColorScheme.light();

  static final darkCodeColorScheme = ColorScheme.dark(
    primary: const Color(0xFF5ED2D2),
    onPrimary: Colors.black,
    primaryContainer: const Color(0xFF156778),
    onPrimaryContainer: Colors.white,
    secondary: const Color(0xFF2B6F71),
    onSecondary: Colors.white,
    secondaryContainer: const Color(0xFF2E5E68),
    onSecondaryContainer: Colors.white,
    surface: const Color(0xFF1E1E1E),
    onSurface: Colors.white,
    error: const Color(0xFFFD0A0A),
    onError: Colors.white,
  );
}

class LightCodeColors implements AppColors {
  // App Colors
  @override
  Color get blue_gray_700 => Color(0xFF2B6F71);
  @override
  Color get cyan_300 => Color(0xFF5ED2D2);
  @override
  Color get white_A700 => Color(0xFFFFFFFF);
  @override
  Color get cyan_900 => Color(0xFF156778);
  @override
  Color get teal_400 => Color(0xFF228E91);
  @override
  Color get blue_gray_700_01 => Color(0xFF2E5E68);
  @override
  Color get teal_900 => Color(0xFF01475A);
  @override
  Color get cyan_200_16 => Color(0x168DE0E0);
  @override
  Color get cyan_100 => Color(0xFFC5F9EF);
  @override
  Color get black_900 => Color(0xFF000000);
  @override
  Color get teal_400_01 => Color(0xFF39AE99);
  @override
  Color get gray_600 => Color(0xFF787878);
  @override
  Color get gray_200 => Color(0xFFEAEAEB);
  @override
  Color get pink_900 => Color(0xFF712B2B);
  @override
  Color get deep_orange_100 => Color(0xFFF9C5C5);
  @override
  Color get red_A700 => Color(0xFFFD0A0A);
  @override
  Color get cyan_50_19 => Color(0x19CEFCF8);
  @override
  Color get gray_50 => Color(0xFFFCFCFD);
  @override
  Color get blue_gray_900 => Color(0xFF33363F);
  @override
  Color get teal_300 => Color(0xFF43A0A3);
  @override
  Color get gray_50_01 => Color(0xFFFAFBFA);
  @override
  Color get gray_400 => Color(0xFFBEBCBC);
  @override
  Color get customLightGray => Color(0xBAEFF0F1);

  // Additional Colors
  @override
  Color get transparentCustom => Colors.transparent;
  @override
  Color get whiteCustom => Colors.white;
  @override
  Color get greyCustom => Colors.grey;
  @override
  Color get color26FFFF => Color(0x26FFFFFF);
  @override
  Color get color7FFFFF => Color(0x7FFFFFFF);
  @override
  Color get color190000 => Color(0x19000000);
  @override
  Color get color8C0000 => Color(0x8C000000);

  // Color Shades
  @override
  Color get grey200 => Colors.grey.shade200;
  @override
  Color get grey100 => Colors.grey.shade100;

  // App Colors
  @override
  Color get blue_gray_100_66 => Color(0x66D9D7D7);
  @override
  Color get gray_700 => Color(0xFF5B5F5F);
  @override
  Color get gray_900 => Color(0xFF111111);
  @override
  Color get blue_gray_900_01 => Color(0xFF333333);
  @override
  Color get gray_500 => Color(0xFF979797);
  @override
  Color get deep_purple_800_11 => Color(0x113629B7);
  @override
  Color get colorFF6BA8 => Color(0xFF6BA8B8);
  @override
  Color get colorFF9BC4 => Color(0xFF9BC4CC);
  @override
  Color get blue_gray_100 => Color(0xFFD9D9D9);
  @override
  Color get blue_gray_100_01 => Color(0xFFD2CFCA);
  @override
  Color get blue_gray_50 => Color(0xFFEDF3F3);
  @override
  Color get gray_300 => Color(0xFFE3E4E8);
  @override
  Color get redCustom => Colors.red;
  @override
  Color get color161567 => Color(0x16156778);
  @override
  Color get colorFF52D1 => Color(0xFF52D1C6);
  @override
  Color get colorFCFFCF9 => Color(0xFFCFFCF9);
  @override
  Color get colorF98600 => Color(0xFFF98600);
  @override
  Color get colorFEE2E2 => Color(0xFFFEE2E2);

  // ===== SEMANTIC COLOR SYSTEM =====
  @override
  Color get primaryColor => cyan_900;
  @override
  Color get primaryVariant => teal_400;
  @override
  Color get secondaryColor => blue_gray_700;
  @override
  Color get breakColor => colorF98600;
  @override
  Color get backgroundColor => white_A700;
  @override
  Color get surfaceColor => gray_50_01;
  @override
  Color get onPrimary => whiteCustom;
  @override
  Color get backgroundErrColor => colorFEE2E2;
  @override
  Color get onBackground => black_900;
  @override
  Color get onSurface => gray_600;
  @override
  Color get onSurfaceVariant => gray_700;
  @override
  Color get errorColor => red_A700;
  @override
  Color get errorContainer => deep_orange_100;
  @override
  Color get successColor => teal_400;
  @override
  Color get warningColor => deep_orange_100;
  @override
  Color get borderColor => gray_200;
  @override
  Color get dividerColor => gray_400;
  @override
  Color get disabledColor => gray_600;
  @override
  Color get overlayLight => color7FFFFF;
  @override
  Color get overlayDark => color190000;
  @override
  Color get transparent => transparentCustom;
}

class DarkCodeColors implements AppColors {
  // Dark theme colors - Dark gray/blue base
  @override
  Color get blue_gray_700 => Color(0xFF3D8B8E);
  @override
  Color get cyan_300 => Color(0xFF5ED2D2);
  @override
  Color get white_A700 => Color(0xFF1E1E1E);
  @override
  Color get cyan_900 => Color(0xFF5ED2D2);
  @override
  Color get teal_400 => Color(0xFF5ED2D2);
  @override
  Color get blue_gray_700_01 => Color(0xFF3D8B8E);
  @override
  Color get teal_900 => Color(0xFF5ED2D2);
  @override
  Color get cyan_200_16 => Color(0x295ED2D2);
  @override
  Color get cyan_100 => Color(0xFF2A4A4A);
  @override
  Color get black_900 => Color(0xFFFFFFFF);
  @override
  Color get teal_400_01 => Color(0xFF5ED2D2);
  @override
  Color get gray_600 => Color(0xFFB0B0B0);
  @override
  Color get gray_200 => Color(0xFF3A3A3A);
  @override
  Color get pink_900 => Color(0xFFB07070);
  @override
  Color get deep_orange_100 => Color(0xFF5A3A3A);
  @override
  Color get red_A700 => Color(0xFFFF6B6B);
  @override
  Color get cyan_50_19 => Color(0x295ED2D2);
  @override
  Color get gray_50 => Color(0xFF1E1E1E);
  @override
  Color get blue_gray_900 => Color(0xFFE0E0E0);
  @override
  Color get teal_300 => Color(0xFF5ED2D2);
  @override
  Color get gray_50_01 => Color(0xFF1A1A1A);
  @override
  Color get gray_400 => Color(0xFF6A6A6A);
  @override
  Color get customLightGray => Color(0x33EFF0F1);

  // Additional Colors
  @override
  Color get transparentCustom => Colors.transparent;
  @override
  Color get whiteCustom => Color(0xFFFFFFFF);
  @override
  Color get greyCustom => Colors.grey;
  @override
  Color get color26FFFF => Color(0x26FFFFFF);
  @override
  Color get color7FFFFF => Color(0x7FFFFFFF);
  @override
  Color get color190000 => Color(0x19000000);
  @override
  Color get color8C0000 => Color(0x8CFFFFFF);

  // Color Shades
  @override
  Color get grey200 => Color(0xFF3A3A3A);
  @override
  Color get grey100 => Color(0xFF2C2C2C);

  // App Colors
  @override
  Color get blue_gray_100_66 => Color(0x66404040);
  @override
  Color get gray_700 => Color(0xFFB0B0B0);
  @override
  Color get gray_900 => Color(0xFFE0E0E0);
  @override
  Color get blue_gray_900_01 => Color(0xFFE0E0E0);
  @override
  Color get gray_500 => Color(0xFF8A8A8A);
  @override
  Color get deep_purple_800_11 => Color(0x113629B7);
  @override
  Color get colorFF6BA8 => Color(0xFF6BA8B8);
  @override
  Color get colorFF9BC4 => Color(0xFF9BC4CC);
  @override
  Color get blue_gray_100 => Color(0xFF3A3A3A);
  @override
  Color get blue_gray_100_01 => Color(0xFF3A3A3A);
  @override
  Color get blue_gray_50 => Color(0xFF2A3A3A);
  @override
  Color get gray_300 => Color(0xFF4A4A4A);
  @override
  Color get redCustom => Color(0xFFFF6B6B);
  @override
  Color get color161567 => Color(0x16156778);
  @override
  Color get colorFF52D1 => Color(0xFF52D1C6);
  @override
  Color get colorFCFFCF9 => Color(0xFF1A2A2A);
  //todo confetti
  @override
  Color get colorF98600 => Color(0xFFF98600);
  @override
  Color get colorFEE2E2 => Color(0xFF3A2020);

  // ===== SEMANTIC COLOR SYSTEM FOR DARK MODE =====
  @override
  Color get primaryColor => cyan_300;
  @override
  Color get primaryVariant => teal_400;
  @override
  Color get secondaryColor => blue_gray_700;
  @override
  Color get breakColor => colorF98600;
  @override
  Color get backgroundColor => Color(0xFF121212);
  @override
  Color get surfaceColor => Color(0xFF1E1E1E);
  @override
  Color get onPrimary => black_900;
  @override
  Color get backgroundErrColor => Color(0xFF3A2020);
  @override
  Color get onBackground => white_A700;
  @override
  Color get onSurface => gray_600;
  @override
  Color get onSurfaceVariant => gray_500;
  @override
  Color get errorColor => red_A700;
  @override
  Color get errorContainer => deep_orange_100;
  @override
  Color get successColor => teal_400;
  @override
  Color get warningColor => deep_orange_100;
  @override
  Color get borderColor => gray_200;
  @override
  Color get dividerColor => gray_400;
  @override
  Color get disabledColor => gray_500;
  @override
  Color get overlayLight => Color(0x33000000);
  @override
  Color get overlayDark => Color(0x19FFFFFF);
  @override
  Color get transparent => transparentCustom;
}
