package com.example.event_management_app;

import android.content.Context;
import android.content.Intent;
import android.graphics.Bitmap;
import android.graphics.BitmapFactory;
import android.net.Uri;

import androidx.core.content.FileProvider;

import java.io.File;
import java.io.FileOutputStream;
import java.io.InputStream;

// Share an event with its photo (WhatsApp card) plus the details text.
public class ShareHelper {

    public static void shareEvent(Context context, String title, String date,
                                  String time, String venue, String priceLine,
                                  int imageRes, String imageUri) {
        String text = "You are invited to an event on Event!"
                + "\n\n" + title
                + "\nDate: " + date + " at " + time
                + "\nLocation: " + venue
                + "\n" + priceLine
                + "\n\nOpen Event app to book your ticket.";
        try {
            Bitmap bitmap = null;
            if (imageUri != null && imageUri.startsWith("base64:")) {
                byte[] bytes = android.util.Base64.decode(
                        imageUri.substring(7), android.util.Base64.DEFAULT);
                bitmap = BitmapFactory.decodeByteArray(bytes, 0, bytes.length);
            } else if (imageUri != null) {
                InputStream in = context.getContentResolver()
                        .openInputStream(Uri.parse(imageUri));
                if (in != null) {
                    bitmap = BitmapFactory.decodeStream(in);
                    in.close();
                }
            }
            if (bitmap == null && imageRes != 0) {
                bitmap = BitmapFactory.decodeResource(
                        context.getResources(), imageRes);
            }
            if (bitmap != null) {
                File dir = new File(context.getCacheDir(), "shared");
                if (!dir.exists()) dir.mkdirs();
                File file = new File(dir, "event.jpg");
                FileOutputStream out = new FileOutputStream(file);
                bitmap.compress(Bitmap.CompressFormat.JPEG, 85, out);
                out.close();
                Uri uri = FileProvider.getUriForFile(context,
                        "com.example.event_management_app.fileprovider", file);
                Intent share = new Intent(Intent.ACTION_SEND);
                share.setType("image/jpeg");
                share.putExtra(Intent.EXTRA_STREAM, uri);
                share.putExtra(Intent.EXTRA_TEXT, text);
                share.addFlags(Intent.FLAG_GRANT_READ_URI_PERMISSION);
                context.startActivity(Intent.createChooser(share, "Share event"));
                return;
            }
        } catch (Exception e) {
            // Photo share failed: fall back to text only.
        }
        Intent share = new Intent(Intent.ACTION_SEND);
        share.setType("text/plain");
        share.putExtra(Intent.EXTRA_TEXT, text);
        context.startActivity(Intent.createChooser(share, "Share event"));
    }
}
