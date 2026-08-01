import 'dart:html' as html;

bool get isWebOnline => html.window.navigator.onLine ?? true;

void setupWebNetworkListeners(void Function(bool isOnline) callback) {
  html.window.onOnline.listen((_) => callback(true));
  html.window.onOffline.listen((_) => callback(false));
}
