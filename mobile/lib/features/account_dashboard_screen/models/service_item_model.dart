import 'package:flutter/material.dart';

/// This class is used for service items in the services section.

class ServiceItemModel {
  ServiceItemModel({this.icon, this.title, this.id, this.icon2}) {
    icon = icon ?? "";
    title = title ?? "";
    id = id ?? "";
    icon2 = icon2;
  }

  String? icon;
  String? title;
  String? id;
  IconData? icon2;
}
