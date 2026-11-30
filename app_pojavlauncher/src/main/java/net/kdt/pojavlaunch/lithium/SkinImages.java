package net.kdt.pojavlaunch.lithium;

import android.graphics.Bitmap;
import android.graphics.BitmapFactory;
import android.graphics.Canvas;
import android.graphics.Color;
import android.graphics.Matrix;
import android.graphics.Paint;
import android.graphics.Rect;

import net.kdt.pojavlaunch.Tools;

import java.io.File;
import java.io.FileOutputStream;
import java.io.IOException;
import java.io.OutputStream;

/** Validation and 2D rendering of Minecraft skin and cape textures. */
final class SkinImages {
    static Bitmap decode(byte[] png) {
        if (png == null || png.length < 8 || (png[0] & 0xff) != 0x89 || png[1] != 'P' || png[2] != 'N' || png[3] != 'G')
            return null;
        BitmapFactory.Options options = new BitmapFactory.Options();
        options.inJustDecodeBounds = true;
        BitmapFactory.decodeByteArray(png, 0, png.length, options);
        if (options.outWidth > 1024 || options.outHeight > 1024) return null;
        options.inJustDecodeBounds = false;
        options.inScaled = false;
        return BitmapFactory.decodeByteArray(png, 0, png.length, options);
    }

    static boolean isSkinSize(Bitmap skin) {
        return skin != null && skin.getWidth() == 64 && (skin.getHeight() == 64 || skin.getHeight() == 32);
    }

    private static void part(Canvas canvas, Bitmap source, float unit, int sx, int sy, int w, int h,
                             int dx, int dy, boolean mirror) {
        if (sx + w > source.getWidth() / unit || sy + h > source.getHeight() / unit) return;
        Paint paint = new Paint();
        paint.setFilterBitmap(false);
        Bitmap piece = Bitmap.createBitmap(source, (int) (sx * unit), (int) (sy * unit),
                (int) (w * unit), (int) (h * unit));
        if (mirror) {
            Matrix matrix = new Matrix();
            matrix.preScale(-1, 1);
            piece = Bitmap.createBitmap(piece, 0, 0, piece.getWidth(), piece.getHeight(), matrix, false);
        }
        canvas.drawBitmap(piece, null, new Rect(dx * 10, dy * 10, (dx + w) * 10, (dy + h) * 10), paint);
    }

    /** Legacy 64x32 skins often fill the unused hat area with one opaque color. */
    private static boolean hasTransparency(Bitmap skin, int x, int y, int w, int h) {
        for (int i = x; i < x + w; i++)
            for (int j = y; j < y + h; j++)
                if (Color.alpha(skin.getPixel(i, j)) < 128) return true;
        return false;
    }

    /** Front and back view of the character, side by side. */
    static Bitmap renderBody(Bitmap skin, boolean slim) {
        float u = skin.getWidth() / 64f;
        boolean modern = skin.getHeight() == skin.getWidth();
        int a = slim && modern ? 3 : 4;
        Bitmap out = Bitmap.createBitmap(360, 320, Bitmap.Config.ARGB_8888);
        Canvas c = new Canvas(out);
        boolean hat = modern || hasTransparency(skin, (int) (32 * u), 0, (int) (32 * u), (int) (16 * u));

        // front, columns 0..15
        part(c, skin, u, 8, 8, 8, 8, 4, 0, false);
        part(c, skin, u, 20, 20, 8, 12, 4, 8, false);
        part(c, skin, u, 44, 20, a, 12, 4 - a, 8, false);
        part(c, skin, u, 4, 20, 4, 12, 4, 20, false);
        if (modern) {
            part(c, skin, u, 36, 52, a, 12, 12, 8, false);
            part(c, skin, u, 20, 52, 4, 12, 8, 20, false);
            part(c, skin, u, 20, 36, 8, 12, 4, 8, false);
            part(c, skin, u, 44, 36, a, 12, 4 - a, 8, false);
            part(c, skin, u, 52, 52, a, 12, 12, 8, false);
            part(c, skin, u, 4, 36, 4, 12, 4, 20, false);
            part(c, skin, u, 4, 52, 4, 12, 8, 20, false);
        } else {
            part(c, skin, u, 44, 20, a, 12, 12, 8, true);
            part(c, skin, u, 4, 20, 4, 12, 8, 20, true);
        }
        if (hat) part(c, skin, u, 40, 8, 8, 8, 4, 0, false);

        // back, columns 20..35
        int o = 20;
        part(c, skin, u, 24, 8, 8, 8, o + 4, 0, false);
        part(c, skin, u, 32, 20, 8, 12, o + 4, 8, false);
        part(c, skin, u, 48 + a, 20, a, 12, o + 12, 8, false);
        part(c, skin, u, 12, 20, 4, 12, o + 8, 20, false);
        if (modern) {
            part(c, skin, u, 40 + a, 52, a, 12, o + 4 - a, 8, false);
            part(c, skin, u, 28, 52, 4, 12, o + 4, 20, false);
            part(c, skin, u, 32, 36, 8, 12, o + 4, 8, false);
            part(c, skin, u, 48 + a, 36, a, 12, o + 12, 8, false);
            part(c, skin, u, 56 + a, 52, a, 12, o + 4 - a, 8, false);
            part(c, skin, u, 12, 36, 4, 12, o + 8, 20, false);
            part(c, skin, u, 12, 52, 4, 12, o + 4, 20, false);
        } else {
            part(c, skin, u, 48 + a, 20, a, 12, o + 4 - a, 8, true);
            part(c, skin, u, 12, 20, 4, 12, o + 4, 20, true);
        }
        if (hat) part(c, skin, u, 56, 8, 8, 8, o + 4, 0, false);
        return out;
    }

    static Bitmap renderHead(Bitmap skin) {
        float u = skin.getWidth() / 64f;
        Bitmap out = Bitmap.createBitmap(80, 80, Bitmap.Config.ARGB_8888);
        Canvas c = new Canvas(out);
        part(c, skin, u, 8, 8, 8, 8, 0, 0, false);
        if (skin.getHeight() == skin.getWidth() || hasTransparency(skin, (int) (40 * u), (int) (8 * u), (int) (8 * u), (int) (8 * u)))
            part(c, skin, u, 40, 8, 8, 8, 0, 0, false);
        return out;
    }

    /** The outward face of a cape texture. */
    static Bitmap renderCape(Bitmap cape) {
        float u = cape.getWidth() / 64f;
        Bitmap out = Bitmap.createBitmap(100, 160, Bitmap.Config.ARGB_8888);
        part(new Canvas(out), cape, u, 1, 1, 10, 16, 0, 0, false);
        return out;
    }

    static void saveFace(Bitmap skin, String username) throws IOException {
        File file = new File(Tools.DIR_CACHE, username + ".png");
        try (OutputStream out = new FileOutputStream(file)) {
            renderHead(skin).compress(Bitmap.CompressFormat.PNG, 100, out);
        }
    }
}
