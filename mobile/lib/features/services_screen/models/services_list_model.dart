// ignore_for_file: must_be_immutable

import 'package:flutter/material.dart';

/// Service item model for the services list screen
class ServiceItemModel {
  ServiceItemModel({
    this.id,
    this.title,
    this.description,
    this.icon,
    this.icon2,
    this.iconWidth,
    this.iconHeight,
  }) {
    id = id ?? '';
    title = title ?? '';
    description = description ?? '';
    icon = icon ?? '';
    iconWidth = iconWidth ?? 0;
    iconHeight = iconHeight ?? 0;
    icon2 = icon2;
  }

  String? id;
  String? title;
  String? description;
  String? icon;
  int? iconWidth;
  int? iconHeight;
  IconData? icon2;

  factory ServiceItemModel.fromJson(Map<String, dynamic> json) {
    return ServiceItemModel(
      id: json['id'],
      title: json['title'],
      description: json['description'],
      icon: json['icon'],
      iconWidth: json['iconWidth'],
      iconHeight: json['iconHeight'],
    );
  }
}

class ServicesListModel {
  List<ServiceItemModel>? serviceItems;

  ServicesListModel({this.serviceItems});

  factory ServicesListModel.fromJson(Map<String, dynamic> json) {
    return ServicesListModel(
      serviceItems: (json['serviceItems'] as List<dynamic>?)
          ?.map((e) => ServiceItemModel.fromJson(e))
          .toList(),
    );
  }
}
