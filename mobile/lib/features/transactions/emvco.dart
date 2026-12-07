import 'package:millime/core/utils/functions.dart';


class FieldDescriptor {
  final String name;
  final String code;
  
  final String bMandatory;
  final bool bComposed;
  final List<FieldDescriptor>? subFields; // Add subfields for composed fields

  const FieldDescriptor(this.name, this.code, this.bMandatory, 
  this.bComposed, [this.subFields]);
}

extension ListExtensions<T> on List<T> {
  T? firstWhereOrNull(bool Function(T) test) {
    for (T element in this) {
      if (test(element)) return element;
    }
    return null;
  }
}

class  EMVCoFields {


  static  const List<FieldDescriptor> nameNotSpecified = [
    FieldDescriptor("Globally Unique Identifier", "00", "C", false),
    FieldDescriptor("Bill identifier", "01", "C", false),
  ];

  static const List<FieldDescriptor> merchantAccountInfoSubFields = [
    FieldDescriptor("Globally Unique Identifier", "00", "M", false),
    FieldDescriptor("Affiliation No", "01", "M", false),
    FieldDescriptor("Wallet ID", "02", "M", false),
    FieldDescriptor("MerchantMsisdn", "03", "M", false),
  ];

  static  const List<FieldDescriptor> additionalDataSubFields = [
    FieldDescriptor("Bill Number", "01", "C",     false),
    FieldDescriptor("Store Label", "03", "C",     false),
    FieldDescriptor("Payment Code", "05", "O",    false),
    FieldDescriptor("Customer Label", "06", "O",  false),
    FieldDescriptor("Code Service", "08", "C",    false),
    FieldDescriptor("Signature", "99", "O",       false),

  ];

  static const List<FieldDescriptor> merchantInfoLangTemplateSubFields = [
    FieldDescriptor("Language preference",                "00", "M",   false),
    FieldDescriptor("Merchant name / Alternate language", "01", "M", false),
    FieldDescriptor("Merchant city / Alternate language", "02", "O", false),
  ];

   static const List<FieldDescriptor> descriptors = [
    FieldDescriptor("Payload Format Indicator",   "00", "M", false),
    FieldDescriptor("Point of Initiation Method", "01", "M", false),
    FieldDescriptor("MerchantAccountInformation", "29", "M", true, merchantAccountInfoSubFields),

    FieldDescriptor("Merchant Commercial Code",   "52", "M", false),
    FieldDescriptor("Currency Code",              "53", "M", false),
    FieldDescriptor("amount",                     "54", "C", false),
    FieldDescriptor("Country Code",               "58", "M", false),
    FieldDescriptor("merchantName",               "59", "M", false),
    FieldDescriptor("Merchant City",              "60", "M", false),

    FieldDescriptor("Additional data",            "62", "C", true, additionalDataSubFields),
    FieldDescriptor("Merchant Information Language Template", "64", "O", true, merchantInfoLangTemplateSubFields),

    FieldDescriptor("nameNotSpecified", "85", "O",true,nameNotSpecified),



    FieldDescriptor("CRC", "63", "M",false),
  ];



static void printFields(String inputString, [List<FieldDescriptor> descriptors=descriptors, int level = 0]) {
  int currentIndex = 0;
  final int inputLength = inputString.length;
  String indent = '\t' * level; // Create indentation based on the level of nesting

  while (currentIndex < inputLength) {
    // Ensure there are enough characters remaining for a complete field
    if (currentIndex + 4 > inputLength) {
      print("${indent}Incomplete field at position $currentIndex");
      break;
    }

    // Extract header and field length
    String header = inputString.substring(currentIndex, currentIndex + 2);
    int fieldLength = int.parse(inputString.substring(currentIndex + 2, currentIndex + 4));

    // Check if there are enough characters remaining for the field value
    if (currentIndex + 4 + fieldLength > inputLength) {
      print("${indent}Incomplete field value for header $header at position $currentIndex");
      break;
    }

    // Extract field value
    String fieldValue = inputString.substring(currentIndex + 4, currentIndex + 4 + fieldLength);

    // Find the corresponding descriptor
    FieldDescriptor? fieldDescriptor = descriptors.firstWhereOrNull((d) => d.code == header);

    if (fieldDescriptor == null) {
      print("${indent}Unknown field with header: $header");
    } else if (fieldDescriptor.bComposed && fieldDescriptor.subFields != null) {
      print("${indent}Header: ${fieldDescriptor.name} (composed field)");
      printFields(fieldValue, fieldDescriptor.subFields!, level + 1);  // Recursively print composed fields with increased level
    } else {
      print("${indent}Header: ${fieldDescriptor.name}, Value: $fieldValue");
    }

    // Move to the next field
    currentIndex += 4 + fieldLength;
  }
}

static Map<String, dynamic> parseFields(String inputString, [List<FieldDescriptor> descriptors=descriptors, int level = 0]) {
  int currentIndex = 0;
  final int inputLength = inputString.length;
  Map<String, dynamic> result = {};



  while (currentIndex < inputLength) {
    // Ensure there are enough characters remaining for a complete field
    if (currentIndex + 4 > inputLength) {
      result['error'] = "Incomplete field at position $currentIndex";
      break;
    }

    // Extract header and field length
    String header = inputString.substring(currentIndex, currentIndex + 2);
    int fieldLength = int.parse(inputString.substring(currentIndex + 2, currentIndex + 4));

    // Check if there are enough characters remaining for the field value
    if (currentIndex + 4 + fieldLength > inputLength) {
      result['error'] = "Incomplete field value for header $header at position $currentIndex";
      break;
    }

    // Extract field value
    String fieldValue = inputString.substring(currentIndex + 4, currentIndex + 4 + fieldLength);

    // Find the corresponding descriptor
    FieldDescriptor? fieldDescriptor = descriptors.firstWhereOrNull( (d) => d.code == header, );

    if (fieldDescriptor == null) {
      result['Unknown field $header at position $currentIndex'] = fieldValue;
    } else if (fieldDescriptor.bComposed && fieldDescriptor.subFields != null) {
      result[fieldDescriptor.name] = parseFields(fieldValue, fieldDescriptor.subFields!, level + 1);
    } else {
      result[fieldDescriptor.name] = fieldValue;
    }

    // Move to the next field
    currentIndex += 4 + fieldLength;
  }

  return result;
}





static bool verifyCRC(String inputString) {
  // Extract the data part and the CRC part
  int crcIndex = inputString.indexOf('6304');
  if (crcIndex == -1 || crcIndex + 8 != inputString.length) {
    print("Invalid format: CRC not found or incorrect length.");
    return false;
  }
  
  String dataPart = inputString.substring(0, crcIndex + 4);
  String providedCRC = inputString.substring(crcIndex + 4);

  // Calculate the CRC of the data part
  String calculatedCRC = calculateCRC16(dataPart);

  // Compare the provided CRC with the calculated CRC
  if (providedCRC == calculatedCRC) {
    print("CRC verification successful.");
    return true;
  } else {
    print("CRC verification failed. Provided CRC: $providedCRC, Calculated CRC: $calculatedCRC");
    return false;
  }
}


static String? getValueForHeader(String inputString, String header) {
  int currentIndex = 0;
  final int inputLength = inputString.length;

  while (currentIndex < inputLength) {
    // Ensure there are enough characters remaining for a complete field
    if (currentIndex + 4 > inputLength) {
      break;
    }

    // Extract header and field length
    String currentHeader = inputString.substring(currentIndex, currentIndex + 2);
    int fieldLength = int.parse(inputString.substring(currentIndex + 2, currentIndex + 4));

    // Check if the current header matches the input header
    if (currentHeader == header) {
      // Check if there are enough characters remaining for the field value
      if (currentIndex + 4 + fieldLength > inputLength) {
        break;
      }

      // Extract and return field value
      return inputString.substring(currentIndex + 4, currentIndex + 4 + fieldLength);
    }

    // Move to the next field
    currentIndex += 4 + fieldLength;
  }

  // If header not found, return null
  return null;
}









}
