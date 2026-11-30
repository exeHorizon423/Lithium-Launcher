package net.kdt.pojavlaunch.lithium;

import android.content.Context;

import net.kdt.pojavlaunch.Tools;

import java.io.ByteArrayOutputStream;
import java.io.File;
import java.io.FileInputStream;
import java.io.FileOutputStream;
import java.io.IOException;
import java.io.InputStream;
import java.io.OutputStream;
import java.util.ArrayList;
import java.util.Arrays;
import java.util.List;

/** Imported skins, stored as PNG files in the private app directory. */
final class SkinLibrary {
    private static final String PREFS = "lithium_skins";

    private static File directory() {
        File dir = new File(Tools.DIR_DATA, "lithium_skins");
        //noinspection ResultOfMethodCallIgnored
        dir.mkdirs();
        return dir;
    }

    static List<File> list() {
        File[] files = directory().listFiles((d, name) -> name.endsWith(".png"));
        if (files == null) return new ArrayList<>();
        Arrays.sort(files);
        return new ArrayList<>(Arrays.asList(files));
    }

    static byte[] readAll(InputStream in, int limit) throws IOException {
        ByteArrayOutputStream out = new ByteArrayOutputStream();
        byte[] buffer = new byte[4096];
        int read;
        while ((read = in.read(buffer)) != -1) {
            out.write(buffer, 0, read);
            if (out.size() > limit) throw new IOException("File is too large");
        }
        return out.toByteArray();
    }

    static byte[] read(File file) throws IOException {
        try (InputStream in = new FileInputStream(file)) {
            return readAll(in, 1024 * 1024);
        }
    }

    static File add(byte[] png) throws IOException {
        File file = new File(directory(), "skin_" + System.currentTimeMillis() + ".png");
        try (OutputStream out = new FileOutputStream(file)) {
            out.write(png);
        }
        return file;
    }

    static void delete(Context context, File file) {
        //noinspection ResultOfMethodCallIgnored
        file.delete();
        context.getSharedPreferences(PREFS, Context.MODE_PRIVATE).edit()
                .remove("slim_" + file.getName()).apply();
    }

    static boolean isSlim(Context context, File file) {
        return context.getSharedPreferences(PREFS, Context.MODE_PRIVATE).getBoolean("slim_" + file.getName(), false);
    }

    static void setSlim(Context context, File file, boolean slim) {
        context.getSharedPreferences(PREFS, Context.MODE_PRIVATE).edit()
                .putBoolean("slim_" + file.getName(), slim).apply();
    }

    /** Launcher avatar of an offline profile. It is not visible in game. */
    static void setAvatar(Context context, String account, File skin) {
        context.getSharedPreferences(PREFS, Context.MODE_PRIVATE).edit()
                .putString("avatar_" + account, skin.getName()).apply();
    }

    static File avatar(Context context, String account) {
        String name = context.getSharedPreferences(PREFS, Context.MODE_PRIVATE).getString("avatar_" + account, null);
        if (name == null) return null;
        File file = new File(directory(), name);
        return file.isFile() ? file : null;
    }
}
