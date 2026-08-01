import 'package:flutter/material.dart';
import 'package:flutter/services.dart';
import 'share_web.dart' if (dart.library.io) 'share_stub.dart';
import '../models/scanned_food.dart';

class ShareService {
  /// Memformat data analisis makanan menjadi teks ringkas dan informatif
  static String formatFoodResult(ScannedFood food) {
    final buffer = StringBuffer();
    buffer.writeln("🍽️ *Hasil Analisis Makanan: ${food.name}*");
    buffer.writeln("----------------------------------");
    buffer.writeln("📊 Akurasi AI (LiteRT): ${(food.confidence * 100).toStringAsFixed(1)}%");
    buffer.writeln("🔥 Kalori: ${food.calories.toStringAsFixed(0)} kkal");
    buffer.writeln("🌾 Karbohidrat: ${food.carbs.toStringAsFixed(0)} g");
    buffer.writeln("💪 Protein: ${food.protein.toStringAsFixed(0)} g");
    buffer.writeln("💧 Lemak: ${food.fat.toStringAsFixed(0)} g");
    buffer.writeln("🌿 Serat: ${food.fiber.toStringAsFixed(1)} g");

    if (food.hasRecipe && food.recipeTitle.isNotEmpty) {
      buffer.writeln("\n📖 *Resep Rekomendasi: ${food.recipeTitle}*");
      if (food.recipeIngredients.isNotEmpty) {
        final cleanIngredients = food.recipeIngredients.replaceAll(';', ', ');
        buffer.writeln("Bahan: $cleanIngredients");
      }
    }

    buffer.writeln("\nDiisi & dianalisis dengan aplikasi Food Recognizer AI 🚀");
    return buffer.toString();
  }

  /// Membagikan hasil analisis menggunakan Web Share API jika tersedia,
  /// atau fallback dengan menyalin ke Clipboard beserta notifikasi SnackBar.
  static Future<void> shareFoodResult(BuildContext context, ScannedFood food) async {
    final shareText = formatFoodResult(food);
    final title = "Hasil Analisis Nutrisi - ${food.name}";

    final bool sharedSuccessfully = await shareNativeWeb(
      title: title,
      text: shareText,
    );

    if (!sharedSuccessfully && context.mounted) {
      await Clipboard.setData(ClipboardData(text: shareText));

      ScaffoldMessenger.of(context).clearSnackBars();
      ScaffoldMessenger.of(context).showSnackBar(
        SnackBar(
          content: Row(
            children: [
              const Icon(Icons.check_circle, color: Colors.white, size: 20),
              const SizedBox(width: 10),
              Expanded(
                child: Text(
                  "Hasil analisis ${food.name} berhasil disalin ke papan klip!",
                  style: const TextStyle(fontWeight: FontWeight.bold, fontSize: 13),
                ),
              ),
            ],
          ),
          backgroundColor: const Color(0xFF10B981),
          behavior: SnackBarBehavior.floating,
          shape: RoundedRectangleBorder(borderRadius: BorderRadius.circular(10)),
          duration: const Duration(seconds: 3),
        ),
      );
    }
  }
}
