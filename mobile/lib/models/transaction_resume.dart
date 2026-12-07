class TransactionResume {
  late String? date;
  late String? device;
  late String? imei;
  late String? codeAutorization;
  late String? beneficiaire;
  late String? montant;

  TransactionResume({
    this.date, //1
    this.device, //2
    this.imei, //3
    this.codeAutorization, 
    this.beneficiaire, //3
    this.montant
  });

}
class entryTitleValue{
  late String? title;
  late String? value;
  late String? secondValue;


    entryTitleValue({
    this.title,
    this.value,
    this.secondValue
  });
}