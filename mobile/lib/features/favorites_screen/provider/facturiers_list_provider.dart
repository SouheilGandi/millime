import 'package:flutter/material.dart';
import 'package:millime/localizationMillime/localization/app_localization.dart';

import '../../../core/app_export.dart';

import '../models/facturiers_list_model.dart';

class FacturiersListProvider extends ChangeNotifier {
  FacturiersListModel facturiersListModel = FacturiersListModel();

  void initialize() {
    _initializeFacturierItems();
    notifyListeners();
  }

  void _initializeFacturierItems() {
    facturiersListModel.facturierItems = [
      FacturierItemModel(
        type: 'electric',
        title: 'key_facture_steg'.tr,
        description: '',
        icon: ImageConstant.imgSteg,
        iconWidth: 70,
        iconHeight: 60,
      ),
      FacturierItemModel(
        type: 'water',
        title: 'key_factur_sonede'.tr,
        description: '',
        icon: ImageConstant.imgSonede,
        iconWidth: 66,
        iconHeight: 72,
      ),
      FacturierItemModel(
        type: 'sta',
        title: 'key_services_autoroute'.tr,
        description: '',
        icon: ImageConstant.imgAutoroute,
        iconWidth: 64,
        iconHeight: 62,
      ),
      FacturierItemModel(
        type: 'internet',
        title: 'key_facture_topnet'.tr,
        description: '',
        icon: ImageConstant.imgWifi,
        iconWidth: 66,
        iconHeight: 72,
      ),
      FacturierItemModel(
        type: 'cnte',
        title: 'key_services_scolarite'.tr,
        description: '',
        icon: ImageConstant.imgSchool,
        iconWidth: 66,
        iconHeight: 72,
      ),
    ];
  }

  void onFacturierTapped(String facturierType, BuildContext context) {
    // Map facturier types to codes
    final facturierMap = {
      'electric': '701', // STEG
      'water': '502', // SONEDE
      'internet': '600', // TOPNET
      'sta': '003', // STA
      'cnte': '004', // CNTE
    };

    final facturierCode = facturierMap[facturierType];

    if (facturierCode != null) {
      NavigatorService.pushNamed(
        AppRoutes.facturiersFavoritesScreen,
        arguments: {"facturier": facturierCode},
      );
    } else {
      debugPrint('Selected facturier type: $facturierType');
    }
  }
}
