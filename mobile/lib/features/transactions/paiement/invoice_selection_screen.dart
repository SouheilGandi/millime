import 'package:flutter/material.dart';
import 'package:millime/core/app_export.dart';
import 'package:millime/localizationMillime/localization/app_localization.dart';
import 'package:millime/features/transactions/paiement/models/invoice_data.dart';

class InvoiceSelectionScreen extends StatelessWidget {
  const InvoiceSelectionScreen({Key? key}) : super(key: key);

  static Widget builder(BuildContext context) {
    return const InvoiceSelectionScreen();
  }

  @override
  Widget build(BuildContext context) {
    final arguments =
        ModalRoute.of(context)!.settings.arguments as Map<String, dynamic>;
    final invoices = arguments['invoices'] as List<InvoiceData>;
    final facturierDsg = arguments['facturierDsg'] as String;

    return Scaffold(
      backgroundColor: appTheme.backgroundColor,
      appBar: AppBar(
        backgroundColor: appTheme.backgroundColor,
        elevation: 0,
        leading: IconButton(
          icon: Icon(
            Icons.arrow_back_ios,
            color: appTheme.onBackground,
            size: 20,
          ),
          onPressed: () => Navigator.pop(context),
        ),
        title: Text(
          "${"key_select_invoice".tr} - $facturierDsg",
          style: TextStyle(
            color: appTheme.onBackground,
            fontSize: 16.fSize,
            fontWeight: FontWeight.w600,
          ),
        ),
        centerTitle: true,
      ),
      body: SafeArea(
        child: Column(
          children: [
            Expanded(
              child: ListView.builder(
                itemCount: invoices.length,
                itemBuilder: (context, index) {
                  final invoice = invoices[index];
                  return _buildInvoiceCard(context, invoice);
                },
              ),
            ),
          ],
        ),
      ),
    );
  }

  Widget _buildInvoiceCard(BuildContext context, InvoiceData invoice) {
    return Container(
      margin: const EdgeInsets.symmetric(horizontal: 16, vertical: 8),
      decoration: BoxDecoration(
        color: appTheme.surfaceColor,
        borderRadius: BorderRadius.circular(12),
        border: Border.all(color: appTheme.borderColor),
      ),
      child: InkWell(
        onTap: () {
          Navigator.of(context).pop(invoice);
          NavigatorService.pushNamed(
            AppRoutes.paiementScreen,
            arguments: {
              "facturier": invoice.facturierCode,
              "critere": invoice.refFactu,
              "reference": invoice.objectRef,
            },
          );
        },
        child: Padding(
          padding: const EdgeInsets.all(16),
          child: Column(
            crossAxisAlignment: CrossAxisAlignment.start,
            children: [
              Row(
                children: [
                  Expanded(
                    child: Column(
                      crossAxisAlignment: CrossAxisAlignment.start,
                      children: [
                        Text(
                          invoice.clientName,
                          style: TextStyle(
                            color: appTheme.onBackground,
                            fontSize: 14.fSize,
                            fontWeight: FontWeight.w600,
                          ),
                        ),
                        const SizedBox(height: 4),
                        Text(
                          invoice.objectRef,
                          style: TextStyle(
                            color: appTheme.onSurfaceVariant,
                            fontSize: 12.fSize,
                          ),
                        ),
                      ],
                    ),
                  ),
                ],
              ),
              const SizedBox(height: 12),
              Row(
                mainAxisAlignment: MainAxisAlignment.spaceBetween,
                children: [
                  Column(
                    crossAxisAlignment: CrossAxisAlignment.start,
                    children: [
                      Text(
                        "key_montant".tr,
                        style: TextStyle(
                          color: appTheme.onSurfaceVariant,
                          fontSize: 12.fSize,
                        ),
                      ),
                      Text(
                        invoice.montant,
                        style: TextStyle(
                          color: appTheme.primaryColor,
                          fontSize: 16.fSize,
                          fontWeight: FontWeight.w700,
                        ),
                      ),
                    ],
                  ),
                  Column(
                    crossAxisAlignment: CrossAxisAlignment.end,
                    children: [
                      Text(
                        "key_date_limite".tr,
                        style: TextStyle(
                          color: appTheme.onSurfaceVariant,
                          fontSize: 12.fSize,
                        ),
                      ),
                      Text(
                        invoice.dateExpiry,
                        style: TextStyle(
                          color: appTheme.errorColor,
                          fontSize: 14.fSize,
                          fontWeight: FontWeight.w500,
                        ),
                      ),
                    ],
                  ),
                ],
              ),
            ],
          ),
        ),
      ),
    );
  }
}
