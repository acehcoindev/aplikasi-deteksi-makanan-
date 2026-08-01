import 'dart:html' as html;

Future<bool> shareNativeWeb({required String title, required String text, String? url}) async {
  try {
    final navigator = html.window.navigator;
    final shareData = <String, dynamic>{
      'title': title,
      'text': text,
      if (url != null && url.isNotEmpty) 'url': url,
    };
    await navigator.share(shareData);
    return true;
  } catch (e) {
    return false;
  }
}
