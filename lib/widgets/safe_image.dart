import 'dart:io';
import 'package:flutter/material.dart';

/// Helper widget to render images safely from local file path or network URL.
class SafeImage extends StatelessWidget {
  final String imagePath;
  final String? fallbackUrl;
  final BoxFit fit;

  const SafeImage({
    super.key,
    required this.imagePath,
    this.fallbackUrl,
    this.fit = BoxFit.cover,
  });

  @override
  Widget build(BuildContext context) {
    if (imagePath.isNotEmpty && !imagePath.startsWith('http')) {
      final file = File(imagePath);
      if (file.existsSync()) {
        return Image.file(
          file,
          fit: fit,
          errorBuilder: (context, error, stackTrace) => _buildFallback(),
        );
      }
    }

    if (imagePath.startsWith('http')) {
      return Image.network(
        imagePath,
        fit: fit,
        errorBuilder: (context, error, stackTrace) => _buildFallback(),
      );
    }

    return _buildFallback();
  }

  Widget _buildFallback() {
    if (fallbackUrl != null && fallbackUrl!.startsWith('http')) {
      return Image.network(
        fallbackUrl!,
        fit: fit,
        errorBuilder: (context, error, stackTrace) => _buildPlaceholder(),
      );
    }
    return _buildPlaceholder();
  }

  Widget _buildPlaceholder() {
    return Container(
      color: const Color(0xFFF1F5F9),
      child: const Center(
        child: Icon(
          Icons.fastfood,
          color: Color(0xFF94A3B8),
          size: 24,
        ),
      ),
    );
  }
}
