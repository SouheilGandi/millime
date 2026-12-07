
enum OtpStatus { active, expired }

class OtpModel {
  final String code; //otpNo: 0554004, 
  final String phoneNumber;
  final DateTime generationDate; //otpCreationDateTime: 2026-01-25T23:42:11.547176277,
  final DateTime expirationDate;
  final OtpStatus status;

  final int otpExpireDelaiCommun; //15
  final int otpExpireDelaiSpecifique;// 20, 
  final double otpMontAutorise; // 5550.0, 
  final String otpBenTypePieceIdentCode; //CIN,
  final String otpBenPieceIdentNo;//no 12345678, 
  final String otpBenNom;//nom benef,
  final String otpBenPrenom;//prenom benef }

  OtpModel({
    required this.code,
    required this.phoneNumber,
    required this.generationDate,
    required this.expirationDate,
    required this.status,

    required this.otpExpireDelaiCommun, 
    required this.otpExpireDelaiSpecifique, 
    required this.otpMontAutorise, 
    required this.otpBenTypePieceIdentCode, 
    required this.otpBenPieceIdentNo, 
    required this.otpBenNom, 
    required this.otpBenPrenom, 
  });

  // Calculate remaining seconds based on current time vs expiration
  int get remainingSeconds {
    final diff = expirationDate.difference(DateTime.now()).inSeconds;
    return diff > 0 ? diff : 0;
  }
}
// 
// {otpId: 5, 
// 
// 