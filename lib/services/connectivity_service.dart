import 'dart:async';
import 'package:flutter/foundation.dart';
import 'package:http/http.dart' as http;
import 'connectivity_web.dart' if (dart.library.io) 'connectivity_stub.dart';

/// Layanan pemantau status koneksi internet real-time (Online / Offline)
class ConnectivityService {
  static final ConnectivityService _instance = ConnectivityService._internal();
  factory ConnectivityService() => _instance;
  ConnectivityService._internal();

  final ValueNotifier<bool> isOnlineNotifier = ValueNotifier<bool>(true);
  Timer? _pingTimer;

  bool get isOnline => isOnlineNotifier.value;

  void initialize() {
    // 1. Cek status awal browser/sistem jika berada di lingkungan Web
    if (kIsWeb) {
      isOnlineNotifier.value = isWebOnline;
      setupWebNetworkListeners((online) {
        _updateStatus(online);
      });
    }

    // 2. Lakukan pengecekan aktif pertama kali & set timer berkala
    checkConnection();
    _pingTimer?.cancel();
    _pingTimer = Timer.periodic(const Duration(seconds: 10), (_) {
      checkConnection();
    });
  }

  /// Memeriksa status koneksi aktif dengan melakukan request HEAD ringan
  Future<bool> checkConnection() async {
    // Pada web, jika navigator.onLine melapor offline, langsung update
    if (kIsWeb && !isWebOnline) {
      _updateStatus(false);
      return false;
    }

    try {
      final response = await http
          .head(Uri.parse('https://www.google.com'))
          .timeout(const Duration(seconds: 3));

      final bool online = response.statusCode >= 200 && response.statusCode < 400;
      _updateStatus(online);
      return online;
    } catch (_) {
      try {
        final fallbackRes = await http
            .head(Uri.parse('https://httpbin.org/status/200'))
            .timeout(const Duration(seconds: 3));
        final bool online = fallbackRes.statusCode >= 200 && fallbackRes.statusCode < 400;
        _updateStatus(online);
        return online;
      } catch (e) {
        _updateStatus(false);
        return false;
      }
    }
  }

  void _updateStatus(bool newStatus) {
    if (isOnlineNotifier.value != newStatus) {
      isOnlineNotifier.value = newStatus;
      if (newStatus) {
        debugPrint("🟢 ConnectivityService: Terhubung kembali ke Internet (Online).");
      } else {
        debugPrint("🔴 ConnectivityService: Internet terputus (Offline). Real-time AI tidak tersedia, riwayat lokal IndexedDB aktif.");
      }
    }
  }

  void dispose() {
    _pingTimer?.cancel();
  }
}
