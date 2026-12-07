/// Transaction data from notification
class TransactionData {
  final double? soldeDestinataireApres;
  final String? typeOperation;
  final DateTime? transactionDate;
  final String? beneficiaire;
  final double? amount;
  final String? reference; // Add reference field to link with transaction details
  TransactionData({
    this.soldeDestinataireApres,
    this.typeOperation,
    this.transactionDate,
    this.beneficiaire,
    this.amount,
    this.reference
  });

  factory TransactionData.fromJson(Map<String, dynamic> json) {
    return TransactionData(
      soldeDestinataireApres: (json['soldeDestinataireApres'] as num?)?.toDouble(),
      typeOperation: json['typeOperation'],
      transactionDate: json['transactionDate'] != null
          ? DateTime.tryParse(json['transactionDate'])
          : null,
      beneficiaire: json['beneficiaire'],
      amount: (json['amount'] as num?)?.toDouble(),
      reference: json['reference'], // Add reference if available in the backend response
    );
  }

  Map<String, dynamic> toJson() {
    return {
      'soldeDestinataireApres': soldeDestinataireApres,
      'typeOperation': typeOperation,
      'transactionDate': transactionDate?.toIso8601String(),
      'beneficiaire': beneficiaire,
      'amount': amount,
      'reference': reference, // Include reference in JSON if needed
    };
  }
}

class Notif {
  late String? methode;
  late String? destinataire;
  late String? source;
  late String? subject;

  late String? message;
  late String? notifId;  // Changed from int? to String? to fix parsing error
  late DateTime? notifDate;
  late bool? lue;

  // NEW: Transaction data from backend
  TransactionData? transactionData;

  Notif({
    this.notifId, 
    this.message, 
    this.destinataire, 
    this.source, 
    this.subject, 

    this.methode,
    this.notifDate,
    this.lue,
    this.transactionData,
  });

  factory Notif.fromJson(Map<String, dynamic> json) {
    return Notif(
      notifId: json['notifId']?.toString(),  // Convert to String to handle both int and string
      message: json['message'], 

      destinataire: json['destinataire'],
      source: json['source'],
      subject: json['subject'], 

      methode: json['methode'], 
      notifDate: (json['notifDate'] == null) ? null : DateTime.parse(json['notifDate']),

      //notifDate: json['notifDate'], //4
      lue: json['lue'],

      // Parse transactionData if present
      transactionData: json['transactionData'] != null
          ? TransactionData.fromJson(json['transactionData'])
          : null,
    );
  }

   static List<Notif> sort(List<Notif> notifications) {
    notifications.sort((a, b)   
    {     
      if  (a.notifDate==null)
        return -1;
      else if (b.notifDate==null )
        return 1;

      //return a.notifDate!.compareTo(b.notifDate! ); 
      return b.notifDate!.compareTo(a.notifDate! ); 

      
    });
    return notifications;
  }
}
