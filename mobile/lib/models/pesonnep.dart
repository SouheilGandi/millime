import 'package:intl/intl.dart';
import 'package:millime/models/pieceIdentite.dart';

class PersonneP {
  late int? ppId;

  late String? ppNomFr;
  late String? ppPrenomFr;
  // ppAliasFr?: string;
  // ppGenre?: string;
  late DateTime? ppDateNaissance;
  // ppLieuNaissance?: string;
  late DateTime? ppDateDeces;
  // //idNationalite?: number;
  // nationalite:Nationalite;

  // //idTypePiece?: number;
  PieceIdentite? pieceIdentite;
  String? ppNoPieceIdentite;
  // ppDateDelivPieceIdentite?: Date;
  // ppDateExpirePieceIdentite?: Date;
  // ppAutoritePieceIdentite?: string;
  // ppLieuDelivPieceIdentite?: string;

  String? ppEmail;
  // profession?: Profession;
  String? ppAdresse;
  String? ppNoTelMobile;
  // ppInfoLibre?: string;
  // ppBoolTun?:boolean;
  // ppBoolResident?:boolean;
  bool? ppBoolHandicap;
  String? ppMotifHandicap;

  PersonneP(
      {required this.ppId,
      required this.ppNomFr,
      required this.ppPrenomFr,
      required this.ppAdresse,
      required this.ppDateNaissance,
      required this.pieceIdentite,
      required this.ppNoPieceIdentite,
      required this.ppEmail,
      required this.ppNoTelMobile,
      required this.ppBoolHandicap,
      required this.ppMotifHandicap,
      required this.ppDateDeces});

  factory PersonneP.fromJson(Map<String, dynamic> json) {
    //  DateTime ppDateNaissancet = DateTime.parse(json['ppDateNaissance']);
    //  DateFormat formatter = DateFormat('dd-MM-yyyy');
    //  String formatted = formatter.format(ppDateNaissancet);

    return PersonneP(
      ppId: json['ppId'],
      ppNomFr: json['ppNom'],
      ppPrenomFr: json['ppPrenom'],
      ppAdresse: json['ppAdresse'],
      ppDateNaissance: (json['ppDateNaissance'] == null) ? null : DateTime.parse(json['ppDateNaissance']),
      pieceIdentite: PieceIdentite.fromJson(json['pieceIdentite']),
      ppNoPieceIdentite: json['ppNoPieceIdentite'],
      ppEmail: json['ppEmail'],
      ppNoTelMobile: json['ppNoTelMobile'],
      ppBoolHandicap: json['ppBoolHandicap'],
      ppMotifHandicap: json['ppMotifHandicap'],
      ppDateDeces: (json['ppDateDeces'] == null) ? null : DateTime.parse(json['ppDateDeces']),
    );
  }
}
