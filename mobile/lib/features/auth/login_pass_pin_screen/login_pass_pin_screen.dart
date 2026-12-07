import 'package:confetti/confetti.dart';
import 'package:flutter/material.dart';
import 'package:flutter/services.dart';
import 'package:millime/enrol/millime_settings/millime_settings.dart';
import 'package:millime/features/auth/login_pass_pin_screen/provider/login_pass_pin_provider.dart';
import 'package:millime/features/auth/login_pass_pin_screen/widgets/custom_button.dart';
import 'package:millime/core/app_export.dart';
import 'package:millime/localizationMillime/localization/app_localization.dart';
import 'package:millime/providers/app_language_provider.dart';
import 'package:millime/widgets/custom_text_form_field.dart';

/// Responsive design constants based on Figma design (375x812)
const double kScreenPadding = 12.0;
const double kSectionSpacing = 8.0;
const double kTouchTargetMin = 48.0;
const double kTouchTargetAbsolute = 44.0;
const double kInputFieldHeight = 56.0;
const double kPinDigitWidth = 45.0;
const double kPinDigitHeight = 48.0;
const double kKeypadButtonSize = 72.0;
const double kToggleButtonHeight = 48.0;
const double kPrimaryButtonHeight = 50.0;
const double kPrimaryButtonBorderRadius = 28.0;

class LoginPassPinScreen extends StatefulWidget {
  static Widget builder(BuildContext context) {
    return ChangeNotifierProvider<LoginPassPinProvider>(
      create: (context) => LoginPassPinProvider(),
      child: const LoginPassPinScreen(),
    );
  }

  const LoginPassPinScreen({super.key});

  @override
  State<LoginPassPinScreen> createState() => _LoginPassPinScreenState();
}

class _LoginPassPinScreenState extends State<LoginPassPinScreen> {
  bool _isPinMode = false; // Default to password mode
  String _pin = "";
  bool _obscurePassword = true;
  final TextEditingController _phoneController = TextEditingController();
  final TextEditingController _passwordController = TextEditingController();
  List<String> keys = [
    '7',
    '0',
    '4',
    '9',
    '2',
    '8',
    '6',
    '3',
    '5',
    'X',
    '1',
    '✓',
  ];
  LoginPassPinProvider? _provider;
  late ConfettiController _confettiController;

  void _onKeypadTap(String value) {
    _provider?.clearErrors();

    if (value == 'X') {
      if (_pin.isNotEmpty) {
        _pin = _pin.substring(0, _pin.length - 1);
      }
    } else if (value == '✓') {
      _provider?.updateAndValidatePin(_pin);
      _provider?.handleLogin(context);
      _pin = '';
    } else {
      if (_pin.length < 6) {
        _pin += value;
        _provider?.clearErrors();
      }
    }

    _provider?.updatePin(_pin);
    setState(() {});
  }

  @override
  void initState() {
    super.initState();
    _confettiController = ConfettiController(
      duration: const Duration(seconds: 2),
    );
    WidgetsBinding.instance.addPostFrameCallback((_) {
      _provider = context.read<LoginPassPinProvider>();
      _provider?.setAuthMode("password");
      _provider?.initialize(context);
      keys = shuffleExceptIndices(keys1, [9, 11]);
      // Play confetti
      _confettiController.play();
    });
  }

  @override
  void dispose() {
    _confettiController.dispose();
    _phoneController.dispose();
    _passwordController.dispose();

    super.dispose();
  }

  @override
  Widget build(BuildContext context) {
    return Scaffold(
      backgroundColor: appTheme.white_A700,
      //appBar: _buildAppBar(),
      appBar: AppBar(
        backgroundColor: appTheme.white_A700,
        foregroundColor: appTheme.black_900,
      ),
      drawer: MillimeSettings(),
      body: SafeArea(
        child: Column(
          children: [
            Expanded(
              child: SingleChildScrollView(
                padding: EdgeInsets.symmetric(horizontal: kScreenPadding.h),
                child: Consumer<LoginPassPinProvider>(
                  builder: (context, provider, child) {
                    return Column(
                      crossAxisAlignment: CrossAxisAlignment.start,
                      mainAxisSize: MainAxisSize.min,
                      children: [
                        _buildLogoSection(),
                        Consumer<AppLanguageProvider>(
                          builder: (context, langProvider, _) {
                            // if (!langProvider.languageWasChanged) {
                            //   return const SizedBox.shrink();
                            // }
                            return Stack(
                              children: [
                                Column(
                                  children: [
                                    SizedBox(height: 8.h),
                                    Container(
                                      width: double.infinity,
                                      padding: EdgeInsets.symmetric(
                                        horizontal: 16.h,
                                        vertical: 12.h,
                                      ),
                                      decoration: BoxDecoration(
                                        color: appTheme.primaryColor.withValues(
                                          alpha: 0.08,
                                        ),
                                        borderRadius: BorderRadius.circular(
                                          12.h,
                                        ),
                                        border: Border.all(
                                          color: appTheme.primaryColor
                                              .withValues(alpha: 0.2),
                                          width: 1.h,
                                        ),
                                      ),
                                      child: Text(
                                        "key_welcome".tr,
                                        textAlign: TextAlign.center,
                                        style: TextStyleHelper
                                            .instance
                                            .headline30MediumDMSans
                                            .copyWith(
                                              color: appTheme.primaryColor,
                                              fontSize: 20.fSize,
                                              fontWeight: FontWeight.w600,
                                            ),
                                      ),
                                    ),
                                  ],
                                ),
                                Align(
                                  alignment: Alignment.center,
                                  child: ConfettiWidget(
                                    confettiController: _confettiController,
                                    blastDirectionality:
                                        BlastDirectionality.explosive,
                                    shouldLoop: false,
                                    colors: [
                                      const Color.fromARGB(255, 238, 255, 0),
                                      const Color(0xFF6BA8B8),
                                      const Color(0xFFF98600),
                                      const Color(0xFF52D1C6),
                                    ],
                                    numberOfParticles: 50,
                                    //gravity: 0.3,
                                    minimumSize: const Size(10, 5),
                                    maximumSize: const Size(15, 7),
                                  ),
                                ),
                              ],
                            );
                          },
                        ),

                        SizedBox(height: 10.h),
                        _buildPhoneInputSection(provider),
                        SizedBox(height: kSectionSpacing.h),
                        if (provider.isPhoneNumberValid &&
                            (provider.bAccountExists ?? false))
                          _buildToggleSection(provider),
                        SizedBox(height: kSectionSpacing.h),
                        if (provider.isPhoneNumberValid &&
                            (provider.bAccountExists ?? false))
                          _buildConditionalContent(provider),
                        SizedBox(height: 15.h),
                        Padding(
                          padding: const EdgeInsets.symmetric(vertical: 10),
                          child: SizedBox(
                            width: double.infinity,
                            height: 40.h,
                            child: CustomButton(
                              signup: true,
                              label: "key_register".tr,
                              icon: Icons.app_registration,
                              redirect: () {
                                NavigatorService.pushNamed(
                                  AppRoutes.termsConditionsScreenV2,
                                );
                              },
                            ),
                          ),
                        ),
                      ],
                    );
                  },
                ),
              ),
            ),
          ],
        ),
      ),
    );
  }

  /// AppBar with proper styling and system UI overlay
  PreferredSizeWidget _buildAppBar() {
    return AppBar(
      backgroundColor: appTheme.backgroundColor,
      elevation: 0,
      leading: IconButton(
        icon: Icon(Icons.menu, color: appTheme.primaryColor, size: 24.h),
        onPressed: () {
          NavigatorService.pushNamed(AppRoutes.millimeSettingsScreen);
        },
        constraints: BoxConstraints(
          minWidth: kTouchTargetMin.h,
          minHeight: kTouchTargetMin.h,
        ),
        splashRadius: 24.h,
        tooltip: 'Menu',
      ),
      systemOverlayStyle: SystemUiOverlayStyle(
        statusBarColor: appTheme.backgroundColor,
        statusBarIconBrightness: Brightness.dark,
      ),
    );
  }

  /// Logo section with responsive dimensions
  Widget _buildLogoSection() {
    return Center(
      child: Column(
        children: [
          CustomImageView(
            imagePath: ImageConstant.imgMillimeLogo,
            height: 60.h,
            width: 130.h,
          ),
          SizedBox(height: 6.h),
        ],
      ),
    );
  }

  /// Phone input section with semantic colors and proper styling
  Widget _buildPhoneInputSection(LoginPassPinProvider provider) {
    return Column(
      crossAxisAlignment: CrossAxisAlignment.start,
      children: [
        _buildPhoneTextField(provider),
        if (!(provider.bAccountExists ?? true) &&
            provider.errorMessage != null &&
            provider.errorMessage!.isNotEmpty)
          SizedBox(height: 10),

        if (!(provider.bAccountExists ?? true) &&
            provider.errorMessage != null &&
            provider.errorMessage!.isNotEmpty)
          _buildErrorMessage(provider, big: true, maxLines: 2),
      ],
    );
  }

  /// Phone number text field with prefix and responsive sizing
  Widget _buildPhoneTextField(LoginPassPinProvider provider) {
    return Focus(
      onFocusChange: (hasfocus) async {
        provider.clearErrors();
        if (!hasfocus) {
          String userTel = _phoneController.text;
          provider.updatePhoneNumber(userTel);
          // Don't call API if phone is empty or not valid
          if (userTel.isEmpty || userTel.length < 8) {
            debugPrint(
              'LoginPassPinScreen: Phone number is empty or invalid, skipping API call',
            );
            return;
          }

          dynamic compte;
          try {
            compte = await provider.getCompteByTelGestionPlus(userTel, context);
            debugPrint(compte == null ? "No account found" : "Account found");
            provider.updatePhoneNumber(userTel);

            // Auto-focus PIN tab if user has PIN, otherwise default to password
            if (compte != null)
              // ignore: curly_braces_in_flow_control_structures
              if (provider.hasPinAvailable) {
                debugPrint(
                  'LoginPassPinScreen: User has PIN, auto-focusing PIN tab',
                );
                setState(() {
                  _isPinMode = true;
                });
                provider.setAuthMode("pin");
              } else {
                debugPrint(
                  'LoginPassPinScreen: User has no PIN, defaulting to password',
                );
                setState(() {
                  _isPinMode = false;
                });
                provider.setAuthMode("password");
              }
          } catch (e) {
            debugPrint('LoginPassPinScreen : Error fetching account : $e');
          }
        }
      },

      child: CustomTextFormField(
        controller: _phoneController,
        textStyle: TextStyleHelper.instance.body14RegularSyne.copyWith(
          color: appTheme.onBackground,
          fontSize: 14.fSize,
        ),
        hintText: "key_entrer_num_tel".tr,
        hintStyle: TextStyleHelper.instance.body14RegularSyne.copyWith(
          color: appTheme.onSurfaceVariant,
          fontSize: 14.fSize,
        ),
        prefix: Directionality(
          textDirection: TextDirection
              .ltr, // Always keep +216 on the left for LTR, right for RTL
          child: Builder(
            builder: (context) {
              final isRtl = Directionality.of(context) == TextDirection.rtl;
              return Container(
                padding: EdgeInsets.symmetric(horizontal: 12.h),
                constraints: BoxConstraints(maxHeight: kInputFieldHeight.h),
                child: Row(
                  mainAxisSize: MainAxisSize.min,
                  children: isRtl
                      ? [
                          Container(
                            width: 1.h,
                            height: 24.h,
                            color: appTheme.borderColor,
                          ),
                          SizedBox(width: 8.h),
                          Text(
                            '+216',
                            style: TextStyleHelper
                                .instance
                                .body14SemiBoldManrope
                                .copyWith(
                                  color: appTheme.onSurface,
                                  fontSize: 14.fSize,
                                ),
                          ),
                        ]
                      : [
                          Text(
                            '+216',
                            style: TextStyleHelper
                                .instance
                                .body14SemiBoldManrope
                                .copyWith(
                                  color: appTheme.onSurface,
                                  fontSize: 14.fSize,
                                ),
                          ),
                          SizedBox(width: 8.h),
                          Container(
                            width: 1.h,
                            height: 24.h,
                            color: appTheme.borderColor,
                          ),
                        ],
                ),
              );
            },
          ),
        ),
        prefixConstraints: BoxConstraints(maxHeight: kInputFieldHeight.h),
        contentPadding: EdgeInsets.symmetric(horizontal: 16.h, vertical: 18.h),
        borderDecoration: OutlineInputBorder(
          borderRadius: BorderRadius.circular(12.h),
          borderSide: BorderSide(color: appTheme.borderColor, width: 1.5.h),
        ),
        errorText: provider.phoneNumberError,
        errorStyle: TextStyleHelper.instance.body14RegularSyne.copyWith(
          color: appTheme.errorColor,
          fontSize: 12.fSize,
        ),
        textInputType: TextInputType.phone,
        inputFormatters: [
          FilteringTextInputFormatter.digitsOnly,
          LengthLimitingTextInputFormatter(8),
        ],
        onChanged: (value) {
          _onPhoneNumberChanged(value, provider);
        },
      ),
    );
  }

  /// Handle phone number change - clear password and update provider
  void _onPhoneNumberChanged(String value, LoginPassPinProvider provider) {
    provider.updatePhoneNumber(value);
    provider.clearPassword();
    _passwordController.clear();
  }

  /// Error message display
  Widget _buildErrorMessage(
    LoginPassPinProvider provider, {
    bool big = false,
    int maxLines = 1,
  }) {
    final errorMessage = provider.errorMessage;
    if (errorMessage == null || errorMessage.isEmpty) {
      return const SizedBox.shrink();
    }

    debugPrint('LoginPassPinScreen: Building error message: "$errorMessage"');
    debugPrint(
      'LoginPassPinScreen: Error message length: ${errorMessage.length}',
    );

    return Container(
      constraints: BoxConstraints(
        minWidth: 0, // Allow container to shrink
        maxWidth: double.infinity, // Allow container to expand
      ),
      padding: EdgeInsets.symmetric(horizontal: 6.h, vertical: 2.h),
      decoration: BoxDecoration(
        color: appTheme.errorContainer,
        borderRadius: BorderRadius.circular(6.h),
        border: Border.all(
          color: appTheme.errorColor.withValues(alpha: 0.5),
          width: 1.h,
        ),
      ),
      child: Row(
        mainAxisSize: MainAxisSize.min,
        crossAxisAlignment: CrossAxisAlignment.start,
        children: [
          Icon(Icons.error_outline, color: appTheme.errorColor, size: 14.h),
          SizedBox(width: 4.h),
          Expanded(
            // Use Expanded instead of Flexible for better constraint handling
            child: Text(
              errorMessage,
              style: TextStyleHelper.instance.label11MediumInter.copyWith(
                color: appTheme.errorColor,
                fontSize: big ? 14.fSize : 11.fSize,
              ),
              overflow: TextOverflow.ellipsis,
              maxLines: maxLines,
            ),
          ),
        ],
      ),
    );
  }

  /// Toggle section for switching between PIN and password modes
  Widget _buildToggleSection(LoginPassPinProvider provider) {
    return Column(
      crossAxisAlignment: CrossAxisAlignment.start,
      children: [
        SizedBox(
          height: 24.h, // Fixed height for consistency
          child: Row(
            crossAxisAlignment: CrossAxisAlignment.center,
            children: [
              Text(
                "key_choix_meth_recup".tr,
                style: TextStyleHelper.instance.body14RegularSyne.copyWith(
                  color: appTheme.onSurfaceVariant,
                ),
              ),
            ],
          ),
        ),
        SizedBox(height: 8.h),
        _buildToggleButtons(),
      ],
    );
  }

  /// Toggle buttons with proper touch targets and visual states
  Widget _buildToggleButtons() {
    final bool pinDisabled = !(_provider?.hasPinAvailable ?? false);

    return Container(
      height: kToggleButtonHeight.h,
      decoration: BoxDecoration(
        color: appTheme.surfaceColor,
        borderRadius: BorderRadius.circular(28.h),
        border: Border.all(color: appTheme.borderColor),
      ),
      child: Row(
        children: [
          Expanded(
            child: _buildToggleButton(
              text: "key_pin_millime".tr,
              isActive: _isPinMode,
              isDisabled: pinDisabled,
              onTap: pinDisabled
                  ? () {}
                  : () {
                      setState(() => _isPinMode = true);
                      _provider?.setAuthMode("pin");
                    },
            ),
          ),
          Expanded(
            child: _buildToggleButton(
              text: "key_mdp_millime".tr,
              isActive: !_isPinMode,
              isDisabled: false,
              onTap: () {
                setState(() => _isPinMode = false);
                _provider?.setAuthMode("password");
              },
            ),
          ),
        ],
      ),
    );
  }

  /// Individual toggle button with animation and proper styling
  Widget _buildToggleButton({
    required String text,
    required bool isActive,
    required VoidCallback onTap,
    bool isDisabled = false,
  }) {
    return Material(
      color: Colors.transparent,
      child: InkWell(
        onTap: isDisabled ? null : onTap,
        borderRadius: BorderRadius.circular(28.h),
        overlayColor: WidgetStateProperty.all(
          appTheme.primaryColor.withValues(alpha: 0.1),
        ),
        child: AnimatedContainer(
          duration: const Duration(milliseconds: 200),
          alignment: Alignment.center,
          decoration: BoxDecoration(
            color: isDisabled
                ? appTheme.disabledColor.withValues(alpha: 0.3)
                : (isActive ? appTheme.primaryColor : Colors.transparent),
            borderRadius: BorderRadius.circular(28.h),
          ),
          child: Text(
            text,
            style: TextStyleHelper.instance.body14SemiBoldManrope.copyWith(
              color: isDisabled
                  ? appTheme.disabledColor
                  : (isActive ? appTheme.onPrimary : appTheme.onSurface),
              fontSize: 14.fSize,
            ),
          ),
        ),
      ),
    );
  }

  /// Conditional content based on selected mode (PIN or Password)
  Widget _buildConditionalContent(LoginPassPinProvider provider) {
    return _isPinMode
        ? _buildPinModeContent()
        : _buildPasswordModeContent(provider);
  }

  /// PIN mode content with responsive PIN display and keypad
  /// Note: PIN authentication is not yet implemented
  Widget _buildPinModeContent() {
    return Column(
      crossAxisAlignment: CrossAxisAlignment.start,
      children: [
        Text(
          "key_saisi_pin".tr,
          textAlign: TextAlign.left,
          style: TextStyleHelper.instance.body14RegularSyne.copyWith(
            color: appTheme.onSurfaceVariant,
          ),
        ),
        SizedBox(height: 10.h),
        _buildPinDisplay(),
        SizedBox(height: 10.h),
        SizedBox(
          height: 24.h, // Fixed height to prevent layout shifts
          child: Row(
            children: [
              if (_provider?.errorMessage != null &&
                  _provider!.errorMessage!.isNotEmpty)
                Expanded(
                  child: Align(
                    alignment: Alignment.centerLeft,
                    child: _buildErrorMessage(_provider!),
                  ),
                ),
              if (_provider?.errorMessage != null &&
                  _provider!.errorMessage!.isNotEmpty)
                Align(
                  alignment: Alignment.centerLeft,
                  child: SizedBox(width: 8),
                ),

              Expanded(
                child: Align(
                  alignment: Alignment.centerRight,
                  child: _buildForgotPinLink(),
                ),
              ),
            ],
          ),
        ),
        SizedBox(height: 30.h),
        _buildPinKeypad(),
      ],
    );
  }

  /// PIN digit display with responsive sizing and visual feedback
  Widget _buildPinDisplay() {
    final displayPin = _pin;
    final hasPinError =
        _provider?.pinError != null && _provider!.pinError!.isNotEmpty;

    return Row(
      mainAxisAlignment: MainAxisAlignment.spaceEvenly,
      children: List.generate(6, (index) {
        final isFilled = index < displayPin.length;
        return Semantics(
          label: 'PIN digit ${index + 1} sur 6',
          child: Container(
            width: kPinDigitWidth.h,
            height: kPinDigitHeight.h,
            alignment: Alignment.center,
            decoration: BoxDecoration(
              color: hasPinError
                  ? appTheme.errorContainer
                  : (isFilled
                        ? appTheme.primaryColor.withValues(alpha: 0.1)
                        : appTheme.surfaceColor),
              border: Border.all(
                color: hasPinError
                    ? appTheme.errorColor
                    : (isFilled ? appTheme.primaryColor : appTheme.borderColor),
                width: hasPinError ? 2.h : 1.5.h,
              ),
              borderRadius: BorderRadius.circular(12.h),
            ),
            child: Text(
              isFilled ? '●' : '',
              style: TextStyleHelper.instance.headline30MediumDMSans.copyWith(
                color: hasPinError
                    ? appTheme.errorColor
                    : appTheme.primaryColor,
                fontSize: 28.fSize,
              ),
            ),
          ),
        );
      }),
    );
  }

  /// Forgot PIN link with proper touch target
  Widget _buildForgotPinLink() {
    return Align(
      alignment: Alignment.centerRight,
      child: GestureDetector(
        onTap: () {},
        child: Padding(
          padding: EdgeInsets.symmetric(vertical: 1.h),
          child: Text(
            "key_forgot_link_pin".tr,
            style: TextStyleHelper.instance.body12MediumPoppins.copyWith(
              color: appTheme.primaryColor,
              fontSize: 12.fSize,
            ),
            overflow: TextOverflow.visible,
            maxLines: 2,
          ),
        ),
      ),
    );
  }

  List<T> shuffleExceptIndices<T>(List<T> items, List<int> fixedIndices) {
    List<T> movableItems = [];

    // 1. Collect values from indices that ARE NOT fixed
    for (int i = 0; i < items.length; i++) {
      if (!fixedIndices.contains(i)) {
        movableItems.add(items[i]);
      }
    }

    // 2. Shuffle the movable values
    movableItems.shuffle();

    // 3. Create a new list and re-insert items
    List<T> result = List.from(items);
    int movablePointer = 0;
    for (int i = 0; i < items.length; i++) {
      if (!fixedIndices.contains(i)) {
        result[i] = movableItems[movablePointer++];
      }
    }

    return result;
  }

  final keys1 = ['7', '0', '4', '9', '2', '8', '6', '3', '5', 'X', '1', '✓'];

  // Example Usage:
  // List<int> nums = [10, 20, 30, 40, 50];
  // var result = shuffleExceptIndices(nums, [0, 4]);
  // Output: [10, 40, 20, 30, 50] (Index 0 and 4 never move)

  /// PIN keypad with proper touch targets and accessibility
  /// Note: This is UI only - authentication logic to be implemented later
  Widget _buildPinKeypad() {
    return Padding(
      padding: EdgeInsets.symmetric(horizontal: 80.h),
      child: GridView.builder(
        shrinkWrap: true,
        physics: const NeverScrollableScrollPhysics(),
        gridDelegate: SliverGridDelegateWithFixedCrossAxisCount(
          crossAxisCount: 3,
          childAspectRatio: 1.2,
          crossAxisSpacing: 12.h,
          mainAxisSpacing: 12.h,
        ),
        itemCount: keys.length,
        itemBuilder: (context, index) {
          final key = keys[index];
          final isSpecial = key == 'X' || key == '✓';

          return Semantics(
            label: isSpecial
                ? (key == 'X' ? 'Supprimer' : 'Valider')
                : 'Chiffre $key',
            button: true,
            child: GestureDetector(
              onTap: () => _onKeypadTap(key),
              behavior: HitTestBehavior.opaque,
              child: Container(
                alignment: Alignment.center,
                decoration: BoxDecoration(
                  color: isSpecial
                      ? (key == 'X'
                            ? appTheme.breakColor
                            : appTheme.primaryColor)
                      : appTheme.surfaceColor,
                  borderRadius: BorderRadius.circular(16.h),
                  border: Border.all(
                    color: isSpecial
                        ? Colors.transparent
                        : appTheme.primaryColor,
                    width: 1.5.h,
                  ),
                ),
                child: isSpecial && key == '✓'
                    ? Icon(Icons.check, color: appTheme.onPrimary, size: 28.h)
                    : Text(
                        key,
                        style: TextStyleHelper.instance.headline30MediumDMSans
                            .copyWith(
                              color: isSpecial
                                  ? appTheme.onPrimary
                                  : appTheme.onSurface,
                              fontSize: 24.fSize,
                            ),
                      ),
              ),
            ),
          );
        },
      ),
    );
  }

  /// Password mode content with responsive input field
  Widget _buildPasswordModeContent(LoginPassPinProvider provider) {
    return Column(
      crossAxisAlignment: CrossAxisAlignment.start,
      children: [
        Text(
          "key_password".tr,
          textAlign: TextAlign.left,
          style: TextStyleHelper.instance.body14RegularSyne.copyWith(
            color: appTheme.onSurfaceVariant,
          ),
        ),
        SizedBox(height: 8.h),
        _buildPasswordTextField(provider),
        SizedBox(height: 16.h),
        if (provider.isPhoneNumberValid && (provider.bAccountExists ?? false))
          _buildForgotPasswordLink(provider),
        SizedBox(height: 30.h),
        _buildValidateButton(provider),
      ],
    );
  }

  /// Password text field with visibility toggle
  Widget _buildPasswordTextField(LoginPassPinProvider provider) {
    return CustomTextFormField(
      controller: _passwordController,
      obscureText: _obscurePassword,
      textStyle: TextStyleHelper.instance.body14RegularSyne.copyWith(
        color: appTheme.onBackground,
        fontSize: 14.fSize,
      ),
      hintText: "key_enter_password".tr,
      hintStyle: TextStyleHelper.instance.body14RegularSyne.copyWith(
        color: appTheme.onSurfaceVariant,
        fontSize: 14.fSize,
      ),
      prefix: Container(
        padding: EdgeInsets.symmetric(horizontal: 12.h),
        child: Icon(
          Icons.lock_outline,
          color: appTheme.onSurfaceVariant,
          size: 20.h,
        ),
      ),
      prefixConstraints: BoxConstraints(maxHeight: kInputFieldHeight.h),
      suffix: IconButton(
        icon: Icon(
          _obscurePassword ? Icons.visibility_off : Icons.visibility,
          color: appTheme.onSurfaceVariant,
          size: 20.h,
        ),
        onPressed: () {
          setState(() {
            _obscurePassword = !_obscurePassword;
          });
        },
        constraints: BoxConstraints(
          minWidth: kTouchTargetMin.h,
          minHeight: kTouchTargetMin.h,
        ),
        splashRadius: 20.h,
      ),
      contentPadding: EdgeInsets.symmetric(horizontal: 16.h, vertical: 18.h),
      borderDecoration: OutlineInputBorder(
        borderRadius: BorderRadius.circular(12.h),
        borderSide: BorderSide(color: appTheme.borderColor, width: 1.5.h),
      ),
      errorText: provider.passwordError,
      errorStyle: TextStyleHelper.instance.body14RegularSyne.copyWith(
        color: appTheme.errorColor,
        fontSize: 12.fSize,
      ),
      onChanged: (value) {
        provider.updatePassword(value);
      },
    );
  }

  /// Forgot password link with proper touch target
  Widget _buildForgotPasswordLink(LoginPassPinProvider provider) {
    return Align(
      alignment: Alignment.centerRight,
      child: GestureDetector(
        onTap: () {
          provider.navigateToAccountRecovery(context);
        },
        child: Padding(
          padding: EdgeInsets.symmetric(vertical: 8.h),
          child: Text(
            "key_forgotten_pass".tr,
            style: TextStyleHelper.instance.body12MediumPoppins.copyWith(
              color: appTheme.primaryColor,
              fontSize: 12.fSize,
            ),
          ),
        ),
      ),
    );
  }

  /// Validate button with proper styling and touch target
  Widget _buildValidateButton(LoginPassPinProvider provider) {
    final isDisabled =
        provider.isLoading ||
        !provider.isPhoneNumberValid ||
        provider.password.isEmpty;

    return SizedBox(
      width: double.infinity,
      height: kPrimaryButtonHeight.h,
      child: ElevatedButton(
        onPressed: isDisabled ? null : () => provider.handleLogin(context),
        style: ElevatedButton.styleFrom(
          backgroundColor: appTheme.primaryColor,
          foregroundColor: appTheme.onPrimary,
          shape: RoundedRectangleBorder(
            borderRadius: BorderRadius.circular(kPrimaryButtonBorderRadius.h),
          ),
          elevation: 0,
          disabledBackgroundColor: appTheme.disabledColor,
        ),
        child: provider.isLoading
            ? SizedBox(
                height: 20.h,
                width: 20.h,
                child: CircularProgressIndicator(
                  strokeWidth: 2.h,
                  color: appTheme.onPrimary,
                ),
              )
            : Text(
                "key_valider".tr,
                style: TextStyleHelper.instance.title16MediumSyne.copyWith(
                  color: appTheme.onPrimary,
                  fontSize: 16.fSize,
                  fontWeight: FontWeight.w500,
                ),
              ),
      ),
    );
  }
}
