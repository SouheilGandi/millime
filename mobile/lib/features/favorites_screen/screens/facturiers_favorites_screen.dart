import 'package:flutter/material.dart';
import 'package:millime/features/favorites_screen/widgets/add_dialog.dart';
import 'package:millime/localizationMillime/localization/app_localization.dart';
import 'package:millime/widgets/app_bar/custom_app_bar_v2.dart';
import '../../../core/app_export.dart';
import '../provider/facturiers_favorites_provider.dart';

class FacturiersFavoritesScreen extends StatefulWidget {
  const FacturiersFavoritesScreen({super.key});

  static Widget builder(BuildContext context) {
    return ChangeNotifierProvider<FacturiersFavoritesProvider>(
      create: (context) => FacturiersFavoritesProvider(),
      builder: (context, child) => FacturiersFavoritesScreen(),
    );
  }

  @override
  State<FacturiersFavoritesScreen> createState() =>
      _FacturiersFavoritesScreenState();
}

class _FacturiersFavoritesScreenState extends State<FacturiersFavoritesScreen> {
  final TextEditingController _titleController = TextEditingController();
  final TextEditingController _referenceController = TextEditingController();

  @override
  void initState() {
    super.initState();
    WidgetsBinding.instance.addPostFrameCallback((_) async {
      final arguments =
          ModalRoute.of(context)?.settings.arguments as Map<String, dynamic>?;
      final facturierCode = arguments?["facturier"] as String? ?? '';
      if (facturierCode.isNotEmpty) {
        await context.read<FacturiersFavoritesProvider>().initialize(
          context,
          facturierCode,
        );
      }
    });
  }

  @override
  void dispose() {
    _titleController.dispose();
    _referenceController.dispose();
    super.dispose();
  }

  @override
  Widget build(BuildContext context) {
    return Scaffold(
      backgroundColor: appTheme.white_A700,
      appBar: CustomAppBarV2(title: 'key_gestion_favoris'.tr),
      body: Consumer<FacturiersFavoritesProvider>(
        builder: (context, provider, child) {
          return Column(
            children: [
              if (provider.getFacturierDsg() != null)
                Container(
                  margin: EdgeInsets.symmetric(
                    horizontal: 24.h,
                    vertical: 12.h,
                  ),
                  padding: EdgeInsets.symmetric(
                    horizontal: 16.h,
                    vertical: 10.h,
                  ),
                  decoration: BoxDecoration(
                    color: appTheme.primaryColor.withValues(alpha: 0.08),
                    borderRadius: BorderRadius.circular(12.h),
                    border: Border.all(
                      color: appTheme.primaryColor.withValues(alpha: 0.2),
                      width: 1.h,
                    ),
                  ),
                  child: Row(
                    mainAxisAlignment: MainAxisAlignment.center,
                    children: [
                      Icon(
                        Icons.receipt_long_outlined,
                        color: appTheme.primaryColor,
                        size: 18.h,
                      ),
                      SizedBox(width: 8.h),
                      Text(
                        provider.getFacturierDsg()!,
                        style: TextStyleHelper.instance.title16MediumSyne
                            .copyWith(color: appTheme.primaryColor),
                      ),
                    ],
                  ),
                ),
              Expanded(child: _buildFavoritesGrid(provider)),
            ],
          );
        },
      ),
      floatingActionButton: Consumer<FacturiersFavoritesProvider>(
        builder: (context, provider, _) {
          final criteres = provider.getCriteresFacturier() ?? [];
          return FloatingActionButton(
            onPressed: () => _showAddFavoriteDialog(provider, criteres),
            backgroundColor: appTheme.primaryColor,
            shape: RoundedRectangleBorder(
              borderRadius: BorderRadius.circular(16.h),
            ),
            child: Icon(Icons.add, color: appTheme.onPrimary, size: 28.h),
          );
        },
      ),
      floatingActionButtonLocation: FloatingActionButtonLocation.endFloat,
    );
  }

  Widget _buildFavoritesGrid(FacturiersFavoritesProvider provider) {
    final favoris = provider.model.favoris ?? [];

    return Padding(
      padding: EdgeInsets.symmetric(horizontal: 24.h, vertical: 16.h),
      child: favoris.isEmpty
          ? _buildEmptyState()
          : GridView.builder(
              gridDelegate: SliverGridDelegateWithFixedCrossAxisCount(
                crossAxisCount: 2,
                mainAxisSpacing: 12.h,
                crossAxisSpacing: 12.h,
                childAspectRatio: 1.2,
              ),
              itemCount: favoris.length,
              itemBuilder: (context, index) {
                return _buildFavoriteCard(provider, favoris[index]);
              },
            ),
    );
  }

  Widget _buildEmptyState() {
    return Center(
      child: Column(
        mainAxisAlignment: MainAxisAlignment.center,
        children: [
          Icon(
            Icons.star_outline_rounded,
            size: 64.h,
            color: appTheme.onSurfaceVariant.withValues(alpha: 0.4),
          ),
          SizedBox(height: 16.h),
          Text(
            'key_no_favoris'.tr,
            style: TextStyleHelper.instance.body14RegularSyne.copyWith(
              color: appTheme.onSurfaceVariant,
            ),
            textAlign: TextAlign.center,
          ),
          SizedBox(height: 8.h),
          Text(
            'key_add_first_favori'.tr,
            style: TextStyleHelper.instance.body12MediumPoppins.copyWith(
              color: appTheme.onSurfaceVariant.withValues(alpha: 0.6),
            ),
            textAlign: TextAlign.center,
          ),
        ],
      ),
    );
  }

  Widget _buildFavoriteCard(
    FacturiersFavoritesProvider provider,
    dynamic favori,
  ) {
    return Container(
      decoration: BoxDecoration(
        color: appTheme.white_A700,
        borderRadius: BorderRadius.circular(12.h),
        border: Border.all(color: appTheme.borderColor, width: 1.5.h),
      ),
      child: Stack(
        children: [
          Positioned(
            width: 50.h,
            height: 35.h,
            bottom: 0,
            right: 0,
            child: GestureDetector(
              onTap: () => _showDeleteConfirmDialog(provider, favori),
              child: Container(
                padding: EdgeInsets.all(4.h),
                decoration: BoxDecoration(
                  color: appTheme.errorColor.withValues(alpha: 0.1),
                  borderRadius: BorderRadius.only(
                    topLeft: Radius.circular(6.h),
                    bottomRight: Radius.circular(12.h),
                  ),
                ),
                child: Icon(
                  Icons.delete_outline,
                  color: appTheme.errorColor,
                  size: 20.h,
                ),
              ),
            ),
          ),
          Positioned(
            width: 50.h,
            height: 35.h,
            bottom: 0,
            left: 0,
            child: GestureDetector(
              onTap: () => provider.onFavoriteTapped(favori, context),
              child: Container(
                padding: EdgeInsets.all(4.h),
                decoration: BoxDecoration(
                  color: appTheme.teal_400_01.withValues(alpha: 0.1),
                  borderRadius: BorderRadius.only(
                    bottomLeft: Radius.circular(12.h),
                    topRight: Radius.circular(6.h),
                  ),
                ),
                child: Icon(
                  Icons.account_balance_wallet_outlined,
                  color: appTheme.teal_400_01,
                  size: 20.h,
                ),
              ),
            ),
          ),
          Center(
            child: Column(
              mainAxisAlignment: MainAxisAlignment.start,
              children: [
                SizedBox(height: 6.h),
                Flexible(
                  child: Tooltip(
                    message: favori.favoriNom ?? '',
                    triggerMode: TooltipTriggerMode.tap,
                    child: Text(
                      favori.favoriNom ?? '',
                      style: TextStyleHelper.instance.body14SemiBoldManrope
                          .copyWith(color: appTheme.black_900),
                      textAlign: TextAlign.center,
                      maxLines: 1,
                      overflow: TextOverflow.ellipsis,
                    ),
                  ),
                ),
                SizedBox(height: 18.h),
                Flexible(
                  child: Tooltip(
                    message: favori.selectedCritereDsg ?? '',
                    triggerMode: TooltipTriggerMode.tap,
                    child: Text(
                      favori.selectedCritereDsg ?? '',
                      style: TextStyleHelper.instance.body12MediumPoppins
                          .copyWith(color: appTheme.onSurfaceVariant),
                      textAlign: TextAlign.center,
                      maxLines: 1,
                      overflow: TextOverflow.ellipsis,
                    ),
                  ),
                ),
                SizedBox(height: 18.h),
                Flexible(
                  child: Tooltip(
                    message: favori.favoriReference ?? '',
                    triggerMode: TooltipTriggerMode.tap,
                    child: Text(
                      favori.favoriReference ?? '',
                      style: TextStyleHelper.instance.body12MediumPoppins
                          .copyWith(color: appTheme.onSurfaceVariant),
                      textAlign: TextAlign.center,
                      maxLines: 1,
                      overflow: TextOverflow.ellipsis,
                    ),
                  ),
                ),
              ],
            ),
          ),
        ],
      ),
    );
  }

  void _showDeleteConfirmDialog(
    FacturiersFavoritesProvider provider,
    dynamic favori,
  ) {
    showDialog(
      context: context,
      builder: (dialogContext) => AlertDialog(
        backgroundColor: appTheme.white_A700,
        shape: RoundedRectangleBorder(
          borderRadius: BorderRadius.circular(16.h),
        ),
        icon: Icon(
          Icons.delete_outline_rounded,
          color: appTheme.errorColor,
          size: 32.h,
        ),
        title: Text(
          'key_supprimer_favori'.tr,
          style: TextStyleHelper.instance.body14SemiBoldManrope.copyWith(
            color: appTheme.black_900,
          ),
          textAlign: TextAlign.center,
        ),
        content: Text(
          favori.favoriNom ?? '',
          style: TextStyleHelper.instance.body12MediumPoppins.copyWith(
            color: appTheme.black_900,
          ),
          textAlign: TextAlign.center,
        ),
        actions: [
          Row(
            children: [
              Expanded(
                child: OutlinedButton(
                  style: OutlinedButton.styleFrom(
                    side: BorderSide(color: appTheme.borderColor),
                    shape: RoundedRectangleBorder(
                      borderRadius: BorderRadius.circular(28.h),
                    ),
                    padding: EdgeInsets.symmetric(vertical: 12.h),
                  ),
                  onPressed: () => Navigator.of(dialogContext).pop(),
                  child: Text(
                    'key_annuler'.tr,
                    style: TextStyle(color: appTheme.onSurfaceVariant),
                  ),
                ),
              ),
              SizedBox(width: 12.h),
              Expanded(
                child: ElevatedButton(
                  style: ElevatedButton.styleFrom(
                    backgroundColor: appTheme.errorColor,
                    shape: RoundedRectangleBorder(
                      borderRadius: BorderRadius.circular(28.h),
                    ),
                    padding: EdgeInsets.symmetric(vertical: 12.h),
                  ),
                  onPressed: () async {
                    Navigator.of(dialogContext).pop();
                    await provider.deleteFavori(context, favori.favoriId);
                  },
                  child: Text(
                    'key_supprimer'.tr,
                    style: TextStyle(color: appTheme.onPrimary),
                  ),
                ),
              ),
            ],
          ),
        ],
      ),
    );
  }

  void _showAddFavoriteDialog(
    FacturiersFavoritesProvider provider,
    List<dynamic> criteres,
  ) async {
    final selectedCritereDsg = provider.getSelectedCritereDsg() ?? '';

    final result = await showDialog(
      context: context,
      builder: (context) => AddFavoriteDialog(
        options: criteres
            .map((e) => e['critere']['critereDsg'].toString())
            .toList(),
        selectedCritere: selectedCritereDsg,
        titleController: _titleController,
        referenceController: _referenceController,
        facturier: provider.getFacturierDsg()!,
      ),
    );

    if (result != null && result is List) {
      final nomFav = result[0] as String;
      final ref = result[1] as String;
      final critereDsg = result[2] as String;

      final critere = criteres.firstWhere(
        (e) => e['critere']['critereDsg'] == critereDsg,
      );
      final critereId = critere['facturierCritereId'] as int;
      if (!mounted) {
        return;
      }

      await provider.addFavori(context, nomFav, ref, critereId);

      _titleController.clear();
      _referenceController.clear();
    }
  }
}
