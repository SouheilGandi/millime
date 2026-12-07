import 'package:flutter/material.dart';
import 'package:millime/localizationMillime/localization/app_localization.dart';
import '../../../core/app_export.dart';
import '../models/bill_payment_selection_model.dart';

class BillPaymentSelectionProvider extends ChangeNotifier {
  BillPaymentSelectionModel billPaymentModel = BillPaymentSelectionModel();

  void initialize() {
    _initializeBillOptions();
    notifyListeners();
  }

  void _initializeBillOptions() {
    billPaymentModel.billOptions = [
      BillOptionModel(
        type: 'electric',
        title: 'key_facture_steg'.tr,
        description: '',
        icon: ImageConstant.imgSteg,
        iconWidth: 70,
        iconHeight: 76,
      ),
      BillOptionModel(
        type: 'water',
        title: 'key_factur_sonede'.tr,
        description: '',
        icon: ImageConstant.imgSonede,
        iconWidth: 66,
        iconHeight: 72,
      ),
      BillOptionModel(
        type: 'internet',
        title: 'key_facture_topnet'.tr,
        description: '',
        icon: ImageConstant.imgWifi,
        iconWidth: 66,
        iconHeight: 72,
      ),
      BillOptionModel(
        type: 'sta',
        title: 'key_services_autoroute'.tr,
        description: '',
        icon: ImageConstant.imgAutoroute,
        iconWidth: 64,
        iconHeight: 62,
      ),

      BillOptionModel(
        type: 'cnte',
        title: 'key_services_scolarite'.tr,
        description: '',
        icon: ImageConstant.imgSchool,
        iconWidth: 66,
        iconHeight: 72,
      ),
    ];
  }

  void onBillOptionTapped(String billType, BuildContext context) {
    // Map bill types to facturier codes
    final facturierMap = {
      'electric': '701', // STEG
      'water': '502', // SONEDE
      'internet': '600', // TOPNET
      'sta': '003', // STA
      'cnte': '004', // CNTE
    };

    final facturierCode = facturierMap[billType];

    if (facturierCode != null) {
      NavigatorService.pushNamed(
        AppRoutes.paiementScreen,
        arguments: {"facturier": facturierCode},
      );
    } else {
      print('Selected bill type: $billType');
    }
  }
}
