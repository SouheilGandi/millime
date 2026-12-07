import 'package:flutter/material.dart';

import 'package:millime/core/app_export.dart';
import 'package:millime/features/profile/provider/profile_provider.dart';
import 'package:millime/localizationMillime/localization/app_localization.dart';
import 'package:millime/features/profile/infos/provider/infos_screen_provider.dart';
import 'package:millime/widgets/app_bar/custom_app_bar_v2.dart';

const double _space = 8.0;

//TODO ADD TRANSLATION BROOOO
//TODO ADD CONTROLE DE SAISIE
class InfosScreen extends StatefulWidget {
  const InfosScreen({super.key});

  static Widget builder(BuildContext context) {
    return ChangeNotifierProvider(
      create: (_) => InfosScreenProvider(),
      child: const InfosScreen(),
    );
  }

  @override
  State<InfosScreen> createState() => _InfosScreenState();
}

class _InfosScreenState extends State<InfosScreen> {
  late TextEditingController adresseCtrl;
  late TextEditingController telGestCtrl;
  late TextEditingController telSecCtrl;
  late TextEditingController emailGestCtrl;
  late TextEditingController emailSecCtrl;

  void _fillControllers(InfosScreenProvider provider) {
    telGestCtrl.text = provider.telgestion ?? "";
    telSecCtrl.text = provider.telsecours ?? "";
    emailGestCtrl.text = provider.emailgestion ?? "";
    emailSecCtrl.text = provider.emailrecup ?? "";
    adresseCtrl.text = provider.ppAdresse ?? "";
  }

  @override
  void initState() {
    super.initState();

    adresseCtrl = TextEditingController();
    telGestCtrl = TextEditingController();
    telSecCtrl = TextEditingController();
    emailGestCtrl = TextEditingController();
    emailSecCtrl = TextEditingController();
    setState(() {
      WidgetsBinding.instance.addPostFrameCallback((_) {
        final provider = context.read<InfosScreenProvider>();
        final profileProvider = context.read<ProfileProvider>();

        provider.initialize(context);
        profileProvider.initialize(context);

        WidgetsBinding.instance.addPostFrameCallback((_) {
          _fillControllers(provider);
        });
      });
    });
  }

  @override
  void dispose() {
    adresseCtrl.dispose();
    telGestCtrl.dispose();
    telSecCtrl.dispose();
    emailGestCtrl.dispose();
    emailSecCtrl.dispose();
    super.dispose();
  }

  @override
  Widget build(BuildContext context) {
    final provider = context.watch<InfosScreenProvider>();
    final profileProvider = context.watch<ProfileProvider>();

    return Scaffold(
      backgroundColor: appTheme.white_A700,
      appBar: CustomAppBarV2(title: "key_mon_profile".tr),
      bottomNavigationBar: _buildBottom(provider),
      body: Stack(
        children: [
          SingleChildScrollView(
            padding: const EdgeInsets.all(16),
            child: Form(
              key: provider.formKey,
              child: Column(
                children: [
                  SizedBox(height: _space * 2),

                  _buildProfileAvatar(profileProvider),
                  SizedBox(height: _space * 3),

                  _buildSection("key_personal_information".tr, [
                    _infoTile(
                      Icons.badge,
                      "key_last_name".tr,
                      provider.ppNomfr ?? "",
                    ),
                    _infoTile(
                      Icons.credit_card,
                      "label_piece".tr,
                      "${provider.selectedValueTypePiece ?? ''} ${provider.numPiece ?? ''}",
                    ),
                  ]),

                  _buildSection("key_contact".tr, [
                    _editTile(
                      controller: telGestCtrl,
                      title: "key_tel".tr,
                      icon: Icons.phone,
                      readOnly: provider.breadonlytelGest,
                      onEdit: provider.toggleTelGestReadOnly,
                    ),
                    _editTile(
                      controller: telSecCtrl,
                      title: "key_tel_secours".tr,
                      icon: Icons.phone_in_talk,
                      readOnly: provider.breadonlytelSec,
                      onEdit: provider.toggleTelSecReadOnly,
                    ),
                  ]),

                  _buildSection("key_emails".tr, [
                    _editTile(
                      controller: emailGestCtrl,
                      title: "key_email_gestion".tr,
                      icon: Icons.email,
                      readOnly: provider.breadonlyEmailGest,
                      onEdit: provider.toggleEmailGestReadOnly,
                    ),
                    _editTile(
                      controller: emailSecCtrl,
                      title: "key_email_secours".tr,
                      icon: Icons.mark_email_read,
                      readOnly: provider.breadonlyEmailSec,
                      onEdit: provider.toggleEmailSecReadOnly,
                    ),
                  ]),

                  _buildSection("key_adresse".tr, [
                    _editTile(
                      controller: adresseCtrl,
                      title: "key_adresse_physique".tr,
                      icon: Icons.location_on,
                      readOnly: provider.breadonlyAdr,
                      onEdit: provider.toggleAdrReadOnly,
                    ),
                  ]),

                  SizedBox(height: 100),
                ],
              ),
            ),
          ),

          if (provider.inProcess)
            Container(
              color: Colors.black.withValues(alpha: 0.3),
              child: const Center(child: CircularProgressIndicator()),
            ),
        ],
      ),
    );
  }

  // profile avatar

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
        Positioned(
          bottom: 0,
          right: 0,
          child: CircleAvatar(
            radius: 18,
            backgroundColor: appTheme.primaryColor,
            child: IconButton(
              icon: const Icon(Icons.camera_alt, size: 18, color: Colors.white),
              onPressed: () {
                provider.showImageSourceDialog(context);
              },
            ),
          ),
        ),
      ],
    );
  }

  // section builder with title and content

  Widget _buildSection(String title, List<Widget> children) {
    return Column(
      crossAxisAlignment: CrossAxisAlignment.start,
      children: [
        Padding(
          padding: const EdgeInsets.symmetric(vertical: 10),
          child: Text(
            title,
            style: TextStyle(
              color: appTheme.gray_600,
              fontWeight: FontWeight.w600,
            ),
          ),
        ),
        Card(
          elevation: 0,
          color: appTheme.greyCustom.withValues(alpha: 0.1),
          shape: RoundedRectangleBorder(
            borderRadius: BorderRadius.circular(12),
          ),
          child: Column(children: children),
        ),
      ],
    );
  }

  // read only textfield

  Widget _infoTile(IconData icon, String title, String value) {
    return ListTile(
      leading: Icon(icon, color: appTheme.primaryColor),
      title: Text(title, style: TextStyle(color: appTheme.black_900)),
      subtitle: Text(value, style: TextStyle(color: appTheme.gray_700)),
    );
  }

  // editable text field

  Widget _editTile({
    required TextEditingController controller,
    required String title,
    required IconData icon,
    required bool readOnly,
    required VoidCallback onEdit,
  }) {
    return ListTile(
      leading: Icon(icon, color: appTheme.primaryColor),

      title: Text(title, style: TextStyle(color: appTheme.black_900)),

      subtitle: Padding(
        padding: const EdgeInsets.symmetric(vertical: 5.0),
        child: TextFormField(
          style: TextStyle(color: appTheme.black_900),
          controller: controller,
          readOnly: readOnly,
          decoration: InputDecoration(
            border: OutlineInputBorder(
              borderRadius: BorderRadius.all(Radius.circular(8)),
            ),
          ),

          validator: (value) {
            if (value == null || value.trim().isEmpty) {
              return 'key_champ_requis'.tr;
            }
            return null;
          },
          onChanged: (_) {
            final provider = context.read<InfosScreenProvider>();
            provider.updateButtonState(
              isFormValid: provider.formKey.currentState?.validate() ?? false,
              telGestion: telGestCtrl.text,
              telSecours: telSecCtrl.text,
              emailGestion: emailGestCtrl.text,
              emailRecup: emailSecCtrl.text,
              adresse: adresseCtrl.text,
            );
          },
        ),
      ),
      trailing: IconButton(
        icon: Icon(readOnly ? Icons.edit : Icons.check),
        onPressed: onEdit,
      ),
    );
  }

  //save button ( bottom bar)

  Widget _buildBottom(InfosScreenProvider provider) {
    final bool canSave = !provider.bDisableStepNext;

    return SafeArea(
      child: Padding(
        padding: const EdgeInsets.symmetric(horizontal: 6, vertical: 2),
        child: ElevatedButton.icon(
          icon: Icon(Icons.save_alt_outlined, color: Colors.white),
          style: ElevatedButton.styleFrom(
            backgroundColor: canSave
                ? appTheme.primaryColor
                : appTheme.primaryColor.withValues(alpha: 0.5),
            padding: const EdgeInsets.symmetric(vertical: 14),
            shape: RoundedRectangleBorder(
              borderRadius: BorderRadius.circular(8),
            ),
          ),
          onPressed: canSave ? () => _saveProfile(context, provider) : null,

          label: Text(
            "key_enregistrer".tr,
            style: const TextStyle(
              color: Colors.white,
              fontSize: 16,
              fontWeight: FontWeight.w600,
              letterSpacing: 1,
            ),
          ),
        ),
      ),
    );
  }

  Future<void> _saveProfile(
    BuildContext context,
    InfosScreenProvider provider,
  ) async {
    final FormState? formState = provider.formKey.currentState;
    bool? validForm = formState?.validate() ?? false;

    if (validForm == true) {
      provider.setDisableStepNext(true);

      try {
        final oldTelGestion = provider.phoneNo;

        final response = await provider.updateInfosPersoV2(
          oldTelGestion: oldTelGestion,
          telGestion: telGestCtrl.text,
          telSecours: telSecCtrl.text,
          emailGestion: emailGestCtrl.text,
          emailrecup: emailSecCtrl.text,
          tituAdresse: adresseCtrl.text,
        );

        if (response != null) {
          await provider.saveProfileImageLocally();
          if (!context.mounted) {
            return;
          }
          _showSuccessDialog(
            context,
            'lbl_f_licitations'.tr,
            provider.bPreuveAdresse
                ? 'msg_son_sort'.tr
                : 'success_demchge_infosperso'.tr,
            'key_fermer'.tr,
          );
        } else {
          if (!context.mounted) {
            return;
          }

          _showErrorDialog(
            context,
            'key_erreur'.tr,
            'err_demchge_infosperso'.tr,
            'key_fermer'.tr,
          );
        }
      } catch (e) {
        _showErrorDialog(
          context,
          'key_erreur'.tr,
          'err_demchge_infosperso'.tr,
          'key_fermer'.tr,
        );
      }
    }
  }

  void _showSuccessDialog(
    BuildContext context,
    String title,
    String message,
    String buttonText,
  ) {
    showDialog(
      context: context,
      builder: (context) => AlertDialog(
        icon: Icon(Icons.check_circle, size: 48, color: appTheme.successColor),
        shape: RoundedRectangleBorder(borderRadius: BorderRadius.circular(12)),

        backgroundColor: appTheme.white_A700,
        title: Text(
          title,
          style: TextStyle(color: appTheme.successColor),
          textAlign: TextAlign.center,
        ),
        content: Text(
          message,
          style: TextStyle(color: appTheme.black_900),
          textAlign: TextAlign.center,
        ),
        actionsOverflowAlignment: OverflowBarAlignment.center,

        actions: [
          Center(
            child: TextButton(
              style: ElevatedButton.styleFrom(
                backgroundColor: appTheme.successColor,
                shape: RoundedRectangleBorder(
                  borderRadius: BorderRadius.circular(8),
                ),
              ),
              onPressed: () {
                Navigator.pop(context);
                Navigator.pop(context);
              },
              child: Text(
                buttonText,
                style: TextStyle(color: appTheme.white_A700),
              ),
            ),
          ),
        ],
      ),
    );
  }

  void _showErrorDialog(
    BuildContext context,
    String title,
    String message,
    String buttonText,
  ) {
    showDialog(
      context: context,
      builder: (context) => AlertDialog(
        icon: Icon(Icons.error, size: 48, color: appTheme.errorColor),
        shape: RoundedRectangleBorder(borderRadius: BorderRadius.circular(12)),
        backgroundColor: appTheme.white_A700,

        title: Text(
          title,
          style: TextStyle(color: appTheme.errorColor),
          textAlign: TextAlign.center,
        ),
        content: Text(
          message,
          style: TextStyle(color: appTheme.black_900),
          textAlign: TextAlign.center,
        ),
        actions: [
          TextButton(
            style: ElevatedButton.styleFrom(
              backgroundColor: appTheme.errorColor,
              shape: RoundedRectangleBorder(
                borderRadius: BorderRadius.circular(8),
              ),
            ),
            onPressed: () => Navigator.pop(context),
            child: Text(
              buttonText,
              style: TextStyle(color: appTheme.white_A700),
            ),
          ),
        ],
      ),
    );
  }
}
