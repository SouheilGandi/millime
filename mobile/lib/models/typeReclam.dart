


class TypeReclam {
  late String? typeReclamCode;
  late String? typeReclamDsg;
  // designationProfessionAr?: string;
  late int? typeReclamId;
  late int? typeReclamDelaiReclamEnJour; // Deadline in days for filing reclamation
  late String? typeOpCode; // Associated operation code

  TypeReclam({
    this.typeReclamId, //1
    this.typeReclamCode, //2
    this.typeReclamDsg, //3
    this.typeReclamDelaiReclamEnJour,
    this.typeOpCode,
  });

  factory TypeReclam.fromJson(Map<String, dynamic> json) {
    return TypeReclam(
      typeReclamId: json['typeReclamId'], //1
      typeReclamCode: json['typeReclamCode'], //2
      typeReclamDsg: json['typeReclamDsg'], //3
      typeReclamDelaiReclamEnJour: json['typeReclamDelaiReclamEnJour'],
      typeOpCode: json['typeOpCode'] ?? json['typeOp']?['operationCode'],
    );
  }



    Map<String, dynamic> toMap() {
    return {
        'typeReclamId': typeReclamId, 
        'typeReclamCode':typeReclamCode, 
        'typeReclamDsg':typeReclamDsg,
        'typeReclamDelaiReclamEnJour':typeReclamDelaiReclamEnJour,
        'typeOpCode':typeOpCode,
    };
  }
}

// xTypeReclamId
// xTypeReclamCode
// xTypeReclamDsg
