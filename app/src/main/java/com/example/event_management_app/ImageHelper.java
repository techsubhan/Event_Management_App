package com.example.event_management_app;

import android.net.Uri;
import android.widget.ImageView;

// Loads a picked photo safely. If the photo is missing or its permission
// is gone, a fallback picture is shown instead of crashing the app.
public class ImageHelper {

    public static void load(ImageView imageView, String uriText, int fallbackRes) {
        if (uriText != null && uriText.startsWith("base64:")) {
            try {
                byte[] bytes = android.util.Base64.decode(
                        uriText.substring(7), android.util.Base64.DEFAULT);
                android.graphics.Bitmap bitmap = android.graphics.BitmapFactory
                        .decodeByteArray(bytes, 0, bytes.length);
                if (bitmap != null) {
                    imageView.setImageBitmap(bitmap);
                    return;
                }
            } catch (Exception e) {
                // Fall through to the fallback picture.
            }
        }
        if (uriText != null && !uriText.isEmpty()) {
            try {
                imageView.setImageURI(Uri.parse(uriText));
                if (imageView.getDrawable() != null) {
                    return;
                }
            } catch (Exception e) {
                // Photo cannot be opened any more, use the fallback below.
            }
        }
        if (fallbackRes != 0) {
            imageView.setImageResource(fallbackRes);
        }
    }
}
