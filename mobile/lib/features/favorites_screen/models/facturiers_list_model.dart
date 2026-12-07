// ignore_for_file: must_be_immutable

class FacturierItemModel {
  FacturierItemModel({
    this.type,
    this.title,
    this.description,
    this.icon,
    this.iconWidth,
    this.iconHeight,
  }) {
    type = type ?? '';
    title = title ?? '';
    description = description ?? '';
    icon = icon ?? '';
    iconWidth = iconWidth ?? 0;
    iconHeight = iconHeight ?? 0;
  }

  String? type;
  String? title;
  String? description;
  String? icon;
  int? iconWidth;
  int? iconHeight;

  factory FacturierItemModel.fromJson(Map<String, dynamic> json) {
    return FacturierItemModel(
      type: json['type'],
      title: json['title'],
      description: json['description'],
      icon: json['icon'],
      iconWidth: json['iconWidth'],
      iconHeight: json['iconHeight'],
    );
  }
}

class FacturiersListModel {
  List<FacturierItemModel>? facturierItems;

  FacturiersListModel({this.facturierItems});

  factory FacturiersListModel.fromJson(Map<String, dynamic> json) {
    return FacturiersListModel(
      facturierItems: (json['facturierItems'] as List<dynamic>?)
          ?.map((e) => FacturierItemModel.fromJson(e))
          .toList(),
    );
  }
}
