import 'package:flutter/material.dart';
import 'package:millime/localizationMillime/localization/app_localization.dart';

import '../../../core/app_export.dart';
import '../provider/bills_hub_provider.dart';

/// Bottom-sheet wizard for adding a new favorite.
///
/// Two-step flow inside one sheet:
///  1. Pick a facturier (compact grid).
///  2. Fill name, choose critère, fill reference.
///
/// Returns nothing — the parent reads `provider.favoris` after the sheet closes.
class AddFavoriSheet extends StatefulWidget {
  final BillsHubProvider provider;

  /// When provided, the picker step is skipped — the sheet opens directly on
  /// the form for this facturier (used by the empty-state quick-start cards).
  final FacturierEntry? prefilledFacturier;

  const AddFavoriSheet({
    super.key,
    required this.provider,
    this.prefilledFacturier,
  });

  static Future<void> show(
    BuildContext context,
    BillsHubProvider provider, {
    FacturierEntry? prefilledFacturier,
  }) {
    return showModalBottomSheet(
      context: context,
      isScrollControlled: true,
      backgroundColor: Colors.transparent,
      builder: (_) => AddFavoriSheet(
        provider: provider,
        prefilledFacturier: prefilledFacturier,
      ),
    );
  }

  @override
  State<AddFavoriSheet> createState() => _AddFavoriSheetState();
}

class _AddFavoriSheetState extends State<AddFavoriSheet> {
  FacturierEntry? _selectedFacturier;
  List<dynamic> _criteres = [];
  int? _selectedCritereId;
  bool _loadingCriteres = false;
  bool _saving = false;

  final _nameController = TextEditingController();
  final _refController = TextEditingController();
  final _formKey = GlobalKey<FormState>();

  @override
  void initState() {
    super.initState();
    if (widget.prefilledFacturier != null) {
      // Skip the picker step — load critères straight away.
      WidgetsBinding.instance.addPostFrameCallback((_) {
        _onPickFacturier(widget.prefilledFacturier!);
      });
    }
  }

  @override
  void dispose() {
    _nameController.dispose();
    _refController.dispose();
    super.dispose();
  }

  Future<void> _onPickFacturier(FacturierEntry entry) async {
    setState(() {
      _selectedFacturier = entry;
      _loadingCriteres = true;
    });
    final criteres = await widget.provider.getCriteresForFacturier(entry.code);
    if (!mounted) return;
    setState(() {
      _criteres = criteres;
      _loadingCriteres = false;
      // Pre-select default critère if any
      if (criteres.isNotEmpty) {
        final def = criteres.firstWhere(
          (c) => c['facturierCritereBoolDefaut'] == 'O',
          orElse: () => criteres.first,
        );
        _selectedCritereId = def['facturierCritereId'] as int?;
      }
    });
  }

  Future<void> _onSave() async {
    if (!(_formKey.currentState?.validate() ?? false)) return;
    if (_selectedCritereId == null) return;

    setState(() => _saving = true);
    final ok = await widget.provider.addFavori(
      critereId: _selectedCritereId!,
      name: _nameController.text.trim(),
      reference: _refController.text.trim(),
    );
    if (!mounted) return;
    setState(() => _saving = false);

    if (ok) {
      Navigator.of(context).pop();
      ScaffoldMessenger.of(context).showSnackBar(
        SnackBar(
          content: Text('key_favori_added'.tr),
          backgroundColor: appTheme.successColor,
        ),
      );
    } else {
      ScaffoldMessenger.of(context).showSnackBar(
        SnackBar(
          content: Text('key_favori_add_error'.tr),
          backgroundColor: appTheme.errorColor,
        ),
      );
    }
  }

  @override
  Widget build(BuildContext context) {
    return Container(
      padding: EdgeInsets.only(
        bottom: MediaQuery.of(context).viewInsets.bottom,
      ),
      decoration: BoxDecoration(
        color: appTheme.white_A700,
        borderRadius: BorderRadius.vertical(top: Radius.circular(24.h)),
      ),
      child: SingleChildScrollView(
        padding: EdgeInsets.all(20.h),
        child: Column(
          mainAxisSize: MainAxisSize.min,
          crossAxisAlignment: CrossAxisAlignment.start,
          children: [
            // Drag handle
            Center(
              child: Container(
                width: 40.h,
                height: 4.h,
                margin: EdgeInsets.only(bottom: 16.h),
                decoration: BoxDecoration(
                  color: Colors.grey[300],
                  borderRadius: BorderRadius.circular(2.h),
                ),
              ),
            ),

            // Step indicator + title
            Row(
              children: [
                // Hide the back arrow when a facturier was pre-selected
                // (there's no picker step to go back to).
                if (_selectedFacturier != null &&
                    widget.prefilledFacturier == null)
                  IconButton(
                    icon: const Icon(Icons.arrow_back),
                    onPressed: _saving
                        ? null
                        : () => setState(() {
                            _selectedFacturier = null;
                            _criteres = [];
                            _selectedCritereId = null;
                            _nameController.clear();
                            _refController.clear();
                          }),
                  ),
                Expanded(
                  child: Text(
                    _selectedFacturier == null
                        ? 'key_choisir_facturier'.tr
                        : '${'key_ajout_favoris'.tr} • ${_selectedFacturier!.titleKey.tr}',
                    style: TextStyleHelper.instance.title16SemiBoldPoppins
                        .copyWith(color: appTheme.black_900),
                  ),
                ),
              ],
            ),
            SizedBox(height: 16.h),

            if (_selectedFacturier == null)
              _buildFacturierGrid()
            else
              _buildForm(),
          ],
        ),
      ),
    );
  }

  Widget _buildFacturierGrid() {
    final facturiers = widget.provider.facturiers;
    return GridView.builder(
      shrinkWrap: true,
      physics: const NeverScrollableScrollPhysics(),
      gridDelegate: SliverGridDelegateWithFixedCrossAxisCount(
        crossAxisCount: 3,
        mainAxisSpacing: 12.h,
        crossAxisSpacing: 12.h,
        childAspectRatio: 0.95,
      ),
      itemCount: facturiers.length,
      itemBuilder: (_, i) {
        final f = facturiers[i];
        return InkWell(
          onTap: () => _onPickFacturier(f),
          borderRadius: BorderRadius.circular(12.h),
          child: Container(
            decoration: BoxDecoration(
              color: appTheme.white_A700,
              borderRadius: BorderRadius.circular(12.h),
              border: Border.all(
                color: appTheme.primaryColor.withValues(alpha: 0.3),
              ),
            ),
            padding: EdgeInsets.all(8.h),
            child: Column(
              mainAxisAlignment: MainAxisAlignment.center,
              children: [
                CustomImageView(
                  imagePath: facturierIconPath(f.iconAsset),
                  height: 36.h,
                  width: 36.h,
                ),
                SizedBox(height: 6.h),
                Text(
                  f.titleKey.tr,
                  style: TextStyleHelper.instance.body12MediumPoppins.copyWith(
                    color: appTheme.black_900,
                  ),
                  textAlign: TextAlign.center,
                  maxLines: 2,
                  overflow: TextOverflow.ellipsis,
                ),
              ],
            ),
          ),
        );
      },
    );
  }

  Widget _buildForm() {
    if (_loadingCriteres) {
      return Padding(
        padding: EdgeInsets.symmetric(vertical: 32.h),
        child: Center(
          child: CircularProgressIndicator(color: appTheme.primaryColor),
        ),
      );
    }

    return Form(
      key: _formKey,
      child: Column(
        crossAxisAlignment: CrossAxisAlignment.start,
        children: [
          TextFormField(
            controller: _nameController,
            style: TextStyle(color: appTheme.black_900),
            decoration: _inputDeco('key_nom_favoris'.tr),
            validator: (v) => (v == null || v.trim().isEmpty)
                ? 'err_champ_requis'.tr
                : null,
          ),
          SizedBox(height: 12.h),
          DropdownButtonFormField<int>(
            initialValue: _selectedCritereId,
            decoration: _inputDeco('key_critere_fav'.tr),
            items: _criteres.map<DropdownMenuItem<int>>((c) {
              final id = c['facturierCritereId'] as int;
              final dsg = c['critere']?['critereDsg'] as String? ?? '';
              return DropdownMenuItem(
                value: id,
                child: Text(dsg, style: TextStyle(color: appTheme.black_900)),
              );
            }).toList(),
            onChanged: _criteres.length == 1
                ? null
                : (v) => setState(() => _selectedCritereId = v),
            validator: (v) => v == null ? 'err_champ_requis'.tr : null,
          ),
          SizedBox(height: 12.h),
          TextFormField(
            controller: _refController,
            style: TextStyle(color: appTheme.black_900),
            decoration: _inputDeco('key_ref_favoris'.tr),
            validator: (v) => (v == null || v.trim().isEmpty)
                ? 'err_champ_requis'.tr
                : null,
          ),
          SizedBox(height: 20.h),
          SizedBox(
            width: double.infinity,
            child: ElevatedButton(
              onPressed: _saving ? null : _onSave,
              style: ElevatedButton.styleFrom(
                backgroundColor: appTheme.primaryColor,
                padding: EdgeInsets.symmetric(vertical: 14.h),
                shape: RoundedRectangleBorder(
                  borderRadius: BorderRadius.circular(28.h),
                ),
              ),
              child: _saving
                  ? SizedBox(
                      height: 18.h,
                      width: 18.h,
                      child: CircularProgressIndicator(
                        strokeWidth: 2,
                        color: appTheme.onPrimary,
                      ),
                    )
                  : Text(
                      'click_to_add'.tr,
                      style: TextStyle(
                        color: appTheme.onPrimary,
                        fontSize: 15,
                        fontWeight: FontWeight.w600,
                      ),
                    ),
            ),
          ),
          SizedBox(height: 8.h),
        ],
      ),
    );
  }

  InputDecoration _inputDeco(String label) => InputDecoration(
    labelText: label,
    labelStyle: TextStyle(color: appTheme.onSurfaceVariant),
    border: OutlineInputBorder(
      borderRadius: BorderRadius.circular(12.h),
      borderSide: BorderSide(color: appTheme.borderColor),
    ),
    focusedBorder: OutlineInputBorder(
      borderRadius: BorderRadius.circular(12.h),
      borderSide: BorderSide(color: appTheme.primaryColor, width: 1.5),
    ),
  );
}
