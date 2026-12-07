import 'package:millime/models/NiveauCompte.dart';
import 'package:millime/models/docIn.dart';

class DocInNiveauCompte {
  late int? docInNiveauCompteId;
  late NiveauCompte? niveauCompte;
  late DocIn? docIn;

  DocInNiveauCompte({
    this.docInNiveauCompteId, //1
    this.niveauCompte, //2
    this.docIn, //3
  });

  factory DocInNiveauCompte.fromJson(Map<String, dynamic> json) {
    return DocInNiveauCompte(
        docInNiveauCompteId: json['docInNiveauCompteId'], //1
        niveauCompte: NiveauCompte.fromJson(json['niveauCompte']), //2
        docIn: DocIn.fromJson(json['docIn']));
  }
}
