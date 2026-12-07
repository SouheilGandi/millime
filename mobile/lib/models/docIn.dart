
import 'package:millime/models/pieceIdentite.dart';

class DocIn {
  late int? docInId;
  late String? docInCode;
  late String? docInDsg;

  late String? docInBoolSignTitul;
  late String? docInBoolPm;
  late String? docInBoolMandataire;
  late String? docInBoolHeritier;

  late String? docInBoolPresencePpTituOnly;

  //late bool? docInBoolDistant;

  late String? docInBoolLignePpTituSign;
  late String? docInBoolLignePpTituOnly;
  late String? docInBoolLignePmTitu;
  late String? docInBoolLignePpMand;

  late int? docInDelaiRelance;
  late int? docInParam;
  late PieceIdentite? pieceIdentite;
  late String? docInBoolTypePieceIdent;

  

  DocIn(
      {
      this.pieceIdentite ,
      this.docInCode,
      this.docInDsg,
      this.docInId,
      this.docInBoolTypePieceIdent,
      this.docInBoolSignTitul,
      this.docInBoolPm,
      this.docInBoolMandataire,
      this.docInBoolHeritier,
      this.docInBoolPresencePpTituOnly,

      //this.docInBoolDistant,
      this.docInBoolLignePpTituSign,
      this.docInBoolLignePpTituOnly,
      this.docInBoolLignePmTitu,
      this.docInBoolLignePpMand,
      this.docInDelaiRelance,
      this.docInParam});

  factory DocIn.fromJson(Map<String, dynamic> json) {
    return DocIn(
        pieceIdentite:(json['pieceIdentite'] == null) ? null : PieceIdentite.fromJson(json['pieceIdentite']),
        docInId: json['docInId'], //1
        docInCode: json['docInCode'], //2
        docInDsg: json['docInDsg'], //3
        docInBoolSignTitul: json['docInBoolSignTitul'], //4
        docInBoolPm: json['docInBoolPm'], //6
        docInBoolMandataire: json['docInBoolMandataire'], //7
        docInBoolHeritier: json['docInBoolHeritier'], 
        docInDelaiRelance: json['docInDelaiRelance'], 
        docInBoolTypePieceIdent: json['docInBoolTypePieceIdent'], //added with piece identite, added when passport integration 26 mai 2024
        docInBoolLignePpTituSign: json['docInBoolLignePpTituSign'],
        docInBoolLignePpTituOnly: json['docInBoolLignePpTituOnly'],
        docInBoolLignePmTitu: json['docInBoolLignePmTitu'],
        docInBoolLignePpMand: json['docInBoolLignePpMand'],
        docInBoolPresencePpTituOnly: json['docInBoolPresencePpTituOnly'],
        docInParam: json['docInParam'] //10 //10

        );
  }
}
