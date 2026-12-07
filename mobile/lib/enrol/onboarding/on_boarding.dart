import 'package:flutter/material.dart';
import 'package:flutter_svg/flutter_svg.dart';
import 'package:millime/core/services/onboarding_service.dart';
import 'package:millime/core/utils/navigator_service.dart';
import 'package:millime/localizationMillime/localization/app_localization.dart';
import 'package:millime/routes/app_routes.dart';
import '../../core/utils/image_constant.dart';

class OnboardingScreen extends StatefulWidget {
  const OnboardingScreen({super.key});

  @override
  State<OnboardingScreen> createState() => _OnboardingScreenState();
}

class _OnboardingScreenState extends State<OnboardingScreen> {
  final PageController _pageController = PageController();
  int _currentPage = 0;

  // Données extraites des trois images
  final List<Map<String, String>> _onboardingData = [
    {
      "title": "key_disover1".tr,
      "subtitle": "key_disover1_subtitle".tr,
      "image": ImageConstant.imgOnbording1, // Image 1
    },
    {
      "title": "key_discover2".tr,
      "subtitle": "key_discover2_subtitle".tr,
      "image": ImageConstant.imgOnbording2, // Image 2
    },
    {
      "title": "key_discover3".tr,
      "subtitle": "key_discover3_subtitle".tr,
      "image": ImageConstant.imgOnbording3, // Image 3
    },
  ];

  @override
  Widget build(BuildContext context) {
    const primaryColor = Color(0xFF136779); // Bleu pétrole des boutons/titres
    const accentColor = Color(0xFFFFA500); // Orange des liens/indicateurs
    const bgColor = Color(0xFFE6F3F3); // Couleur de fond

    return Scaffold(
      backgroundColor: bgColor,

      // appBar: AppBar(backgroundColor: Colors.transparent),
      body: SafeArea(
        child: Column(
          children: [
            // Icône Retour en haut à gauche
            // Align(
            //   alignment: Alignment.topLeft,
            //   child: Padding(
            //     padding: const EdgeInsets.all(16.0),
            //     child: GestureDetector(
            //       onTap: () {
            //         if (_currentPage > 0) {
            //           // Navigate to previous slide
            //           _pageController.previousPage(
            //             duration: const Duration(milliseconds: 300),
            //             curve: Curves.ease,
            //           );
            //         } else {
            //           // On first slide, go back to login
            //           Navigator.of(context).pop();
            //           NavigatorService.pushNamedAndRemoveUntil(
            //             AppRoutes.loginPassPinScreen,
            //           );
            //         }
            //       },
            //       child: Icon(Icons.arrow_back, color: primaryColor, size: 30),
            //     ),
            //   ),
            // ),

            // Contenu défilant (Images + Textes)
            Expanded(
              child: PageView.builder(
                controller: _pageController,
                onPageChanged: (value) => setState(() => _currentPage = value),
                itemCount: _onboardingData.length,
                itemBuilder: (context, index) => OnboardingContent(
                  title: _onboardingData[index]["title"]!,
                  subtitle: _onboardingData[index]["subtitle"]!,
                  image: _onboardingData[index]["image"]!,
                ),
              ),
            ),

            // Indicateurs de page (Dots)
            Row(
              mainAxisAlignment: MainAxisAlignment.center,
              children: List.generate(
                _onboardingData.length,
                (index) => _buildDot(index, _currentPage, accentColor),
              ),
            ),

            const SizedBox(height: 40),

            // Bouton principal (Dynamique : Continuer ou Commencer)
            Padding(
              padding: const EdgeInsets.symmetric(horizontal: 24),
              child: SizedBox(
                width: double.infinity,
                height: 56,
                child: ElevatedButton(
                  onPressed: () async {
                    if (_currentPage < _onboardingData.length - 1) {
                      _pageController.nextPage(
                        duration: const Duration(milliseconds: 300),
                        curve: Curves.ease,
                      );
                    } else {
                      await OnboardingService.markOnboardingComplete();

                      if (context.mounted) {
                        NavigatorService.pushNamed(
                          AppRoutes.termsConditionsScreenV2,
                        );
                      }
                    }
                  },
                  style: ElevatedButton.styleFrom(
                    backgroundColor: primaryColor,
                    shape: RoundedRectangleBorder(
                      borderRadius: BorderRadius.circular(28),
                    ),
                    elevation: 0,
                  ),
                  child: Text(
                    _currentPage == _onboardingData.length - 1
                        ? "lbl_commencer".tr
                        : "key_continuer".tr,
                    style: const TextStyle(
                      color: Colors.white,
                      fontSize: 18,
                      fontWeight: FontWeight.bold,
                    ),
                  ),
                ),
              ),
            ),

            // Footer (Sign In)
            Padding(
              padding: const EdgeInsets.symmetric(vertical: 24),
              child: Row(
                mainAxisAlignment: MainAxisAlignment.center,
                children: [
                  Text("key_queston_discover".tr),
                  GestureDetector(
                    onTap: () async {
                      await OnboardingService.markOnboardingComplete();
                      if (context.mounted) {
                        NavigatorService.pushNamed(
                          AppRoutes.loginPassPinScreen,
                        );
                      }
                    },
                    child: Text(
                      "key_se_connecter".tr,
                      style: TextStyle(
                        color: accentColor,
                        fontWeight: FontWeight.bold,
                      ),
                    ),
                  ),
                ],
              ),
            ),
          ],
        ),
      ),
    );
  }

  // Widget pour créer les points indicateurs animés
  Widget _buildDot(int index, int currentPage, Color color) {
    bool isActive = index == currentPage;
    return AnimatedContainer(
      duration: const Duration(milliseconds: 200),
      margin: const EdgeInsets.only(right: 8),
      height: 8,
      width: isActive ? 32 : 8,
      decoration: BoxDecoration(
        color: isActive ? color : Colors.white,
        borderRadius: BorderRadius.circular(4),
        border: isActive ? null : Border.all(color: Colors.black12),
      ),
    );
  }
}

// Widget interne pour le contenu de chaque page
class OnboardingContent extends StatelessWidget {
  final String title, subtitle, image;

  const OnboardingContent({
    super.key,
    required this.title,
    required this.subtitle,
    required this.image,
  });

  @override
  Widget build(BuildContext context) {
    return Column(
      children: [
        const Spacer(),
        // Display the image based on file type
        _buildImageWidget(image),
        const Spacer(),
        Padding(
          padding: const EdgeInsets.symmetric(horizontal: 40),
          child: Text(
            title,
            textAlign: TextAlign.center,
            maxLines: 1,
            overflow: TextOverflow.ellipsis,
            style: const TextStyle(
              fontSize: 24,
              fontWeight: FontWeight.bold,
              color: Color(0xFF136779),
            ),
          ),
        ),
        const SizedBox(height: 16),
        Padding(
          padding: const EdgeInsets.symmetric(horizontal: 40),
          child: Text(
            subtitle,
            textAlign: TextAlign.center,
            style: const TextStyle(
              fontSize: 16,
              color: Colors.black54,
              height: 1.5,
            ),
          ),
        ),
        const Spacer(),
      ],
    );
  }

  // Widget to build image based on file type
  Widget _buildImageWidget(String imagePath) {
    if (imagePath.endsWith('.svg')) {
      return SvgPicture.asset(imagePath, height: 250, fit: BoxFit.contain);
    } else {
      return Image.asset(imagePath, height: 250, fit: BoxFit.contain);
    }
  }
}
