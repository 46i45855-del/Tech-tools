package com.techtools;

import android.content.Context;
import android.graphics.Bitmap;
import android.graphics.BitmapFactory;
import android.graphics.Canvas;
import android.graphics.Color;
import android.net.Uri;

import java.io.ByteArrayOutputStream;
import java.io.InputStream;

/** Turns a chosen photo into a small JPEG the free reading service will accept. */
final class Photos {

    private static final int MAX_SIDE = 1600;
    private static final int MAX_BYTES = 950000;

    private Photos() { }

    static byte[] prepare(Context context, Uri uri) throws Exception {
        BitmapFactory.Options bounds = new BitmapFactory.Options();
        bounds.inJustDecodeBounds = true;
        InputStream first = context.getContentResolver().openInputStream(uri);
        if (first == null) throw new Exception("decode");
        BitmapFactory.decodeStream(first, null, bounds);
        first.close();
        if (bounds.outWidth <= 0 || bounds.outHeight <= 0) throw new Exception("decode");

        int sample = 1;
        int longest = Math.max(bounds.outWidth, bounds.outHeight);
        while (longest / sample > MAX_SIDE * 2) sample *= 2;

        BitmapFactory.Options options = new BitmapFactory.Options();
        options.inSampleSize = sample;
        InputStream second = context.getContentResolver().openInputStream(uri);
        if (second == null) throw new Exception("decode");
        Bitmap decoded = BitmapFactory.decodeStream(second, null, options);
        second.close();
        if (decoded == null) throw new Exception("decode");

        Bitmap scaled = decoded;
        int decodedLongest = Math.max(decoded.getWidth(), decoded.getHeight());
        if (decodedLongest > MAX_SIDE) {
            float factor = (float) MAX_SIDE / (float) decodedLongest;
            scaled = Bitmap.createScaledBitmap(decoded,
                    Math.max(1, Math.round(decoded.getWidth() * factor)),
                    Math.max(1, Math.round(decoded.getHeight() * factor)), true);
        }

        Bitmap flattened = Bitmap.createBitmap(scaled.getWidth(), scaled.getHeight(), Bitmap.Config.ARGB_8888);
        Canvas canvas = new Canvas(flattened);
        canvas.drawColor(Color.WHITE);
        canvas.drawBitmap(scaled, 0f, 0f, null);

        byte[] jpeg = compress(flattened, 85);
        if (jpeg.length > MAX_BYTES) jpeg = compress(flattened, 55);
        if (jpeg.length > MAX_BYTES) throw new Exception("too-large");
        return jpeg;
    }

    private static byte[] compress(Bitmap bitmap, int quality) {
        ByteArrayOutputStream out = new ByteArrayOutputStream();
        bitmap.compress(Bitmap.CompressFormat.JPEG, quality, out);
        return out.toByteArray();
    }
}
