import 'package:flutter/material.dart';
import 'package:millime/features/account_dashboard_screen/widgets/services_widgets/service_carousel_section.dart';
import 'package:millime/localizationMillime/localization/app_localization.dart';
import 'package:millime/theme/provider/dashboard_theme_provider.dart';
import 'package:millime/widgets/app_bar/custom_home_app_bar.dart';
import 'package:millime/widgets/bottom_app_bar/bottom_nav_bar_v2.dart';
import '../../core/app_export.dart';
import '../../core/build_info.dart' as build_info;
import '../../core/providers/notification_provider.dart';
import '../../widgets/custom_icon_button.dart';
import 'provider/account_dashboard_provider.dart';
import 'widgets/transaction_item_widget.dart';
import '../../enrol/transactions_list_screen/widgets/reclamation_details_dialog.dart';

class AccountDashboardScreen extends StatefulWidget {
  const AccountDashboardScreen({super.key});

  static Widget builder(BuildContext context) {
    // Use the app-level provider from MultiProvider in main.dart
    return const AccountDashboardScreen();
  }

  @override
  State<AccountDashboardScreen> createState() => _AccountDashboardScreenState();
}

class _AccountDashboardScreenState extends State<AccountDashboardScreen> {
  bool _isFirstBuild = true;
  bool _wasPaused = false;

  @override
  void initState() {
    super.initState();
    WidgetsBinding.instance.addPostFrameCallback((_) async {
      context.read<AccountDashboardProvider>().initialize(context);
      // Load notifications from the new notification system
      final notificationProvider = context.read<NotificationProvider>();
      await notificationProvider.refresh();

      // NEW: Register dashboard callbacks for real-time updates
      _registerNotificationCallbacks();

      // Connect to MQTT if not already connected
      _ensureMqttConnection(notificationProvider);
    });
  }

  /// NEW: Register notification callbacks for real-time dashboard updates
  void _registerNotificationCallbacks() {
    final notificationProvider = context.read<NotificationProvider>();
    final dashboardProvider = context.read<AccountDashboardProvider>();

    notificationProvider.setDashboardCallbacks(
      onBalanceUpdate: (newBalance) async {
        debugPrint('[AccountDashboardScreen] Balance update received');
        await dashboardProvider.syncDashboard();
      },
      onTransactionReceived: (transactionData) async {
        debugPrint('[AccountDashboardScreen] Transaction received');
        await dashboardProvider.syncDashboard();
      },
    );
  }

  /// Ensure MQTT connection is established when dashboard loads
  /// This handles the case where connection wasn't established at app startup
  Future<void> _ensureMqttConnection(
    NotificationProvider notificationProvider,
  ) async {
    // Check if already connected
    if (notificationProvider.isConnected) {
      debugPrint('[AccountDashboardScreen] MQTT already connected');
      return;
    }

    final authProvider = context.read<AuthProvider>();
    final userTel = authProvider.currentPhoneNumber;

    if (userTel == null || userTel.isEmpty) {
      debugPrint(
        '[AccountDashboardScreen] Cannot connect MQTT: no phone number',
      );
      return;
    }

    try {
      // Use the same pattern as main.dart - build the MQTT URL from build_info
      final mqttHost = build_info.notifsUrl;

      debugPrint(
        '[AccountDashboardScreen] Connecting to MQTT broker: wss://$mqttHost/mqtt',
      );
      await notificationProvider.connect('wss://$mqttHost/mqtt', userTel);
      debugPrint('[AccountDashboardScreen] MQTT connected successfully');
    } catch (e) {
      debugPrint('[AccountDashboardScreen] MQTT connection failed: $e');
    }
  }

  @override
  void didChangeDependencies() {
    super.didChangeDependencies();

    // Track if this is the first build or returning from another screen
    // Refresh data when returning to this screen
    debugPrint(
      '[DEBUG] AccountDashboardScreen didChangeDependencies, _isFirstBuild=$_isFirstBuild, _wasPaused=$_wasPaused',
    );

    if (_isFirstBuild) {
      _isFirstBuild = false;
    } else if (_wasPaused) {
      // Only refresh if we were paused (navigated away and returned)
      debugPrint('[DEBUG] Refreshing dashboard data after returning');
      context.read<AccountDashboardProvider>().refresh();
      // Also refresh avatar when returning (in case profile was updated)
      context.read<AccountDashboardProvider>().refreshAvatarImmediately();
      // Also refresh notifications when returning
      context.read<NotificationProvider>().refresh();
      _wasPaused = false;
    }
  }

  @override
  void deactivate() {
    // Mark that we were paused when leaving the screen
    _wasPaused = true;
    super.deactivate();
  }

  @override
  Widget build(BuildContext context) {
    //rebuild when the theme changes without wrapping in a Consumer
    context.watch<DashboardThemeProvider>();
    context.watch<AuthProvider>();

    final unreadNotifCount = Provider.of<NotificationProvider>(
      context,
      listen: true,
    ).unreadCount;
    return Scaffold(
      backgroundColor: appTheme.backgroundColor,
      appBar: CustomHomeAppBar(unreadNotificationsCount: unreadNotifCount),
      body: Consumer<AccountDashboardProvider>(
        builder: (context, provider, child) {
          return RefreshIndicator(
            onRefresh: () => provider.refresh(),
            color: appTheme.blue_gray_900,
            child: SingleChildScrollView(
              padding: EdgeInsets.symmetric(horizontal: 20.h),
              child: Column(
                crossAxisAlignment: CrossAxisAlignment.start,
                children: [
                  //SizedBox(height: 12.h),
                  _buildBalanceCard(context, provider),
                  SizedBox(height: 12.h),

                  ServiceCarouselSection(provider: provider),
                  SizedBox(height: 08.h),
                  _buildPaymentsSection(context, provider),
                  SizedBox(height: 14.h),
                  _buildTransactionsSection(context, provider),
                  SizedBox(height: 20.h),
                ],
              ),
            ),
          );
        },
      ),
      bottomNavigationBar: const BottomAppBarV2(),
      floatingActionButton: _buildFloatingActionButton(),
      floatingActionButtonLocation: FloatingActionButtonLocation.centerDocked,
    );
  }

  Widget _buildBalanceCard(
    BuildContext context,
    AccountDashboardProvider provider,
  ) {
    // Get current text direction based on language
    final isRtl = AppLocalization.of().locale.languageCode == 'ar';
    final textDirection = isRtl ? TextDirection.rtl : TextDirection.ltr;

    return Container(
      width: double.infinity,
      padding: EdgeInsetsDirectional.only(
        top: 20,
        bottom: 40,
        end: 30,
        start: 40,
      ),
      margin: EdgeInsetsDirectional.only(top: 1, end: 2.h),
      decoration: BoxDecoration(
        borderRadius: BorderRadius.circular(20.h),
        gradient: LinearGradient(
          begin: Alignment(0.34, -0.94),
          end: Alignment(-0.34, 0.94),
          colors: [Color(0xFF156778), Color(0xFF228E91)],
        ),
      ),
      child: Column(
        crossAxisAlignment: CrossAxisAlignment.center,
        children: [
          Row(
            mainAxisAlignment: MainAxisAlignment.spaceBetween,
            textDirection: textDirection,
            children: [
              Text(
                'key_solde'.tr,
                style: TextStyleHelper.instance.title16MediumManrope,
              ),
              CustomIconButton(
                height: 30,

                text: 'key_par_defaut'.tr,
                leftIcon: ImageConstant.imgWalletoutline,
                backgroundColor: appTheme.color26FFFF,
                textColor: appTheme.white_A700,
                borderRadius: 12.h,
                padding: EdgeInsets.symmetric(vertical: 2.h, horizontal: 10.h),
                onPressed: () {
                  context
                      .read<AccountDashboardProvider>()
                      .onDefaultButtonPressed();
                },
              ),
            ],
          ),
          SizedBox(height: 22.h),
          Row(
            mainAxisAlignment: MainAxisAlignment.center,
            crossAxisAlignment: CrossAxisAlignment.end,
            textDirection: textDirection,
            children: [
              // Balance content (amount + currency always together)
              Directionality(
                textDirection:
                    TextDirection.ltr, // Force LTR for number display
                child: Row(
                  crossAxisAlignment: CrossAxisAlignment.end,
                  children: [
                    if (provider.accountDashboardModel.isBalanceHidden ??
                        false) ...[
                      Text(
                        '...',
                        style: TextStyleHelper.instance.headline30MediumDMSans,
                      ),
                      Text(
                        '... ',
                        style: TextStyleHelper.instance.headline30MediumDMSans,
                      ),
                    ] else ...[
                      // In RTL, currency code should come before the amount
                      if (isRtl) ...[
                        Text(
                          '${provider.accountDashboardModel.currencyCode ?? 'TND'} ',
                          style:
                              TextStyleHelper.instance.headline30MediumDMSans,
                        ),
                        Text(
                          provider.accountDashboardModel.balance
                                  ?.toString()
                                  .split('.')[0] ??
                              '0',
                          style:
                              TextStyleHelper.instance.display42SemiBoldDMSans,
                        ),
                        Text(
                          ',${provider.accountDashboardModel.balance?.toStringAsFixed(3).split('.')[1] ?? '000'}',
                          style:
                              TextStyleHelper.instance.headline30MediumDMSans,
                        ),
                      ] else ...[
                        // In LTR, amount first then currency
                        Text(
                          provider.accountDashboardModel.balance
                                  ?.toString()
                                  .split('.')[0] ??
                              '0',
                          style:
                              TextStyleHelper.instance.display42SemiBoldDMSans,
                        ),
                        Padding(
                          padding: EdgeInsetsDirectional.only(bottom: 2.h),
                          child: Text(
                            ',${provider.accountDashboardModel.balance?.toStringAsFixed(3).split('.')[1] ?? '000'} ${provider.accountDashboardModel.currencyCode ?? 'TND'}',
                            style:
                                TextStyleHelper.instance.headline30MediumDMSans,
                          ),
                        ),
                      ],
                    ],
                  ],
                ),
              ),
              // Eye icon
              Padding(
                padding: EdgeInsetsDirectional.only(start: 14.h, bottom: 18.h),
                child: GestureDetector(
                  onTap: () {
                    context
                        .read<AccountDashboardProvider>()
                        .toggleBalanceVisibility();
                  },
                  child: Icon(
                    (provider.accountDashboardModel.isBalanceHidden ?? false)
                        ? Icons.visibility_off
                        : Icons.visibility,
                    color: appTheme.white_A700,
                    size: 22.h,
                  ),
                ),
              ),
            ],
          ),
        ],
      ),
    );
  }

  Widget _buildPaymentsSection(
    BuildContext context,
    AccountDashboardProvider provider,
  ) {
    return Column(
      crossAxisAlignment: CrossAxisAlignment.start,
      children: [
        Text(
          'lbl_paiements'.tr,
          style: TextStyleHelper.instance.title16BoldManrope,
        ),
        SizedBox(height: 14.h),
        Row(
          spacing: 12.h,
          children: [
            Expanded(
              child: GestureDetector(
                onTap: () {
                  context
                      .read<AccountDashboardProvider>()
                      .onScanQRCodePressed();
                },
                child: Container(
                  padding: EdgeInsets.all(20.h),
                  decoration: BoxDecoration(
                    borderRadius: BorderRadius.circular(20.h),
                    gradient: LinearGradient(
                      begin: Alignment(0.34, -0.94),
                      end: Alignment(-0.34, 0.94),
                      colors: [appTheme.cyan_900, appTheme.teal_400],
                    ),
                  ),
                  child: Row(
                    mainAxisAlignment: MainAxisAlignment.center,
                    spacing: 14.h,
                    crossAxisAlignment: CrossAxisAlignment.center,
                    children: [
                      Padding(
                        padding: EdgeInsets.zero,
                        child: CustomImageView(
                          imagePath: ImageConstant.imgQrcode,
                          height: 24.h,
                          width: 24.h,
                          color: appTheme.onPrimary,
                        ),
                      ),
                      Padding(
                        padding: EdgeInsets.zero,
                        child: Text(
                          'key_scan_qrcode'.tr,
                          style: TextStyleHelper.instance.body12SemiBoldInter
                              .copyWith(color: appTheme.white_A700),
                        ),
                      ),
                    ],
                  ),
                ),
              ),
            ),
            Expanded(
              child: GestureDetector(
                onTap: () {
                  context
                      .read<AccountDashboardProvider>()
                      .onBillsServicesPressed();
                },
                child: Container(
                  padding: EdgeInsets.all(20.h),
                  decoration: BoxDecoration(
                    borderRadius: BorderRadius.circular(20.h),
                    color: appTheme.cyan_200_16,
                    border: Border.all(color: appTheme.gray_900, width: 1),
                  ),
                  child: Row(
                    mainAxisAlignment: MainAxisAlignment.center,
                    spacing: 16.h,
                    crossAxisAlignment: CrossAxisAlignment.center,
                    children: [
                      CustomImageView(
                        imagePath: ImageConstant.imgFileDocumentM,
                        height: 24.h,
                        width: 24.h,
                        color: appTheme.gray_900,
                      ),
                      Text(
                        'key_fac_ser'.tr,
                        style: TextStyleHelper.instance.body12RegularDMSans
                            .copyWith(
                              fontWeight: FontWeight.bold,
                              color: appTheme.gray_900,
                            ),
                      ),
                    ],
                  ),
                ),
              ),
            ),
          ],
        ),
      ],
    );
  }

  Widget _buildTransactionsSection(
    BuildContext context,
    AccountDashboardProvider provider,
  ) {
    return Column(
      children: [
        Padding(
          padding: EdgeInsets.symmetric(horizontal: 2.h),
          child: Row(
            mainAxisAlignment: MainAxisAlignment.spaceBetween,
            children: [
              Text(
                'lbl_transactions'.tr,
                style: TextStyleHelper.instance.title16BoldManrope,
              ),
              GestureDetector(
                onTap: () {
                  context
                      .read<AccountDashboardProvider>()
                      .onSeeMoreTransactionsPressed();
                },
                child: Text(
                  'lbl_voir_plus'.tr,
                  style: TextStyleHelper.instance.body15SemiBoldManrope
                      .copyWith(fontWeight: FontWeight.normal),
                ),
              ),
            ],
          ),
        ),
        SizedBox(height: 12.h),
        Container(
          width: double.infinity,
          padding: EdgeInsets.all(16.h),
          decoration: BoxDecoration(
            color: appTheme.surfaceColor,
            borderRadius: BorderRadius.circular(12.h),
            boxShadow: [
              BoxShadow(
                color: appTheme.cyan_50_19,
                offset: Offset(0, 4),
                blurRadius: 15,
              ),
            ],
          ),
          child: Column(
            children:
                provider.accountDashboardModel.transactionItems?.map((
                  transactionItem,
                ) {
                  int index = provider.accountDashboardModel.transactionItems!
                      .indexOf(transactionItem);
                  return Column(
                    children: [
                      TransactionItemWidget(
                        transactionItem: transactionItem,
                        onTap: () {
                          final provider = context
                              .read<AccountDashboardProvider>();

                          // Check if this is a RECLAM transaction item
                          if (transactionItem.typeOpCode == 'RECLAM') {
                            // Show reclamation details dialog
                            // First try to find by transactionRef, then by name (reclamation number)
                            var reclamation = provider
                                .getReclamationByTransactionRef(
                                  transactionItem.transactionRef,
                                );
                            reclamation ??= provider.getReclamationByReclamNo(
                              transactionItem.name,
                            );

                            if (reclamation != null) {
                              ReclamationDetailsDialog.show(
                                context,
                                reclamation,
                              );
                            }
                          } else {
                            // Show receipt for all transactions (claimed or not)
                            provider.onTransactionItemTap(transactionItem);
                          }
                        },
                      ),
                      if (index <
                          (provider
                                  .accountDashboardModel
                                  .transactionItems!
                                  .length -
                              1)) ...[
                        SizedBox(height: 8.h),
                        Container(
                          height: 1.h,
                          width: double.infinity,
                          color: appTheme.gray_200,
                        ),
                        SizedBox(height: 8.h),
                      ],
                    ],
                  );
                }).toList() ??
                [],
          ),
        ),
      ],
    );
  }

  Widget _buildFloatingActionButton() {
    return Consumer<AccountDashboardProvider>(
      builder: (context, provider, child) {
        return GestureDetector(
          onTap: () {
            provider.onFabTapped();
          },
          child: Container(
            height: 56.h,
            width: 60.h,
            decoration: BoxDecoration(
              gradient: LinearGradient(
                begin: Alignment.topLeft,
                end: Alignment.bottomRight,
                colors: [appTheme.teal_300, appTheme.cyan_900],
              ),
              borderRadius: BorderRadius.circular(12.h),
              boxShadow: [
                BoxShadow(
                  color: appTheme.color8C0000,
                  blurRadius: 8.h,
                  offset: Offset(1, 5),
                ),
              ],
            ),
            child: Center(
              child: CustomImageView(
                imagePath: ImageConstant.imgIconsGrid,
                height: 28.h,
                width: 28.h,
              ),
            ),
          ),
        );
      },
    );
  }
}
