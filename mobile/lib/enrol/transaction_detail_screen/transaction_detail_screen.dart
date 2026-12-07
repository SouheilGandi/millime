import 'package:flutter/material.dart';
import 'package:provider/provider.dart';
import 'package:millime/core/app_export.dart';
import 'package:millime/core/providers/reclamation_provider.dart';
import 'package:millime/core/utils/navigator_service.dart';
import 'package:millime/core/utils/size_utils.dart';
import 'package:millime/theme/text_style_helper.dart';
import 'package:millime/enrol/transaction_detail_screen/models/transaction_detail_model.dart';
import 'package:millime/enrol/transaction_detail_screen/provider/transaction_detail_provider.dart';
import 'package:millime/models/typeReclam.dart';

class TransactionDetailScreen extends StatefulWidget {
  final TransactionDetailModel transactionDetail;

  const TransactionDetailScreen({
    Key? key,
    required this.transactionDetail,
  }) : super(key: key);

  static Widget builder(BuildContext context, TransactionDetailModel transactionDetail) {
    return ChangeNotifierProvider<TransactionDetailProvider>(
      create: (context) {
        final provider = TransactionDetailProvider();
        // Try to get ReclamationProvider from context
        try {
          final reclamationProvider = context.read<ReclamationProvider>();
          provider.setReclamationProvider(reclamationProvider);
        } catch (e) {
          // ReclamationProvider not available in this context
          print('ReclamationProvider not available: $e');
        }
        return provider;
      },
      child: TransactionDetailScreen(transactionDetail: transactionDetail),
    );
  }

  @override
  State<TransactionDetailScreen> createState() => _TransactionDetailScreenState();
}

class _TransactionDetailScreenState extends State<TransactionDetailScreen> {
  final TextEditingController _descriptionController = TextEditingController();
  
  @override
  void initState() {
    super.initState();
    WidgetsBinding.instance.addPostFrameCallback((_) {
      _initializeProvider();
    });
  }

  void _initializeProvider() {
    final provider = context.read<TransactionDetailProvider>();
    // Initialize the provider with the transaction detail from the widget
    provider.initializeTransactionDetail(widget.transactionDetail);
  }

  @override
  void dispose() {
    _descriptionController.dispose();
    super.dispose();
  }

  @override
  Widget build(BuildContext context) {
    return Scaffold(
      backgroundColor: appTheme.gray_50_01,
      appBar: AppBar(
        title: Text(
          'Détails de la transaction',
          style: TextStyleHelper.instance.title16MediumManrope.copyWith(
            color: appTheme.onBackground,
          ),
        ),
        leading: GestureDetector(
          onTap: () => NavigatorService.goBack(),
          child: Icon(
            Icons.arrow_back,
            color: appTheme.onBackground,
          ),
        ),
        backgroundColor: appTheme.white_A700,
        elevation: 0,
      ),
      body: Consumer<TransactionDetailProvider>(
        builder: (context, provider, child) {
          final detail = widget.transactionDetail;
          
          return SingleChildScrollView(
            padding: EdgeInsets.all(20.h),
            child: Column(
              crossAxisAlignment: CrossAxisAlignment.start,
              children: [
                _buildTransactionInfo(detail),
                SizedBox(height: 20.h),
                _buildReclamationSection(context, provider, detail),
              ],
            ),
          );
        },
      ),
    );
  }

  Widget _buildTransactionInfo(TransactionDetailModel detail) {
    return Container(
      padding: EdgeInsets.all(16.h),
      decoration: BoxDecoration(
        color: appTheme.white_A700,
        borderRadius: BorderRadius.circular(12.h),
        boxShadow: [
          BoxShadow(
            color: appTheme.cyan_50_19,
            offset: Offset(2, 4),
            blurRadius: 50,
          ),
        ],
      ),
      child: Column(
        crossAxisAlignment: CrossAxisAlignment.start,
        children: [
          // Amount
          Center(
            child: Column(
              children: [
                Text(
                  '${detail.amount?.toStringAsFixed(3) ?? '0.000'} ${detail.currency ?? 'TND'}',
                  style: TextStyleHelper.instance.headline30MediumDMSans.copyWith(
                    color: appTheme.primaryColor,
                  ),
                ),
                SizedBox(height: 4.h),
                Container(
                  padding: EdgeInsets.symmetric(horizontal: 12.h, vertical: 4.h),
                  decoration: BoxDecoration(
                    color: appTheme.successColor.withOpacity(0.1),
                    borderRadius: BorderRadius.circular(20.h),
                  ),
                  child: Text(
                    detail.status ?? 'Succès',
                    style: TextStyleHelper.instance.label11MediumManrope.copyWith(
                      color: appTheme.successColor,
                    ),
                  ),
                ),
              ],
            ),
          ),
          SizedBox(height: 20.h),
          Divider(color: appTheme.gray_200),
          SizedBox(height: 16.h),
          
          // Transaction details
          _buildDetailRow('Type d\'opération', detail.typeOperation ?? '-'),
          _buildDetailRow('Référence', detail.transactionRef),
          _buildDetailRow('Date', detail.transactionDate != null 
              ? '${detail.transactionDate!.day}/${detail.transactionDate!.month}/${detail.transactionDate!.year}'
              : '-'),
          _buildDetailRow('Canal', detail.canal ?? '-'),
          if (detail.beneficiaryName != null && detail.beneficiaryName!.isNotEmpty)
            _buildDetailRow('Bénéficiaire', detail.beneficiaryName!),
          if (detail.beneficiaryPhone != null && detail.beneficiaryPhone!.isNotEmpty)
            _buildDetailRow('Téléphone bénéficiaire', detail.beneficiaryPhone!),
        ],
      ),
    );
  }

  Widget _buildDetailRow(String label, String value) {
    return Padding(
      padding: EdgeInsets.symmetric(vertical: 8.h),
      child: Row(
        mainAxisAlignment: MainAxisAlignment.spaceBetween,
        children: [
          Text(
            label,
            style: TextStyleHelper.instance.body14MediumManrope.copyWith(
              color: appTheme.onSurfaceVariant,
            ),
          ),
          Flexible(
            child: Text(
              value,
              style: TextStyleHelper.instance.body14SemiBoldManrope.copyWith(
                color: appTheme.onBackground,
              ),
              textAlign: TextAlign.end,
            ),
          ),
        ],
      ),
    );
  }

  Widget _buildReclamationSection(BuildContext context, TransactionDetailProvider provider, TransactionDetailModel detail) {
    // Show existing reclamation status
    if (detail.hasPendingReclamation) {
      return Container(
        padding: EdgeInsets.all(16.h),
        decoration: BoxDecoration(
          color: appTheme.secondaryColor.withOpacity(0.1),
          borderRadius: BorderRadius.circular(12.h),
          border: Border.all(color: appTheme.secondaryColor),
        ),
        child: Column(
          crossAxisAlignment: CrossAxisAlignment.start,
          children: [
            Row(
              children: [
                Icon(Icons.info_outline, color: appTheme.secondaryColor, size: 24.h),
                SizedBox(width: 8.h),
                Text(
                  'Réclamation existante',
                  style: TextStyleHelper.instance.title16BoldManrope.copyWith(
                    color: appTheme.secondaryColor,
                  ),
                ),
              ],
            ),
            SizedBox(height: 12.h),
            Text(
              'Vous avez déjà une réclamation en attente pour cette transaction.',
              style: TextStyleHelper.instance.body14MediumManrope,
            ),
            SizedBox(height: 8.h),
            Text(
              'Statut: ${detail.existingReclamationStatus ?? "En attente"}',
              style: TextStyleHelper.instance.body14SemiBoldManrope,
            ),
          ],
        ),
      );
    }

    // Show deadline info if applicable
    if (detail.reclamationDeadline != null && !detail.canReclaim) {
      return Container(
        padding: EdgeInsets.all(16.h),
        decoration: BoxDecoration(
          color: appTheme.errorColor.withOpacity(0.1),
          borderRadius: BorderRadius.circular(12.h),
          border: Border.all(color: appTheme.errorColor),
        ),
        child: Column(
          crossAxisAlignment: CrossAxisAlignment.start,
          children: [
            Row(
              children: [
                Icon(Icons.warning_amber, color: appTheme.errorColor, size: 24.h),
                SizedBox(width: 8.h),
                Text(
                  'Délai expiré',
                  style: TextStyleHelper.instance.title16BoldManrope.copyWith(
                    color: appTheme.errorColor,
                  ),
                ),
              ],
            ),
            SizedBox(height: 8.h),
            Text(
              'Le délai pour déposer une réclamation a expiré le ${detail.reclamationDeadline!.day}/${detail.reclamationDeadline!.month}/${detail.reclamationDeadline!.year}.',
              style: TextStyleHelper.instance.body14MediumManrope,
            ),
          ],
        ),
      );
    }

    // Show reclamation form if allowed
    if (detail.canReclaim) {
      return Container(
        padding: EdgeInsets.all(16.h),
        decoration: BoxDecoration(
          color: appTheme.white_A700,
          borderRadius: BorderRadius.circular(12.h),
          boxShadow: [
            BoxShadow(
              color: appTheme.cyan_50_19,
              offset: Offset(2, 4),
              blurRadius: 50,
            ),
          ],
        ),
        child: Column(
          crossAxisAlignment: CrossAxisAlignment.start,
          children: [
            Row(
              children: [
                Icon(Icons.report_problem_outlined, color: appTheme.primaryColor, size: 24.h),
                SizedBox(width: 8.h),
                Text(
                  'Signaler un problème',
                  style: TextStyleHelper.instance.title16BoldManrope.copyWith(
                    color: appTheme.primaryColor,
                  ),
                ),
              ],
            ),
            if (detail.reclamationDeadline != null) ...[
              SizedBox(height: 8.h),
              Text(
                'Vous avez jusqu\'au ${detail.reclamationDeadline!.day}/${detail.reclamationDeadline!.month}/${detail.reclamationDeadline!.year} pour déposer une réclamation.',
                style: TextStyleHelper.instance.body12RegularManrope.copyWith(
                  color: appTheme.onSurfaceVariant,
                ),
              ),
            ],
            SizedBox(height: 16.h),
            
            // Error message
            if (provider.error != null) ...[
              Container(
                padding: EdgeInsets.all(12.h),
                decoration: BoxDecoration(
                  color: appTheme.errorColor.withOpacity(0.1),
                  borderRadius: BorderRadius.circular(8.h),
                ),
                child: Row(
                  children: [
                    Icon(Icons.error_outline, color: appTheme.errorColor, size: 20.h),
                    SizedBox(width: 8.h),
                    Expanded(
                      child: Text(
                        provider.error!,
                        style: TextStyleHelper.instance.body12RegularManrope.copyWith(
                          color: appTheme.errorColor,
                        ),
                      ),
                    ),
                  ],
                ),
              ),
              SizedBox(height: 16.h),
            ],

            // Success message
            if (provider.successMessage != null) ...[
              Container(
                padding: EdgeInsets.all(12.h),
                decoration: BoxDecoration(
                  color: appTheme.successColor.withOpacity(0.1),
                  borderRadius: BorderRadius.circular(8.h),
                ),
                child: Row(
                  children: [
                    Icon(Icons.check_circle_outline, color: appTheme.successColor, size: 20.h),
                    SizedBox(width: 8.h),
                    Expanded(
                      child: Text(
                        provider.successMessage!,
                        style: TextStyleHelper.instance.body12RegularManrope.copyWith(
                          color: appTheme.successColor,
                        ),
                      ),
                    ),
                  ],
                ),
              ),
              SizedBox(height: 16.h),
            ],

            // Reclamation type selection
            Text(
              'Type de réclamation',
              style: TextStyleHelper.instance.body14SemiBoldManrope,
            ),
            SizedBox(height: 8.h),
            _buildReclamationTypeSelector(provider),
            SizedBox(height: 16.h),

            // Description
            Text(
              'Description du problème',
              style: TextStyleHelper.instance.body14SemiBoldManrope,
            ),
            SizedBox(height: 8.h),
            TextField(
              controller: _descriptionController,
              maxLines: 4,
              decoration: InputDecoration(
                hintText: 'Décrivez votre problème...',
                hintStyle: TextStyleHelper.instance.body14MediumManrope.copyWith(
                  color: appTheme.onSurfaceVariant,
                ),
                border: OutlineInputBorder(
                  borderRadius: BorderRadius.circular(8.h),
                  borderSide: BorderSide(color: appTheme.gray_300),
                ),
                enabledBorder: OutlineInputBorder(
                  borderRadius: BorderRadius.circular(8.h),
                  borderSide: BorderSide(color: appTheme.gray_300),
                ),
                focusedBorder: OutlineInputBorder(
                  borderRadius: BorderRadius.circular(8.h),
                  borderSide: BorderSide(color: appTheme.primaryColor),
                ),
                contentPadding: EdgeInsets.all(12.h),
              ),
              onChanged: provider.updateDescription,
            ),
            SizedBox(height: 20.h),

            // Submit button
            SizedBox(
              width: double.infinity,
              child: ElevatedButton(
                onPressed: provider.isSubmitting
                    ? null
                    : () => _submitReclamation(context, provider),
                style: ElevatedButton.styleFrom(
                  backgroundColor: appTheme.primaryColor,
                  foregroundColor: appTheme.white_A700,
                  padding: EdgeInsets.symmetric(vertical: 16.h),
                  shape: RoundedRectangleBorder(
                    borderRadius: BorderRadius.circular(12.h),
                  ),
                ),
                child: provider.isSubmitting
                    ? SizedBox(
                        height: 20.h,
                        width: 20.h,
                        child: CircularProgressIndicator(
                          strokeWidth: 2.h,
                          color: appTheme.white_A700,
                        ),
                      )
                    : Text(
                        'Soumettre la réclamation',
                        style: TextStyleHelper.instance.title16SemiBoldManrope.copyWith(
                          color: appTheme.white_A700,
                        ),
                      ),
              ),
            ),
          ],
        ),
      );
    }

    // Default - no reclamation possible
    return Container(
      padding: EdgeInsets.all(16.h),
      decoration: BoxDecoration(
        color: appTheme.surfaceColor,
        borderRadius: BorderRadius.circular(12.h),
      ),
      child: Text(
        'Cette transaction n\'est pas éligible pour une réclamation.',
        style: TextStyleHelper.instance.body14MediumManrope.copyWith(
          color: appTheme.onSurfaceVariant,
        ),
      ),
    );
  }

  Widget _buildReclamationTypeSelector(TransactionDetailProvider provider) {
    // Common reclamation types
    final types = [
      TypeReclam(typeReclamId: 1, typeReclamCode: 'PAIEMENT_ERRONE', typeReclamDsg: 'Paiement erroné'),
      TypeReclam(typeReclamId: 2, typeReclamCode: 'MONTANT_INCORRECT', typeReclamDsg: 'Montant incorrect'),
      TypeReclam(typeReclamId: 3, typeReclamCode: 'BENEFICIAIRE_INCORRECT', typeReclamDsg: 'Bénéficiaire incorrect'),
      TypeReclam(typeReclamId: 4, typeReclamCode: 'TRANSACTION_NON_RECUE', typeReclamDsg: 'Transaction non reçue'),
      TypeReclam(typeReclamId: 5, typeReclamCode: 'AUTRE', typeReclamDsg: 'Autre'),
    ];

    return Wrap(
      spacing: 8.h,
      runSpacing: 8.h,
      children: types.map((type) {
        final isSelected = provider.selectedReclamationType?.typeReclamId == type.typeReclamId;
        return GestureDetector(
          onTap: () => provider.selectReclamationType(type),
          child: Container(
            padding: EdgeInsets.symmetric(horizontal: 12.h, vertical: 8.h),
            decoration: BoxDecoration(
              color: isSelected ? appTheme.primaryColor : appTheme.surfaceColor,
              borderRadius: BorderRadius.circular(20.h),
              border: Border.all(
                color: isSelected ? appTheme.primaryColor : appTheme.borderColor,
              ),
            ),
            child: Text(
              type.typeReclamDsg ?? '',
              style: TextStyleHelper.instance.body12RegularDMSans.copyWith(
                color: isSelected ? appTheme.white_A700 : appTheme.onSurface,
              ),
            ),
          ),
        );
      }).toList(),
    );
  }

  void _submitReclamation(BuildContext context, TransactionDetailProvider provider) async {
    // Get user's name and phone from AuthProvider via ReclamationProvider
    final reclamationProvider = provider.reclamationProvider;
    final userName = reclamationProvider?.getUserFullName() ?? 'Test User';
    final userTel = reclamationProvider?.getUserPhone() ?? '';
    
    final success = await provider.submitReclamation(context, userTel, userName);
    if (success && mounted) {
      ScaffoldMessenger.of(context).showSnackBar(
        SnackBar(
          content: Text('Réclamation soumise avec succès'),
          backgroundColor: appTheme.successColor,
        ),
      );
    }
  }
}
