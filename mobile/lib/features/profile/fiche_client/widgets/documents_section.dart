import 'dart:convert';
import 'dart:typed_data';

import 'package:flutter/material.dart';
import 'package:millime/models/docInY.dart';
import 'package:millime/theme/theme_helper.dart';

/// Documents section: header with count badge + 2-col grid
class DocumentsSection extends StatelessWidget {
  const DocumentsSection({
    super.key,
    required this.docs,
    required this.isLoading,
    required this.onImageTap,
  });

  final List<DocInY> docs;
  final bool isLoading;
  final void Function(Uint8List) onImageTap;

  @override
  Widget build(BuildContext context) {
    return Column(
      crossAxisAlignment: CrossAxisAlignment.start,
      children: [
        // Section header
        Row(
          children: [
            Container(
              width: 32,
              height: 32,
              decoration: BoxDecoration(
                color: appTheme.primaryColor.withValues(alpha: 0.09),
                borderRadius: BorderRadius.circular(9),
              ),
              child: Icon(
                Icons.folder_copy_outlined,
                color: appTheme.primaryColor,
                size: 17,
              ),
            ),
            const SizedBox(width: 10),
            Text(
              'Documents',
              style: TextStyle(
                fontSize: 13,
                fontWeight: FontWeight.w600,
                color: appTheme.black_900,
              ),
            ),
            const Spacer(),
            if (!isLoading && docs.isNotEmpty)
              Container(
                padding: const EdgeInsets.symmetric(horizontal: 9, vertical: 3),
                decoration: BoxDecoration(
                  color: appTheme.primaryColor.withValues(alpha: 0.09),
                  borderRadius: BorderRadius.circular(20),
                ),
                child: Text(
                  '${docs.length}',
                  style: TextStyle(
                    fontSize: 11,
                    fontWeight: FontWeight.w600,
                    color: appTheme.primaryColor,
                  ),
                ),
              ),
          ],
        ),
        const SizedBox(height: 14),

        // Content
        if (isLoading)
          Center(
            child: Padding(
              padding: const EdgeInsets.symmetric(vertical: 28),
              child: CircularProgressIndicator(
                color: appTheme.primaryColor,
                strokeWidth: 2.5,
              ),
            ),
          )
        else if (docs.isEmpty)
          _EmptyDocuments()
        else
          GridView.builder(
            shrinkWrap: true,
            physics: const NeverScrollableScrollPhysics(),
            gridDelegate: const SliverGridDelegateWithFixedCrossAxisCount(
              crossAxisCount: 2,
              crossAxisSpacing: 12,
              mainAxisSpacing: 12,
              childAspectRatio: 0.80,
            ),
            itemCount: docs.length,
            itemBuilder: (context, i) {
              final doc = docs[i];
              Uint8List? imageBytes;
              try {
                if (doc.docInYImageScan != null) {
                  imageBytes = base64.decode(doc.docInYImageScan.toString());
                }
              } catch (_) {}

              return _DocumentCard(
                label: doc.docinx?.docInDsg ?? '',
                imageBytes: imageBytes,
                onTap: imageBytes != null
                    ? () => onImageTap(imageBytes!)
                    : null,
              );
            },
          ),
      ],
    );
  }
}

/// Empty state placeholder
class _EmptyDocuments extends StatelessWidget {
  @override
  Widget build(BuildContext context) {
    return Container(
      width: double.infinity,
      padding: const EdgeInsets.symmetric(vertical: 32),
      decoration: BoxDecoration(
        color: appTheme.greyCustom.withValues(alpha: 0.05),
        borderRadius: BorderRadius.circular(14),
        border: Border.all(color: appTheme.greyCustom.withValues(alpha: 0.12)),
      ),
      child: Column(
        children: [
          Icon(
            Icons.folder_open_outlined,
            size: 40,
            color: appTheme.greyCustom.withValues(alpha: 0.35),
          ),
          const SizedBox(height: 10),
          Text(
            'Aucun document disponible',
            style: TextStyle(fontSize: 13, color: appTheme.greyCustom),
          ),
        ],
      ),
    );
  }
}

/// Document thumbnail card — image fill + zoom affordance + label
class _DocumentCard extends StatelessWidget {
  const _DocumentCard({
    required this.label,
    required this.imageBytes,
    this.onTap,
  });

  final String label;
  final Uint8List? imageBytes;
  final VoidCallback? onTap;

  @override
  Widget build(BuildContext context) {
    return GestureDetector(
      onTap: onTap,
      child: Container(
        decoration: BoxDecoration(
          color: appTheme.white_A700,
          borderRadius: BorderRadius.circular(14),
          boxShadow: [
            BoxShadow(
              color: Colors.black.withValues(alpha: 0.05),
              blurRadius: 8,
              offset: const Offset(0, 2),
            ),
          ],
        ),
        child: Column(
          crossAxisAlignment: CrossAxisAlignment.stretch,
          children: [
            Expanded(
              child: ClipRRect(
                borderRadius: const BorderRadius.vertical(
                  top: Radius.circular(14),
                ),
                child: imageBytes != null
                    ? Stack(
                        fit: StackFit.expand,
                        children: [
                          Image.memory(imageBytes!, fit: BoxFit.cover),
                          // Subtle bottom scrim
                          Positioned(
                            bottom: 0,
                            left: 0,
                            right: 0,
                            height: 44,
                            child: DecoratedBox(
                              decoration: BoxDecoration(
                                gradient: LinearGradient(
                                  begin: Alignment.topCenter,
                                  end: Alignment.bottomCenter,
                                  colors: [
                                    Colors.transparent,
                                    Colors.black.withValues(alpha: 0.2),
                                  ],
                                ),
                              ),
                            ),
                          ),
                          // Zoom badge
                          Positioned(
                            bottom: 8,
                            right: 8,
                            child: Container(
                              width: 26,
                              height: 26,
                              decoration: BoxDecoration(
                                color: Colors.black.withValues(alpha: 0.38),
                                borderRadius: BorderRadius.circular(8),
                              ),
                              child: const Icon(
                                Icons.zoom_in_rounded,
                                color: Colors.white,
                                size: 15,
                              ),
                            ),
                          ),
                        ],
                      )
                    : Container(
                        color: appTheme.greyCustom.withValues(alpha: 0.06),
                        child: Icon(
                          Icons.description_outlined,
                          size: 36,
                          color: appTheme.greyCustom.withValues(alpha: 0.35),
                        ),
                      ),
              ),
            ),
            Padding(
              padding: const EdgeInsets.symmetric(horizontal: 10, vertical: 9),
              child: Text(
                label,
                textAlign: TextAlign.center,
                maxLines: 2,
                overflow: TextOverflow.ellipsis,
                style: TextStyle(
                  fontSize: 11,
                  fontWeight: FontWeight.w500,
                  color: appTheme.black_900,
                  height: 1.3,
                ),
              ),
            ),
          ],
        ),
      ),
    );
  }
}
