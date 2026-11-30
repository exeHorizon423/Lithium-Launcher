package net.kdt.pojavlaunch.lithium;

import android.content.Context;
import android.graphics.Bitmap;
import android.graphics.Canvas;
import android.graphics.Paint;

import net.kdt.pojavlaunch.PojavProfile;
import net.kdt.pojavlaunch.R;
import net.kdt.pojavlaunch.Tools;
import net.kdt.pojavlaunch.value.MinecraftAccount;

import java.io.File;
import java.io.IOException;
import java.util.ArrayList;
import java.util.Collections;
import java.util.List;

/** Read access to saved accounts, plus removal. */
public final class Accounts {
    public static List<MinecraftAccount> all() {
        List<MinecraftAccount> accounts = new ArrayList<>();
        String[] files = new File(Tools.DIR_ACCOUNT_NEW).list();
        if (files == null) return accounts;
        List<String> names = new ArrayList<>();
        for (String file : files)
            if (file.endsWith(".json")) names.add(file.substring(0, file.length() - 5));
        Collections.sort(names, String.CASE_INSENSITIVE_ORDER);
        for (String name : names) {
            MinecraftAccount account = MinecraftAccount.load(name);
            if (account != null) accounts.add(account);
        }
        return accounts;
    }

    /** The selected account, falling back to the first saved one. */
    public static MinecraftAccount current(Context context) {
        MinecraftAccount account = PojavProfile.getCurrentProfileContent(context, null);
        if (account != null) return account;
        List<MinecraftAccount> accounts = all();
        if (accounts.isEmpty()) return null;
        PojavProfile.setCurrentProfile(context, accounts.get(0).username);
        return accounts.get(0);
    }

    static void remove(Context context, MinecraftAccount account) {
        //noinspection ResultOfMethodCallIgnored
        new File(Tools.DIR_ACCOUNT_NEW, account.username + ".json").delete();
        //noinspection ResultOfMethodCallIgnored
        new File(Tools.DIR_CACHE, account.username + ".png").delete();
        if (account.username.equals(PojavProfile.getCurrentProfileName(context)))
            PojavProfile.setCurrentProfile(context, null);
    }

    static int typeName(MinecraftAccount account) {
        if (account.isElyBy) return R.string.lithium_type_ely;
        if (account.isDemo()) return R.string.lithium_type_demo;
        if (account.isMicrosoft) return R.string.lithium_type_microsoft;
        return R.string.lithium_type_offline;
    }

    static Bitmap avatar(Context context, MinecraftAccount account) {
        Bitmap face = account.getSkinFace();
        if (face != null) return face;
        File skin = SkinLibrary.avatar(context, account.username);
        if (skin != null) {
            try {
                Bitmap bitmap = SkinImages.decode(SkinLibrary.read(skin));
                if (SkinImages.isSkinSize(bitmap)) return SkinImages.renderHead(bitmap);
            } catch (IOException ignored) {}
        }
        Bitmap out = Bitmap.createBitmap(80, 80, Bitmap.Config.ARGB_8888);
        Canvas canvas = new Canvas(out);
        canvas.drawColor(0xFF3C8527);
        Paint paint = new Paint(Paint.ANTI_ALIAS_FLAG);
        paint.setColor(0xFFFFFFFF);
        paint.setTextSize(44);
        paint.setFakeBoldText(true);
        paint.setTextAlign(Paint.Align.CENTER);
        String letter = account.username.isEmpty() ? "?" : account.username.substring(0, 1).toUpperCase();
        canvas.drawText(letter, 40, 56, paint);
        return out;
    }
}
