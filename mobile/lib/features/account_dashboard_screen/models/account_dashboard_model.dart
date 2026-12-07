import 'dart:typed_data';
import 'service_item_model.dart';
import 'transaction_item_model.dart';

class AccountDashboardModel {
  AccountDashboardModel({
    this.balance,
    this.currencyCode,
    this.currencyDecimalPlaces,
    this.serviceItems,
    this.transactionItems,
    this.id,
    this.userAvatar,
    this.unreadNotificationsCount,
    this.isBalanceHidden,
  }) {
    balance = balance ?? 0.0;
    currencyCode = currencyCode ?? "TND";
    currencyDecimalPlaces = currencyDecimalPlaces ?? 3;
    serviceItems = serviceItems ?? [];
    transactionItems = transactionItems ?? [];
    id = id ?? "";
    userAvatar = userAvatar;
    unreadNotificationsCount = unreadNotificationsCount ?? 0;
    isBalanceHidden = isBalanceHidden ?? false;
  }

  double? balance;
  String? currencyCode;
  int? currencyDecimalPlaces;
  List<ServiceItemModel>? serviceItems;
  List<TransactionItemModel>? transactionItems;
  String? id;
  Uint8List? userAvatar;
  int? unreadNotificationsCount;
  bool? isBalanceHidden;
}
