// lib/profile/provider/profile_provider.dart
// Profile Provider for managing user profile state

import 'dart:convert';
import 'dart:io';
import 'dart:typed_data';

import 'package:flutter/material.dart';
import 'package:image_picker/image_picker.dart';
import 'package:millime/core/provider/auth_provider.dart';
import 'package:millime/features/account_dashboard_screen/provider/account_dashboard_provider.dart';
import 'package:millime/localizationMillime/localization/app_localization.dart';
import 'package:millime/models/docInY.dart';
import 'package:millime/theme/theme_helper.dart';
import 'package:path_provider/path_provider.dart';
import 'package:provider/provider.dart';

// Avatar file path constant - use phone number to avoid conflicts on shared devices
const String _cteAvatar = "_avatar.png";

class ProfileProvider extends ChangeNotifier {
  // User profile data
  Uint8List? bytesSelfieUtilisateur;
  List<String> tituimages = [];
  List<String> docManquantsTitu = [];

  // Form controllers/text fields
  String phoneNo = '';
  String walletEmailGestion = '';

  // UI state
  bool _isLoading = false;
  bool get isLoading => _isLoading;

  // Error state
  String? _errorMessage;
  String? get errorMessage => _errorMessage;

  // Auth provider reference
  AuthProvider? _authProvider;

  // Get user account data (replaces old LoginStore.compteEx)
  dynamic get compteEx => _authProvider?.userAccount;

  // Get current language
  String get currentLanguage => 'fr'; // TODO: Get from localization

  // Get date format
  String get currentDateFormat => 'dd/MM/yyyy';

  // Check if RTL (Arabic)
  bool get isRTL => false; // TODO: Get from localization

  // Initialize provider with context
  void initialize(BuildContext context) async {
    _authProvider = Provider.of<AuthProvider>(context, listen: false);
    await _loadUserData();
  }

  Future<void> _loadUserData() async {
    if (_authProvider == null) return;

    final userAccount = _authProvider!.userAccount;
    if (userAccount != null) {
      // Load user data from account
      phoneNo = _authProvider!.currentPhoneNumber ?? '';
      walletEmailGestion = userAccount['wallet']?['walletEmailGestion'] ?? '';

      // Load profile picture from local storage or API
      await _loadAvatarImage();

      notifyListeners();
    }
  }

  // Load avatar image from local storage or API
  Future<void> _loadAvatarImage() async {
    if (_authProvider == null) return;

    final userAccount = _authProvider!.userAccount;
    if (userAccount == null) return;

    // Get user's phone number for unique filename
    final String? phoneNumber = _authProvider!.currentPhoneNumber;
    if (phoneNumber == null) return;

    try {
      // Use app's internal documents directory
      final directory = await getApplicationDocumentsDirectory();
      final String avatarPath = '${directory.path}/$phoneNumber$_cteAvatar';
      final File avatarFile = File(avatarPath);

      if (avatarFile.existsSync()) {
        bytesSelfieUtilisateur = avatarFile.readAsBytesSync();
        return;
      }

      // If not found locally, fetch from API using CIN
      final String? cinUtilisateur =
          userAccount['personnePMand']?['ppNoPieceIdentite'];
      if (cinUtilisateur != null) {
        final DocInY? doc = await _authProvider!.fetchDocInYByNoPieceIdentite(
          cinUtilisateur,
          'CIN',
          'P',
          'SELFIE',
        );

        if (doc != null && doc.docInYImageScan != null) {
          // Decode base64 and save to local storage
          bytesSelfieUtilisateur = _decodeBase64ToBytes(
            doc.docInYImageScan.toString(),
          );

          // Save to local storage for future use
          await avatarFile.writeAsBytes(bytesSelfieUtilisateur!, flush: true);
        }
      }
    } catch (e) {
      // Failed to load avatar - will show default icon
      _errorMessage = 'Error loading avatar: $e';
    }
  }

  // Helper to decode base64 string to Uint8List
  Uint8List _decodeBase64ToBytes(String base64String) {
    // Remove data URL prefix if present
    String cleanBase64 = base64String;
    if (base64String.contains(',')) {
      cleanBase64 = base64String.split(',').last;
    }
    return base64Decode(cleanBase64);
  }

  // Pick and save avatar image from camera or gallery
  Future<void> pickAndSaveAvatarImage(
    ImageSource source, {
    BuildContext? context,
  }) async {
    if (_authProvider == null) return;

    final userAccount = _authProvider!.userAccount;
    if (userAccount == null) return;

    // Get user's phone number for unique filename
    final String? phoneNumber = _authProvider!.currentPhoneNumber;
    if (phoneNumber == null) return;

    try {
      final ImagePicker picker = ImagePicker();

      // For camera, default to front camera
      final XFile? pickedFile = source == ImageSource.camera
          ? await picker.pickImage(
              source: source,
              maxWidth: 800,
              maxHeight: 800,
              imageQuality: 85,
              preferredCameraDevice: CameraDevice.front,
            )
          : await picker.pickImage(
              source: source,
              maxWidth: 800,
              maxHeight: 800,
              imageQuality: 85,
            );

      if (pickedFile != null) {
        // Read the picked image
        final File imageFile = File(pickedFile.path);
        bytesSelfieUtilisateur = imageFile.readAsBytesSync();

        // Save to local storage using app internal directory
        final directory = await getApplicationDocumentsDirectory();
        final String avatarPath = '${directory.path}/$phoneNumber$_cteAvatar';
        final File avatarFile = File(avatarPath);
        await avatarFile.writeAsBytes(bytesSelfieUtilisateur!, flush: true);

        // Set avatar changed flag to notify dashboard to refresh
        AuthProvider.avatarChanged = true;

        // Try to directly refresh dashboard avatar if context is available
        if (context != null) {
          try {
            // Dashboard might not be in widget tree when on Profile screen
            // This will throw if not found, which is fine
            final dashboardProvider = Provider.of<AccountDashboardProvider>(
              context,
              listen: false,
            );
            await dashboardProvider.refreshAvatarImmediately();
            print('[ProfileProvider] Directly refreshed dashboard avatar');
          } catch (e) {
            // Dashboard provider not in widget tree - will refresh on navigation back
            print(
              '[ProfileProvider] Dashboard not in widget tree, will refresh on navigation',
            );
          }
        }

        notifyListeners();
      }
    } catch (e) {
      _errorMessage = 'Error picking image: $e';
      notifyListeners();
    }
  }

  // Show dialog to choose image source (camera or gallery)
  Future<void> showImageSourceDialog(BuildContext context) async {
    await showModalBottomSheet(
      context: context,
      shape: const RoundedRectangleBorder(
        borderRadius: BorderRadius.vertical(top: Radius.circular(20)),
      ),
      builder: (dialogContext) => SafeArea(
        child: Padding(
          padding: const EdgeInsets.symmetric(vertical: 20),
          child: Column(
            mainAxisSize: MainAxisSize.min,
            children: [
              Container(
                width: 40,
                height: 4,
                decoration: BoxDecoration(
                  color: Colors.grey[300],
                  borderRadius: BorderRadius.circular(2),
                ),
              ),
              const SizedBox(height: 20),
              Text(
                'key_choisir_source'.tr,
                style: TextStyle(
                  fontSize: 18,
                  fontWeight: FontWeight.bold,
                  color: appTheme.black_900,
                ),
              ),
              const SizedBox(height: 20),
              ListTile(
                leading: Container(
                  padding: const EdgeInsets.all(10),
                  decoration: BoxDecoration(
                    color: Colors.blue.withValues(alpha: 0.1),
                    borderRadius: BorderRadius.circular(10),
                  ),
                  child: const Icon(Icons.camera_alt, color: Colors.blue),
                ),
                title: Text(
                  'key_camera'.tr,
                  style: TextStyle(color: appTheme.black_900),
                ),
                onTap: () {
                  Navigator.pop(dialogContext);
                  pickAndSaveAvatarImage(ImageSource.camera, context: context);
                },
              ),
              ListTile(
                leading: Container(
                  padding: const EdgeInsets.all(10),
                  decoration: BoxDecoration(
                    color: Colors.green.withValues(alpha: 0.1),
                    borderRadius: BorderRadius.circular(10),
                  ),
                  child: const Icon(Icons.photo_library, color: Colors.green),
                ),
                title: Text(
                  'key_gallerie'.tr,
                  style: TextStyle(color: appTheme.black_900),
                ),
                onTap: () {
                  Navigator.pop(dialogContext);
                  pickAndSaveAvatarImage(ImageSource.gallery, context: context);
                },
              ),
            ],
          ),
        ),
      ),
    );
  }

  // Update selfie image
  void updateSelfieImage(Uint8List? imageBytes) {
    bytesSelfieUtilisateur = imageBytes;
    notifyListeners();
  }

  // Add image to tituimages list
  void addImage(String imagePath, int index) {
    if (index < tituimages.length) {
      tituimages[index] = imagePath;
    } else {
      // Fill gaps if needed
      while (tituimages.length < index) {
        tituimages.add('');
      }
      tituimages.add(imagePath);
    }
    notifyListeners();
  }

  // Get missing documents
  List<String> get missingDocuments => docManquantsTitu;

  // Set missing documents
  void setMissingDocuments(List<String> documents) {
    docManquantsTitu = documents;
    notifyListeners();
  }

  // Fetch document by piece identity
  Future<DocInY?> fetchDocInYByNoPieceIdentite(
    String numPiece,
    String codePiece,
    String typePersonne,
    String codeDocinX,
  ) async {
    if (_authProvider == null) return null;

    try {
      return await _authProvider!.fetchDocInYByNoPieceIdentite(
        numPiece,
        codePiece,
        typePersonne,
        codeDocinX,
      );
    } catch (e) {
      _errorMessage = 'Error fetching document: $e';
      notifyListeners();
      return null;
    }
  }

  // Load liste piece (identity document types)
  Future<List<Map<String, dynamic>>> chargerListePiece(bool isPhysique) async {
    // This would typically call an API
    // For now, return empty list - implement based on actual API
    return [];
  }

  // Update profile info
  Future<bool> updateInfosPersoV2({
    String? ppNom,
    String? ppPrenom,
    String? ppAdresse,
    String? pieceIdentiteCode,
    String? ppNoPieceIdentite,
  }) async {
    // This would call the API to update profile
    // Implement based on actual API endpoint
    return true;
  }

  // Clear error
  void clearError() {
    _errorMessage = null;
    notifyListeners();
  }

  // Set loading state
  void setLoading(bool loading) {
    _isLoading = loading;
    notifyListeners();
  }
}
