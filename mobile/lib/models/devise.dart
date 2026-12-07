// private boolean ;

class Devise {


  late String? deviseLangue;
  late String? deviseCodeAlpha;
  late String? deviseCodeNum;

  late String? deviseUniteX1;
  late String? deviseUniteX2;
  late String? deviseUniteX3;

  late String? deviseFractionX1;
  late String? deviseFractionX2;
  late String? deviseFractionX3;
    
  late bool? deviseBoolPai;
  late int? deviseId;
  late int? deviseNbreUnite;
  late int? deviseNbrDec;

  Devise({
    this.deviseId, //1
    this.deviseNbreUnite, //2
    this.deviseNbrDec, //3
    this.deviseBoolPai, 

    this.deviseFractionX3, //1
    this.deviseFractionX2, //2
    this.deviseFractionX1, //3
    
    this.deviseUniteX3, 
    this.deviseUniteX2, //1
    this.deviseUniteX1, //2

    this.deviseCodeNum, 
    this.deviseCodeAlpha,
    this.deviseLangue
  });

  factory Devise.fromJson(Map<String, dynamic> json) {
    return Devise(
      deviseId: json['deviseId'], //1
      deviseNbreUnite: json['deviseNbreUnite'], //2
      deviseNbrDec: json['deviseNbrDec'], //3
      deviseBoolPai: json['deviseBoolPai'], 

      deviseFractionX3: json['deviseFractionX3'], //1
      deviseFractionX2: json['deviseFractionX2'], //2
      deviseFractionX1: json['deviseFractionX1'], //3

      deviseUniteX3: json['deviseUniteX3'], 
      deviseUniteX2: json['deviseUniteX2'], //1
      deviseUniteX1: json['deviseUniteX1'], 

      deviseCodeNum: json['deviseCodeNum'], //3
      deviseCodeAlpha: json['deviseCodeAlpha'], 
      deviseLangue: json['deviseLangue'], 

    );
  }
}
