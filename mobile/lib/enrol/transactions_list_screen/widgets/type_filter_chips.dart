import 'package:flutter/material.dart';

import '../../../core/app_export.dart';
import '../provider/transactions_list_provider.dart';

/// Filter chips widget for Type selection (Credit, Debit, ONUS, OFFUS)
/// Multi-select enabled
class TypeFilterChips extends StatefulWidget {
  final TransactionsListProvider provider;

  const TypeFilterChips({
    super.key,
    required this.provider,
  });

  @override
  State<TypeFilterChips> createState() => _TypeFilterChipsState();
}

class _TypeFilterChipsState extends State<TypeFilterChips> {
  final ScrollController _scrollController = ScrollController();

  @override
  void dispose() {
    _scrollController.dispose();
    super.dispose();
  }

  @override
  Widget build(BuildContext context) {
    final selectedTypes = widget.provider.selectedTypes;

    return SizedBox(
      height: 32.h,
      child: ListView.separated(
        controller: _scrollController,
        scrollDirection: Axis.horizontal,
        itemCount: _typeOptions.length,
        separatorBuilder: (context, index) => SizedBox(width: 8.h),
        itemBuilder: (context, index) {
          final option = _typeOptions[index];
          final isSelected = selectedTypes.contains(option.value);
          return FilterChip(
            label: Text(
              option.label,
              style: TextStyleHelper.instance.label11MediumInter.copyWith(
                color: isSelected ? appTheme.white_A700 : appTheme.primaryColor,
              ),
            ),
            selected: isSelected,
            selectedColor: appTheme.primaryColor,
            backgroundColor: Colors.transparent,
            side: BorderSide(color: appTheme.primaryColor),
            onSelected: (selected) {
              widget.provider.toggleType(option.value);
            },
          );
        },
      ),
    );
  }

  static final List<_TypeOption> _typeOptions = [
    _TypeOption('Crédit', 'credit'),
    _TypeOption('Débit', 'debit'),
    _TypeOption('ONUS', 'onus'),
    _TypeOption('OFFUS', 'offus'),
  ];
}

class _TypeOption {
  final String label;
  final String value;

  _TypeOption(this.label, this.value);
}
