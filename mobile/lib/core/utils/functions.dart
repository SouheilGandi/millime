import 'dart:convert';

import 'package:http/http.dart' as http;
import 'package:millime/core/build_info.dart';
import 'package:intl/intl.dart';

  
// const int BACKEND_PORT = 8081;
  Future<dynamic> fetchPersonnePbyPieceIdentite(
      String codePiece, String numPiece) async {
  //  isOtpLoading = true;

    if (numPiece.isEmpty) return null;
    final response = await http
        .get(Uri.parse('http://${backendServer}${BackendServerConstants.developmentPort}/pp/' + numPiece + '/pp'));

    dynamic pp;
          print(response.statusCode);

    if (response.statusCode == 200 && response.contentLength! > 0) {
      print(codePiece + numPiece +'200');

     // pp = PersonneP.fromJson(jsonDecode(response.body));
      pp=response.body;
      //print(pp.ppId);
    } else {
      // return Future.error(response.body);
      return null;
    }

    return pp;
  }


// const int BACKEND_PORT = 8081;
  Future<dynamic> fetchbyComptePieceIdentite(
      String codePiece, String numPiece) async {
  //  isOtpLoading = true;

    if (numPiece.isEmpty) return null;
    final response = await http
        .get(Uri.parse('http://${backendServer}${BackendServerConstants.developmentPort}/compte/ppx/' + codePiece + '/' + numPiece ));

    dynamic compteEx;
    if (response.statusCode == 200 && response.contentLength! > 0) {
     // pp = PersonneP.fromJson(jsonDecode(response.body));
      compteEx=response.body;
      print('codePiece: $codePiece, numPiece: $numPiece, compteEx: $compteEx ');

      //print(pp.ppId);
    } else {
      // return Future.error(response.body);
      return null;
    }

    return compteEx;
  }

  bool isValidRNE(String code) {
    bool rneValide = false;

    var non = ['A', 'B', 'C', 'D', 'E', 'F', 'G', 'H', 'J', 'K', 'L', 'M', 'N', 'P', 'Q', 'R', 'S', 'T', 'V', 'W', 'X', 'Y', 'Z'];
    int i, s = 0;
    String d;

    if (code.length == 8) {
      for (i = 1; i < 8; i++) {
        d = code[i - 1];

        try {
          s = s + int.parse(d) * (8 - i);
        } catch (exception) {
          print('Parse error $exception');
          return false;
        }
      }
      if (s > 0) {
        rneValide = (non[s % 23] == code[7]);
      }

      return rneValide;
    } else {
      return false;
    }
  }
    Future<dynamic> fetchDocInYByNoPieceIdentite(String numPiece,
      String codePiece, String typePersonne, String codeDocinX) async {
    final response = await http.get(Uri.parse(
        'http://${backendServer}${BackendServerConstants.developmentPort}/docInY/byNoPieceIdentite/' +
            numPiece +
            '/' +
            codePiece +
            '/' +
            typePersonne +
            '/' +
            codeDocinX));

    // dynamic dociny;

    if (response.statusCode == 200 && response.contentLength! > 0) {
    //   dociny = DocInY.fromJson(jsonDecode(response.body));
    // } else {
    //   dociny = null;
    // }
        return response.body;

    }
    return null;
  }


bool isValidTunisianMobile(String phone) {
  // Regex Breakdown:
  // ^       : Start of string
  // [2459]  : First digit must be 2, 4, 5, or 9
  // [0-9]{7}: Followed by exactly 7 more digits
  // $       : End of string
  final RegExp mobileRegex = RegExp(r'^[2459][0-9]{7}$');

  return mobileRegex.hasMatch(phone);
}

DateTime? parseCustomDate(String dateString,String? dateFormat,{toUTC=false} ) {
  // Define your custom date format
  final customFormat =  DateFormat(dateFormat ?? 'yyyy/MM/dd HH:mm:ss') ;

  try {

    return customFormat.parse(dateString,toUTC);
  } catch (e) {
    // Handle parsing errors here
    print('Error parsing date: $e');
    return null; // or throw an exception, return a default date, etc.
  }
}


String calculateCRC16(String hexData, {int polynomial = 0x1021, int initialValue = 0xFFFF}) {
  // Convert hexadecimal string to a list of bytes
  //List<int> data = List.generate(hexData.length ~/ 2, (index) => int.parse(hexData.substring(index * 2, index * 2 + 2), radix: 16));
  List<int> data = utf8.encode(hexData);

  int crc = initialValue;

  for (int byte in data) {
    crc ^= (byte << 8) & 0xFFFF;
    for (int i = 0; i < 8; i++) {
      if ((crc & 0x8000) != 0) {
        crc = ((crc << 1) ^ polynomial) & 0xFFFF;
      } else {
        crc <<= 1;
      }
    }
  }

  return crc.toRadixString(16).toUpperCase().padLeft(4, '0'); // Return CRC16 as a 4-digit hexadecimal string
}