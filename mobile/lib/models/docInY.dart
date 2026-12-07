import 'package:millime/models/docIn.dart';

class DocInY {
  late int? docInId;

  //docInDateDelivrance?: Date;
  //docInDateExpire?: Date;
  // String? docInImageScanPath;

  //docInApprouve?: boolean;
  //docInDateApprobation?:Date;

  String? docInYImageScan;
  //      docInDateEffet?: Date;
  //     docInDateRelance?: Date;
  DocIn? docinx;
  // personnep?: PersonneP;
  // personnem?: PersonneM;
  // typePersonne?: boolean;


  int? ppIdTitu ;
  int? ppIdMand ;
  int? pmIdTitu ;
  String? savedFileName;
  DocInY({
    this.docInId, 
    this.docInYImageScan,
    this.docinx, 
    this.ppIdTitu,
    this.ppIdMand,
    this.pmIdTitu
  });

  factory DocInY.fromJson(Map<String, dynamic> json) {
    return DocInY(
      docInId: json['docInId'], //1
      docInYImageScan: json['docInYImageScan'], //2
      docinx: DocIn.fromJson(json['docin']),
      ppIdTitu: json['personnepTitu'] ==null?null:json['personnepTitu']['ppId'],
      ppIdMand: json['personnepMand'] ==null?null:json['personnepMand']['ppId'],
      pmIdTitu: json['personnemTitu'] ==null?null:json['personnemTitu']['pmId'],

    );
  }
}
