
class ViremPerm {
  late int? viremPermId;  
  String? viremPermCanal;
  String? viremPermNo;
  String? viremPermDoRib;
  String? viremPermDoNom;
  String? viremPermDoPrenom;
  String? viremPermBenRib;
  String? viremPermBenNom;
  String? viremPermBenPrenom;
  double? viremPermMont;
  String? deviseCodeNum;
  String?  viremPermPeriodicite;
  DateTime? viremPermDateDeb;
  DateTime? viremPermDateFin;
  DateTime? viremPermCreationDate;

  String? sysUser;
  String? sysAction;
  String? sysAdresseIp;
  DateTime? sysDate;

  ViremPerm({
    this.viremPermId,
    this.viremPermCanal,
    this.viremPermNo,
    this.viremPermCreationDate,
    this.viremPermDoRib,
    this.viremPermDoNom,
    this.viremPermDoPrenom,
    this.viremPermBenRib,
    this.viremPermBenNom,
    this.viremPermBenPrenom,
    this.viremPermMont,
    this.deviseCodeNum,
    this.viremPermPeriodicite,
    this.viremPermDateDeb,
    this.viremPermDateFin,
    this.sysUser,
    this.sysAction,
    this.sysAdresseIp,
    this.sysDate,
  });

// Convert an instance to JSON
  Map<String, dynamic> toJson() {
    return {
      'viremPermId': viremPermId,
      'viremPermCanal': viremPermCanal,
      'viremPermNo': viremPermNo,
      'viremPermDoRib': viremPermDoRib,
      'viremPermDoNom': viremPermDoNom,
      'viremPermDoPrenom': viremPermDoPrenom,
      'viremPermBenRib': viremPermBenRib,
      'viremPermBenNom': viremPermBenNom,
      'viremPermBenPrenom': viremPermBenPrenom,
      'viremPermMont': viremPermMont,
      'deviseCodeNum': deviseCodeNum,
      'viremPermPeriodicite': viremPermPeriodicite,
      // Send dates as yyyy-MM-dd format for backend compatibility
      'viremPermDateDeb': viremPermDateDeb != null ? _formatDateForBackend(viremPermDateDeb!) : null,
      'viremPermDateFin': viremPermDateFin != null ? _formatDateForBackend(viremPermDateFin!) : null,
      'viremPermCreationDate': viremPermCreationDate?.toIso8601String(),
      'sysUser': sysUser,
      'sysAction': sysAction,
      'sysAdresseIp': sysAdresseIp,
      'sysDate': sysDate?.toIso8601String(),
    };
  }

  // /// Format date as yyyy-MM-dd for backend compatibility
  // static String _formatDateForBackend(DateTime date) {
  //   return '${date.year}-${date.month.toString().padLeft(2, '0')}-${date.day.toString().padLeft(2, '0')}';
  // }

  /// Format date as yyyy-MM-dd for backend compatibility
  static String _formatDateForBackend(DateTime? date) {
    if (date == null) {
      return '';
    }
    print('DEBUG: Formatting date for backend: $date');
    print('DEBUG: Formatting date for backend: ${date.year}-${date.month.toString().padLeft(2, '0')}-${date.day.toString().padLeft(2, '0')}');

    return '${date.year}-${date.month.toString().padLeft(2, '0')}-${date.day.toString().padLeft(2, '0')}T00:00:00.000+01:00';
  }



  // Create an instance from JSON
  factory ViremPerm.fromJson(Map<String, dynamic> json) {
    return ViremPerm(
      viremPermId: json['viremPermId'],
      viremPermCanal: json['viremPermCanal'],
      viremPermNo: json['viremPermNo'],
      viremPermDoRib: json['viremPermDoRib'],
      viremPermDoNom: json['viremPermDoNom'],
      viremPermDoPrenom: json['viremPermDoPrenom'],
      viremPermBenRib: json['viremPermBenRib'],
      viremPermBenNom: json['viremPermBenNom'],
      viremPermBenPrenom: json['viremPermBenPrenom'],
      viremPermMont: (json['viremPermMont'] as num?)?.toDouble(),
      deviseCodeNum: json['deviseCodeNum'],
      viremPermPeriodicite: json['viremPermPeriodicite'],
      viremPermDateDeb: json['viremPermDateDeb'] != null
          ? _parseDateFromBackend(json['viremPermDateDeb'])
          : null,
      viremPermDateFin: json['viremPermDateFin'] != null
          ? _parseDateFromBackend(json['viremPermDateFin'])
          : null,
      viremPermCreationDate: json['viremPermCreationDate'] != null
          ? DateTime.parse(json['viremPermCreationDate'])
          : null,
      sysUser: json['sysUser'],
      sysAction: json['sysAction'],
      sysAdresseIp: json['sysAdresseIp'],
      sysDate: json['sysDate'] != null ? DateTime.parse(json['sysDate']) : null,
    );
  }

  /// Parse date from backend (handles both yyyy-MM-dd and ISO formats)
  static DateTime? _parseDateFromBackend(dynamic dateValue) {
    if (dateValue == null) return null;
    final dateStr = dateValue.toString();
    try {
      return DateTime.parse(dateStr);
    } catch (e) {
      // Try parsing yyyy-MM-dd format
      final parts = dateStr.split('-');
      if (parts.length == 3) {
        return DateTime(
          int.parse(parts[0]),
          int.parse(parts[1]),
          int.parse(parts[2]),
        );
      }
      return null;
    }
  }
}
