// export class DemChangeAdr {
//        demNewAdrTituId: number
//        demNewAdrTituEmisDate: Date
//        demNewAdrTituNewAdr: string
//        demNewAdrTituInfoLibre: string
//        statutDemande: StatutDemande
//        uniteGestion:  UniteGestion
//        personnepTitu: PersonneP
//        personnepMand: PersonneP
//        personnemTitu: PersonneM
//        demOuvCompteMandDocs: DemOuvCompteMandDoc[]
// }

class DemNewAdr {
  late int? demNewAdrTituId;
  late DateTime? demNewAdrTituEmisDate;
  late String? demNewAdrTituNewAdr;
  late String? demNewAdrTituInfoLibre;

  late int? statutDemandeId;
  late int? uniteGestionId;
  late int? personnemTituId;
  late int? personnepTituId;
  late int? personnepMandId;

  DemNewAdr(
      {this.demNewAdrTituId, //1
      this.demNewAdrTituEmisDate, //2
      this.demNewAdrTituNewAdr, //3
      this.demNewAdrTituInfoLibre, //4

      this.statutDemandeId, //2
      this.uniteGestionId, //3
      this.personnemTituId, //4
      this.personnepTituId, //2
      this.personnepMandId});

  factory DemNewAdr.fromJson(Map<String, dynamic> json) {
    return DemNewAdr(
      demNewAdrTituId: json['demNewAdrTituId'],
      demNewAdrTituEmisDate: (json['demNewAdrTituEmisDate'] == null) ? null : DateTime.parse(json['demNewAdrTituEmisDate']),

      demNewAdrTituNewAdr: json['demNewAdrTituNewAdr'], //2
      demNewAdrTituInfoLibre: json['demNewAdrTituInfoLibre'], //3

      statutDemandeId: (json['statutDemandeId'] == null) ? null : json['statutDemandeId'], //4
      uniteGestionId: (json['uniteGestionId'] == null) ? null : json['uniteGestionId'], //1
      personnemTituId: (json['personnemTituId'] == null) ? null : json['personnemTituId'],
      personnepTituId: (json['personnepTituId'] == null) ? null : json['personnepTituId'],
      personnepMandId: (json['personnepMandId'] == null) ? null : json['personnepMandId'], //1
    );
  }
}
