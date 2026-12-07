import 'package:flutter/material.dart';
import 'package:millime/localizationMillime/localization/app_localization.dart';
import 'package:millime/widgets/app_bar/custom_app_bar_v2.dart';

import '../../../core/app_export.dart';
import '../../favorites_screen/models/favori_model.dart';
import '../provider/bills_hub_provider.dart';
import '../widgets/add_favori_sheet.dart';

/// Combined screen for bill management:
///   • Tab 1 ("Mes factures")  — saved favorites, one-tap pay.
///   • Tab 2 ("Nouveau paiement") — facturier picker for one-off payments.
class BillsHubScreen extends StatefulWidget {
  const BillsHubScreen({super.key});

  static Widget builder(BuildContext context) {
    return ChangeNotifierProvider<BillsHubProvider>(
      create: (_) => BillsHubProvider(),
      builder: (_, __) => const BillsHubScreen(),
    );
  }

  @override
  State<BillsHubScreen> createState() => _BillsHubScreenState();
}

class _BillsHubScreenState extends State<BillsHubScreen>
    with SingleTickerProviderStateMixin {
  late final TabController _tabController;

  @override
  void initState() {
    super.initState();
    _tabController = TabController(length: 2, vsync: this);
    WidgetsBinding.instance.addPostFrameCallback((_) {
      context.read<BillsHubProvider>().initialize(context);
    });
  }

  @override
  void dispose() {
    _tabController.dispose();
    super.dispose();
  }

  @override
  Widget build(BuildContext context) {
    return Scaffold(
      backgroundColor: appTheme.white_A700,
      appBar: CustomAppBarV2(title: 'key_pai_facture'.tr),
      body: Column(
        children: [
          _buildTabBar(),
          Expanded(
            child: TabBarView(
              controller: _tabController,
              children: [_buildFavorisTab(), _buildFacturierGridTab()],
            ),
          ),
        ],
      ),
      floatingActionButton: AnimatedBuilder(
        animation: _tabController,
        builder: (_, __) {
          // FAB only on Tab 1 (Mes factures)
          if (_tabController.index != 0) return const SizedBox.shrink();
          return Consumer<BillsHubProvider>(
            builder: (_, p, __) => FloatingActionButton.extended(
              onPressed: () => AddFavoriSheet.show(context, p),
              backgroundColor: appTheme.primaryColor,
              foregroundColor: appTheme.onPrimary,
              icon: const Icon(Icons.add),
              label: Text('key_ajouter'.tr),
            ),
          );
        },
      ),
    );
  }

  Widget _buildTabBar() {
    return Container(
      margin: EdgeInsets.fromLTRB(16.h, 12.h, 16.h, 8.h),
      decoration: BoxDecoration(
        color: appTheme.primaryColor.withValues(alpha: 0.06),
        borderRadius: BorderRadius.circular(28.h),
      ),
      child: TabBar(
        controller: _tabController,
        indicator: BoxDecoration(
          color: appTheme.primaryColor,
          borderRadius: BorderRadius.circular(28.h),
        ),
        indicatorSize: TabBarIndicatorSize.tab,
        dividerColor: Colors.transparent,
        labelColor: appTheme.onPrimary,
        unselectedLabelColor: appTheme.onSurfaceVariant,
        labelStyle: const TextStyle(fontSize: 14, fontWeight: FontWeight.w600),
        unselectedLabelStyle: const TextStyle(
          fontSize: 14,
          fontWeight: FontWeight.w500,
        ),
        tabs: [
          Tab(text: 'key_mes_factures'.tr),
          Tab(text: 'key_nouveau_paiement'.tr),
        ],
      ),
    );
  }

  // ─────────── Tab 1: Mes factures ───────────

  Widget _buildFavorisTab() {
    return Consumer<BillsHubProvider>(
      builder: (_, p, __) {
        if (p.isLoading) {
          return Center(
            child: CircularProgressIndicator(color: appTheme.primaryColor),
          );
        }
        if (p.favoris.isEmpty) {
          return _buildEmptyFavoris(p);
        }
        return RefreshIndicator(
          onRefresh: p.loadAllFavoris,
          color: appTheme.primaryColor,
          child: ListView.separated(
            padding: EdgeInsets.fromLTRB(16.h, 8.h, 16.h, 96.h),
            itemCount: p.favoris.length,
            separatorBuilder: (_, __) => SizedBox(height: 10.h),
            itemBuilder: (_, i) => _favoriTile(p, p.favoris[i]),
          ),
        );
      },
    );
  }

  Widget _buildEmptyFavoris(BillsHubProvider p) {
    // Top 3 most-used facturiers in Tunisia — surfaced as one-tap quick-starts.
    // Tapping any of them opens the add sheet with that facturier preselected,
    // skipping the picker step entirely.
    final quickStart = p.facturiers.take(3).toList();

    return SingleChildScrollView(
      padding: EdgeInsets.fromLTRB(20.h, 24.h, 20.h, 96.h),
      child: Column(
        crossAxisAlignment: CrossAxisAlignment.stretch,
        children: [
          // Hero illustration
          Container(
            height: 88.h,
            width: 88.h,
            margin: EdgeInsets.symmetric(vertical: 8.h),
            decoration: BoxDecoration(
              color: appTheme.primaryColor.withValues(alpha: 0.08),
              shape: BoxShape.circle,
            ),
            alignment: Alignment.center,
            child: Icon(
              Icons.bookmark_add_outlined,
              size: 44.h,
              color: appTheme.primaryColor,
            ),
          ),
          SizedBox(height: 16.h),
          Text(
            'key_no_favoris'.tr,
            style: TextStyleHelper.instance.title16SemiBoldPoppins.copyWith(
              color: appTheme.black_900,
            ),
            textAlign: TextAlign.center,
          ),
          SizedBox(height: 6.h),
          Text(
            'key_add_first_favori'.tr,
            style: TextStyleHelper.instance.body12MediumPoppins.copyWith(
              color: appTheme.onSurfaceVariant,
            ),
            textAlign: TextAlign.center,
          ),
          SizedBox(height: 28.h),

          // Quick-start label
          Padding(
            padding: EdgeInsets.symmetric(horizontal: 4.h),
            child: Text(
              'key_quick_start'.tr,
              style: TextStyleHelper.instance.body12MediumPoppins.copyWith(
                color: appTheme.onSurfaceVariant,
                fontWeight: FontWeight.w600,
              ),
            ),
          ),
          SizedBox(height: 10.h),

          // 3 large quick-start cards (Steg, Sonede, Topnet)
          Row(
            children: [
              for (int i = 0; i < quickStart.length; i++) ...[
                Expanded(
                  child: _quickStartCard(
                    quickStart[i],
                    () => AddFavoriSheet.show(
                      context,
                      p,
                      prefilledFacturier: quickStart[i],
                    ),
                  ),
                ),
                if (i < quickStart.length - 1) SizedBox(width: 10.h),
              ],
            ],
          ),

          SizedBox(height: 18.h),

          // Subtle "or pick another" link → opens full picker
          Center(
            child: TextButton.icon(
              onPressed: () => AddFavoriSheet.show(context, p),
              icon: Icon(
                Icons.tune,
                size: 16.h,
                color: appTheme.primaryColor,
              ),
              label: Text(
                'key_choisir_autre_facturier'.tr,
                style: TextStyle(
                  color: appTheme.primaryColor,
                  fontWeight: FontWeight.w600,
                ),
              ),
            ),
          ),
        ],
      ),
    );
  }

  Widget _quickStartCard(FacturierEntry entry, VoidCallback onTap) {
    return Material(
      color: appTheme.white_A700,
      elevation: 1,
      shadowColor: appTheme.cyan_900.withValues(alpha: 0.18),
      borderRadius: BorderRadius.circular(14.h),
      child: InkWell(
        borderRadius: BorderRadius.circular(14.h),
        onTap: onTap,
        child: Container(
          padding: EdgeInsets.symmetric(vertical: 16.h, horizontal: 8.h),
          decoration: BoxDecoration(
            borderRadius: BorderRadius.circular(14.h),
            border: Border.all(
              color: appTheme.primaryColor.withValues(alpha: 0.2),
            ),
          ),
          child: Column(
            mainAxisAlignment: MainAxisAlignment.center,
            children: [
              Container(
                padding: EdgeInsets.all(10.h),
                decoration: BoxDecoration(
                  color: appTheme.primaryColor.withValues(alpha: 0.06),
                  shape: BoxShape.circle,
                ),
                child: CustomImageView(
                  imagePath: facturierIconPath(entry.iconAsset),
                  height: 26.h,
                  width: 26.h,
                ),
              ),
              SizedBox(height: 8.h),
              Text(
                entry.titleKey.tr,
                style: TextStyleHelper.instance.body12MediumPoppins.copyWith(
                  color: appTheme.black_900,
                  fontWeight: FontWeight.w600,
                ),
                textAlign: TextAlign.center,
                maxLines: 1,
                overflow: TextOverflow.ellipsis,
              ),
              SizedBox(height: 4.h),
              Container(
                padding: EdgeInsets.symmetric(horizontal: 6.h, vertical: 2.h),
                decoration: BoxDecoration(
                  color: appTheme.primaryColor.withValues(alpha: 0.1),
                  borderRadius: BorderRadius.circular(6.h),
                ),
                child: Row(
                  mainAxisSize: MainAxisSize.min,
                  children: [
                    Icon(Icons.add, size: 10.h, color: appTheme.primaryColor),
                    SizedBox(width: 2.h),
                    Text(
                      'key_ajouter'.tr,
                      style: TextStyle(
                        fontSize: 10,
                        color: appTheme.primaryColor,
                        fontWeight: FontWeight.w600,
                      ),
                    ),
                  ],
                ),
              ),
            ],
          ),
        ),
      ),
    );
  }

  Widget _favoriTile(BillsHubProvider p, FavoriModel favori) {
    final facturierCode =
        favori.facturierCritere?.facturier?.facturierAgregateurCode ?? '';
    final entry = p.findFacturierByCode(facturierCode);
    final iconPath = entry != null ? facturierIconPath(entry.iconAsset) : '';
    final facturierName =
        favori.facturierCritere?.facturier?.facturierDsg ??
        (entry?.titleKey.tr ?? '');

    return Dismissible(
      key: ValueKey('favori-${favori.favoriId}'),
      direction: DismissDirection.endToStart,
      confirmDismiss: (_) => _confirmDelete(favori),
      onDismissed: (_) async {
        await p.deleteFavori(favori.favoriId ?? 0);
      },
      background: Container(
        alignment: Alignment.centerRight,
        padding: EdgeInsets.only(right: 24.h),
        decoration: BoxDecoration(
          color: appTheme.errorColor,
          borderRadius: BorderRadius.circular(14.h),
        ),
        child: Icon(Icons.delete_outline, color: Colors.white, size: 24.h),
      ),
      child: Material(
        color: appTheme.white_A700,
        elevation: 1,
        shadowColor: appTheme.cyan_900.withValues(alpha: 0.15),
        borderRadius: BorderRadius.circular(14.h),
        child: InkWell(
          borderRadius: BorderRadius.circular(14.h),
          onTap: () => p.onFavoriTapped(favori),
          child: Container(
            padding: EdgeInsets.all(14.h),
            decoration: BoxDecoration(
              borderRadius: BorderRadius.circular(14.h),
              border: Border.all(
                color: appTheme.primaryColor.withValues(alpha: 0.18),
              ),
            ),
            child: Row(
              children: [
                Container(
                  height: 48.h,
                  width: 48.h,
                  decoration: BoxDecoration(
                    color: appTheme.primaryColor.withValues(alpha: 0.08),
                    borderRadius: BorderRadius.circular(12.h),
                  ),
                  alignment: Alignment.center,
                  child: iconPath.isNotEmpty
                      ? CustomImageView(
                          imagePath: iconPath,
                          height: 28.h,
                          width: 28.h,
                        )
                      : Icon(
                          Icons.receipt_long_outlined,
                          color: appTheme.primaryColor,
                          size: 24.h,
                        ),
                ),
                SizedBox(width: 12.h),
                Expanded(
                  child: Column(
                    crossAxisAlignment: CrossAxisAlignment.start,
                    children: [
                      Text(
                        favori.favoriNom ?? '',
                        style: TextStyleHelper.instance.title16SemiBoldPoppins
                            .copyWith(color: appTheme.black_900),
                        maxLines: 1,
                        overflow: TextOverflow.ellipsis,
                      ),
                      SizedBox(height: 2.h),
                      Text(
                        '$facturierName · ${favori.favoriReference ?? ''}',
                        style: TextStyleHelper.instance.body12MediumPoppins
                            .copyWith(color: appTheme.onSurfaceVariant),
                        maxLines: 1,
                        overflow: TextOverflow.ellipsis,
                      ),
                    ],
                  ),
                ),
                Icon(
                  Icons.arrow_forward_ios,
                  size: 16.h,
                  color: appTheme.primaryColor,
                ),
              ],
            ),
          ),
        ),
      ),
    );
  }

  Future<bool?> _confirmDelete(FavoriModel favori) {
    return showDialog<bool>(
      context: context,
      builder: (ctx) => AlertDialog(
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
          style: TextStyle(color: appTheme.black_900),
          textAlign: TextAlign.center,
        ),
        content: Text(
          favori.favoriNom ?? '',
          style: TextStyle(color: appTheme.black_900),
          textAlign: TextAlign.center,
        ),
        actions: [
          Row(
            children: [
              Expanded(
                child: OutlinedButton(
                  onPressed: () => Navigator.pop(ctx, false),
                  child: Text('key_annuler'.tr),
                ),
              ),
              SizedBox(width: 12.h),
              Expanded(
                child: ElevatedButton(
                  style: ElevatedButton.styleFrom(
                    backgroundColor: appTheme.errorColor,
                  ),
                  onPressed: () => Navigator.pop(ctx, true),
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

  // ─────────── Tab 2: Nouveau paiement ───────────

  Widget _buildFacturierGridTab() {
    return Consumer<BillsHubProvider>(
      builder: (_, p, __) {
        return GridView.builder(
          padding: EdgeInsets.all(16.h),
          gridDelegate: SliverGridDelegateWithFixedCrossAxisCount(
            crossAxisCount: 2,
            mainAxisSpacing: 12.h,
            crossAxisSpacing: 12.h,
            childAspectRatio: 1.0,
          ),
          itemCount: p.facturiers.length,
          itemBuilder: (_, i) {
            final f = p.facturiers[i];
            return _facturierCard(f, () => p.onFacturierTapped(f.code));
          },
        );
      },
    );
  }

  Widget _facturierCard(FacturierEntry entry, VoidCallback onTap) {
    return Material(
      color: appTheme.white_A700,
      elevation: 2,
      shadowColor: appTheme.cyan_900.withValues(alpha: 0.15),
      borderRadius: BorderRadius.circular(16.h),
      child: InkWell(
        borderRadius: BorderRadius.circular(16.h),
        onTap: onTap,
        child: Container(
          decoration: BoxDecoration(
            borderRadius: BorderRadius.circular(16.h),
            border: Border.all(
              color: appTheme.primaryColor.withValues(alpha: 0.3),
            ),
          ),
          child: Column(
            mainAxisAlignment: MainAxisAlignment.center,
            children: [
              Container(
                padding: EdgeInsets.all(16.h),
                decoration: BoxDecoration(
                  color: appTheme.primaryColor.withValues(alpha: 0.08),
                  shape: BoxShape.circle,
                ),
                child: CustomImageView(
                  imagePath: facturierIconPath(entry.iconAsset),
                  height: 36.h,
                  width: 36.h,
                ),
              ),
              SizedBox(height: 12.h),
              Padding(
                padding: EdgeInsets.symmetric(horizontal: 8.h),
                child: Text(
                  entry.titleKey.tr,
                  style: TextStyleHelper.instance.title16SemiBoldPoppins
                      .copyWith(color: appTheme.black_900),
                  textAlign: TextAlign.center,
                  maxLines: 2,
                  overflow: TextOverflow.ellipsis,
                ),
              ),
            ],
          ),
        ),
      ),
    );
  }
}
