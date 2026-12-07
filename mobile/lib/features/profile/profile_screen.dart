import 'package:flutter/material.dart';
import 'package:millime/core/app_export.dart';
import 'package:millime/localizationMillime/localization/app_localization.dart';
import 'package:millime/features/profile/confirmation_profile/confirmation_profile_dialog.dart';
import 'package:millime/features/profile/provider/profile_provider.dart';
import 'package:millime/widgets/app_bar/custom_app_bar_v2.dart';

const double _spacingUnit = 6.0;
//Todo When changing password we have to send a verification mail
//Todo Also when it comes to chnaging the eamil and phone number shouldn't be done without verification

class ProfileScreen extends StatefulWidget {
  const ProfileScreen({super.key});

  static Widget builder(BuildContext context) {
    return ChangeNotifierProvider<ProfileProvider>(
      create: (context) => ProfileProvider(),
      child: const ProfileScreen(),
    );
  }

  @override
  State<ProfileScreen> createState() => _ProfileScreenState();
}

class _ProfileScreenState extends State<ProfileScreen> {
  @override
  void initState() {
    super.initState();
    WidgetsBinding.instance.addPostFrameCallback((_) {
      context.read<ProfileProvider>().initialize(context);
    });
  }

  //logout popup dialog
  Future<void> _showLogoutDialog() async {
    return showDialog<void>(
      context: context,
      barrierDismissible: true,
      builder: (BuildContext context) {
        return AlertDialog(
          //shape: BeveledRectangleBorder(),
          backgroundColor: appTheme.white_A700,
          icon: Icon(Icons.logout),
          iconColor: appTheme.blue_gray_700,
          title: Text(
            'key_deconnexion'.tr,
            style: TextStyle(color: appTheme.blue_gray_700),
          ),
          content: Text(
            'key_logout_confirm'.tr,
            textAlign: TextAlign.center,
            style: TextStyle(color: appTheme.black_900),
          ),
          actions: <Widget>[
            Row(
              mainAxisAlignment: MainAxisAlignment.spaceAround,
              children: [
                TextButton(
                  onPressed: () => Navigator.pop(context),
                  style: TextButton.styleFrom(
                    // elevation: 2,
                    surfaceTintColor: appTheme.primaryColor,
                  ),
                  child: Text(
                    'key_annuler'.tr,
                    style: TextStyle(color: appTheme.gray_900),
                  ),
                ),
                TextButton(
                  onPressed: () {
                    context.read<AuthProvider>().logout();
                  },
                  style: TextButton.styleFrom(
                    backgroundColor: appTheme.blue_gray_700,
                  ),
                  child: Text(
                    'key_deconnexion'.tr,
                    style: TextStyle(color: appTheme.white_A700),
                  ),
                ),
              ],
            ),
          ],
        );
      },
    );
  }

  @override
  Widget build(BuildContext context) {
    final authProvider = context.watch<AuthProvider>();
    final profileProvider = context.watch<ProfileProvider>();

    return Scaffold(
      backgroundColor: appTheme.white_A700,
      appBar: CustomAppBarV2(title: "key_account_settings".tr),
      body: SingleChildScrollView(
        child: Column(
          crossAxisAlignment: CrossAxisAlignment.start,
          mainAxisAlignment: MainAxisAlignment.center,
          children: [
            SizedBox(height: _spacingUnit * 2.5),

            // Profile Avatar
            Center(child: _buildProfileAvatar(profileProvider)),
            SizedBox(height: _spacingUnit * 2.5),

            // User Info
            Center(child: _buildUserInfo(authProvider)),
            SizedBox(height: _spacingUnit * 3.75),

            // Profile Menu Items
            _buildMenuSection(context, authProvider),

            Align(
              alignment: AlignmentGeometry.bottomEnd,
              child: _buildLogoutItem(
                icon: Icons.logout,
                title: 'key_deconnexion'.tr,
                onTap: () async {
                  await _showLogoutDialog();
                },
              ),
            ),
          ],
        ),
      ),
    );
  }

  Widget _buildProfileAvatar(ProfileProvider provider) {
    return Stack(
      children: [
        CircleAvatar(
          radius: 55,
          backgroundColor: appTheme.primaryColor.withValues(alpha: 0.1),
          backgroundImage: provider.bytesSelfieUtilisateur != null
              ? MemoryImage(provider.bytesSelfieUtilisateur!)
              : null,
          child: provider.bytesSelfieUtilisateur == null
              ? Icon(Icons.person, size: 50, color: appTheme.primaryColor)
              : null,
        ),
      ],
    );
  }

  Widget _buildUserInfo(AuthProvider authProvider) {
    final userAccount = authProvider.userAccount;
    final phone = authProvider.currentPhoneNumber ?? '';

    return Column(
      children: [
        Text(
          userAccount?['personnePTitu']?['ppNom'] ?? '',
          style: TextStyle(
            fontSize: 20,
            fontWeight: FontWeight.bold,
            color: appTheme.black_900,
          ),
        ),
        SizedBox(height: _spacingUnit * 0.625),
        Text(phone, style: TextStyle(fontSize: 14, color: appTheme.greyCustom)),
      ],
    );
  }

  Widget _buildLogoutItem({
    required IconData icon,
    required String title,
    required VoidCallback onTap,
  }) {
    return Padding(
      padding: const EdgeInsets.all(12),
      child: Card(
        color: appTheme.blue_gray_700.withValues(alpha: 0.08),
        margin: EdgeInsets.zero,
        shape: RoundedRectangleBorder(borderRadius: BorderRadius.circular(12)),
        child: ListTile(
          leading: Icon(icon, color: appTheme.black_900),
          title: Text(
            title,
            style: TextStyle(
              color: appTheme.black_900,
              fontWeight: FontWeight.w500,
            ),
          ),
          onTap: onTap,
        ),
      ),
    );
  }
}

Widget _buildMenuSection(BuildContext context, AuthProvider authProvider) {
  return Column(
    children: [
      _buildSection(
        title: "key_personal_information".tr,
        children: [
          _buildSettingTile(
            icon: Icons.person,
            title: 'key_mon_profile'.tr,
            subtitle: 'key_profil_description'.tr,
            onTap: () {
              // Navigator.of(context).pushNamed(AppRoutes.infosScreen);
              _validateAndNavigate(
                context,
                authProvider,
                AppRoutes.infosScreen,
              );
            },
          ),
          _buildSettingTile(
            icon: Icons.folder_shared,
            title: 'key_fiche_client'.tr,
            subtitle: 'key_fiche_client_description'.tr,
            onTap: () {
              _validateAndNavigate(
                context,
                authProvider,
                AppRoutes.ficheClientScreen,
              );
            },
          ),
        ],
      ),
      _buildSection(
        title: 'key_donnee_finacieres'.tr,
        children: [
          _buildSettingTile(
            icon: Icons.account_balance,
            title: 'key_compte_wallet'.tr,
            subtitle: 'key_compte_wallet_description'.tr,
            onTap: () {
              _validateAndNavigate(
                context,
                authProvider,
                AppRoutes.compteWalletScreen,
              );
            },
          ),
          _buildSettingTile(
            icon: Icons.details,
            title: 'key_indicateur'.tr,
            subtitle: 'key_indicateur_description'.tr,
            onTap: () {
              _validateAndNavigate(
                context,
                authProvider,
                AppRoutes.indicateursScreen,
              );
            },
          ),
        ],
      ),
      _buildSection(
        title: "key_security".tr,
        children: [
          _buildSettingTile(
            icon: Icons.lock,
            title: 'key_changer_mdp'.tr,
            subtitle: "key_changer_mdp_description".tr,
            onTap: () {
              Navigator.of(
                context,
              ).pushNamed(AppRoutes.profileUpdatePasswordScreen);
            },
          ),
          _buildSettingTile(
            icon: Icons.pin,
            title: 'key_gestion_pin'.tr,
            subtitle: "key_gestion_pin_description".tr,
            onTap: () {
              _validateAndNavigate(
                context,
                authProvider,
                AppRoutes.gestionPinScreen,
              );
            },
          ),
        ],
      ),
    ],
  );
}

/// Validate password/PIN before navigating to profile features
void _validateAndNavigate(
  BuildContext context,
  AuthProvider authProvider,
  String route,
) {
  // Get the authentication method used by the user
  final String authMethod = authProvider.authMethod ?? 'password';

  // Show confirmation dialog to validate identity
  showDialog(
    context: context,
    barrierDismissible: false,
    builder: (dialogContext) => ConfirmationProfileDialog(
      authMethod: authMethod,

      onCancel: () => Navigator.pop(dialogContext),
      onConfirm: (pinPass, setError) async {
        // Check if user has PIN authentication available
        bool hasPinAuth = authProvider.hasPinAuth;

        // Determine the actual authentication method
        String actualAuthMethod = authProvider.authMethod ?? 'password';

        // If authMethod is password, but user has PIN auth, prefer PIN
        if (actualAuthMethod == 'password' && hasPinAuth) {
          actualAuthMethod = 'pin';
        }

        if (actualAuthMethod == 'pin') {
          if (authProvider.currentPin != pinPass) {
            setError('key_pin_incorrect'.tr);
            return;
          }
        } else if (actualAuthMethod == 'password') {
          if (authProvider.currentPassword != pinPass) {
            setError('key_mdp_incor'.tr);
            return;
          }
        } else {
          setError('Méthode d\'authentification inconnue');
          return;
        }

        // Validation successful - navigate to the requested screen
        //Navigator.pop(dialogContext);
        Navigator.pushReplacementNamed(context, route);
      },
    ),
  );
}

Widget _buildSettingTile({
  required IconData icon,
  required String title,
  String? subtitle,
  Widget? trailing,
  required VoidCallback onTap,
}) {
  return ListTile(
    leading: Container(
      width: 40,
      height: 40,
      decoration: BoxDecoration(
        color: appTheme.blue_gray_700.withValues(alpha: 0.1),
        borderRadius: BorderRadius.circular(10),
      ),
      child: Icon(icon, color: appTheme.blue_gray_700),
    ),
    title: Text(title, style: TextStyle(color: appTheme.black_900)),
    subtitle: subtitle != null
        ? Text(
            subtitle,
            style: TextStyle(
              color: appTheme.black_900.withValues(alpha: 0.5),
              fontSize: 12,
            ),
          )
        : null,
    trailing: trailing ?? Icon(Icons.chevron_right, color: appTheme.black_900),
    onTap: onTap,
  );
}

Widget _buildSection({required String title, required List<Widget> children}) {
  return Column(
    crossAxisAlignment: CrossAxisAlignment.start,
    children: [
      Padding(
        padding: const EdgeInsets.fromLTRB(16, 16, 16, 8),
        child: Text(
          title,
          style: TextStyle(
            fontSize: 14,
            fontWeight: FontWeight.w600,
            color: appTheme.gray_600,
          ),
        ),
      ),
      ...children,
    ],
  );
}
