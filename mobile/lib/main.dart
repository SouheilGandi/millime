import 'package:flutter/material.dart';
import 'package:flutter/services.dart';
import 'package:millime/core/services/onboarding_service.dart';
import 'package:millime/features/profile/fiche_client/provider/fiche_client_provider.dart';
import 'package:millime/features/profile/provider/profile_provider.dart';
import 'package:millime/theme/provider/dashboard_theme_provider.dart';
import 'package:flutter_localizations/flutter_localizations.dart';
import 'localizationMillime/localization/app_localization.dart';
import 'providers/app_language_provider.dart';
import 'providers/backend_server_provider.dart';
import 'core/build_info.dart' as build_info;
import 'core/app_export.dart';
import 'core/services/notification_storage.dart';
import 'core/repositories/notification_repository.dart';
import 'core/providers/notification_provider.dart';
import 'core/repositories/reclamation_repository.dart';
import 'features/account_dashboard_screen/provider/account_dashboard_provider.dart';

void main() async {
  WidgetsFlutterBinding.ensureInitialized();

  final themeProvider = DashboardThemeProvider();
  await themeProvider.initialize();

  SystemChrome.setPreferredOrientations([DeviceOrientation.portraitUp]);

  final bool hasSeenOnboarding = await OnboardingService.hasSeenOnboarding();

  final authProvider = AuthProvider();
  final backendServer =
      build_info.BackendServerConstants.getDefaultUrlForEnvironment(
        BackendEnvironment.development1,
      );

  // Important: await initialization before runApp
  await authProvider.initialize(backendServer);

  runApp(
    MyApp(
      themeProvider: themeProvider,
      hasSeenOnboarding: hasSeenOnboarding,
      authProvider: authProvider,
    ),
  );
}

class MyApp extends StatelessWidget {
  final DashboardThemeProvider themeProvider;
  final bool hasSeenOnboarding;
  final AuthProvider authProvider;

  const MyApp({
    super.key,
    required this.themeProvider,
    required this.hasSeenOnboarding,
    required this.authProvider,
  });

  @override
  Widget build(BuildContext context) {
    final bool seenOnboarding = hasSeenOnboarding;

    return MultiProvider(
      providers: [
        ChangeNotifierProvider.value(value: themeProvider),
        ChangeNotifierProvider(create: (context) => AppLanguageProvider()),
        ChangeNotifierProvider(create: (context) => BackendServerProvider()),
        ChangeNotifierProvider(create: (context) => ProfileProvider()),
        ChangeNotifierProvider(create: (context) => FicheClientProvider()),
        ChangeNotifierProvider.value(value: authProvider),
        // Notification Provider - depends on AuthProvider for phone number
        ChangeNotifierProvider(
          create: (context) {
            final authProvider = context.read<AuthProvider>();
            final backendProvider = context.read<BackendServerProvider>();
            // Construct full backend server URL
            final backendUrl = backendProvider.backendUrl;
            final backendPort = backendProvider.backendPort;
            final useHttps = backendProvider.useHttps;
            final protocol = useHttps ? 'https' : 'http';
            final backendServer = '$protocol://$backendUrl:$backendPort';
            final storage = NotificationStorage();
            final repository = NotificationRepository(
              'wss://${build_info.notifsUrl}/mqtt',
              authProvider.currentPhoneNumber ?? '',
              storage,
            );
            final provider = NotificationProvider(repository, storage);
            // Connect to MQTT after login
            if (authProvider.isAuthenticated &&
                authProvider.currentPhoneNumber != null) {
              provider.connect(backendServer, authProvider.currentPhoneNumber!);
            }
            return provider;
          },
        ),
        // Reclamation Provider
        ChangeNotifierProvider(
          create: (context) {
            final repository = ReclamationRepository();
            final authProvider = context.read<AuthProvider>();
            return ReclamationProvider(repository, authProvider: authProvider);
          },
        ),
        // Account Dashboard Provider - shared across all screens
        ChangeNotifierProvider(
          create: (context) {
            final provider = AccountDashboardProvider();
            return provider;
          },
        ),
      ],
      child: Consumer2<DashboardThemeProvider, AppLanguageProvider>(
        builder: (context, dashboardThemeProvider, appLanguageProvider, child) {
          // Update theme helper with current theme mode
          //ThemeHelper().setThemeMode(dashboardThemeProvider.isDarkMode);
          ThemeHelper().setThemeMode(false);
          final lightTheme = ThemeHelper().themeData();
          ThemeHelper().setThemeMode(true);
          final darkTheme = ThemeHelper().themeData();
          ThemeHelper().setThemeMode(dashboardThemeProvider.isDarkMode);

          // Get current locale from provider
          final currentLocale = appLanguageProvider.getCurrentLocale();
          return MaterialApp(
            navigatorKey: NavigatorService.navigatorKey,
            debugShowCheckedModeBanner: false,
            title: 'Millime',
            theme: lightTheme,
            darkTheme: darkTheme,
            themeMode: dashboardThemeProvider.isDarkMode
                ? ThemeMode.dark
                : ThemeMode.light,
            initialRoute: seenOnboarding
                ? AppRoutes.loginPassPinScreen
                : AppRoutes.onboardingScreen,
            routes: AppRoutes.routes,
            locale: currentLocale,
            supportedLocales: [
              const Locale('fr'), // French (Tunisia)
              const Locale('en'), // English (US)
              const Locale('ar'), // Arabic (Tunisia)
            ],
            localizationsDelegates: const [
              AppLocalizationDelegate(),
              GlobalMaterialLocalizations.delegate,
              GlobalCupertinoLocalizations.delegate,
              GlobalWidgetsLocalizations.delegate,
            ],
            localeResolutionCallback: (locale, supportedLocales) {
              for (var supportedLocale in supportedLocales) {
                if (supportedLocale.languageCode == locale?.languageCode) {
                  return supportedLocale;
                }
              }
              return supportedLocales.first;
            },
            builder: (context, child) {
              context.watch<DashboardThemeProvider>();
              // Determine text direction based on current locale
              final isRTL =
                  Localizations.localeOf(context).languageCode == 'ar';
              return Directionality(
                textDirection: isRTL ? TextDirection.rtl : TextDirection.ltr,
                child: Sizer(
                  builder: (context, orientation, deviceType) {
                    return child ?? const SizedBox.shrink();
                  },
                ),
              );
            },
          );
        },
      ),
    );
  }
}
