/// Data class for invoice selection
class InvoiceData {
  final String clientName;
  final String objectRef;
  final String facturierCode;
  final String refFactu;
  final String montant;
  final String dateExpiry;

  InvoiceData(
    this.clientName,
    this.objectRef,
    this.facturierCode,
    this.refFactu,
    this.montant,
    this.dateExpiry,
  );
}
