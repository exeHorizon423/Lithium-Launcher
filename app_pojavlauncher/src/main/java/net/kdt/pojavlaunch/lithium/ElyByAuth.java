package net.kdt.pojavlaunch.lithium;

import android.graphics.Bitmap;
import android.util.Log;

import net.kdt.pojavlaunch.value.MinecraftAccount;

import org.json.JSONException;
import org.json.JSONObject;

import java.io.IOException;
import java.nio.charset.Charset;
import java.util.UUID;

/**
 * Ely.by authentication as documented at https://docs.ely.by/en/minecraft-auth.html
 * The password is only sent to Ely.by and is never stored.
 */
public final class ElyByAuth {
    private static final String BASE = "https://authserver.ely.by/auth/";

    public static final class TwoFactorRequired extends Exception {}

    private static Net.Response post(String endpoint, JSONObject body) throws IOException {
        return Net.request("POST", BASE + endpoint, null, "application/json",
                body.toString().getBytes(Charset.forName("UTF-8")));
    }

    private static String errorOf(Net.Response response) {
        try {
            return new JSONObject(response.text()).optString("errorMessage", "HTTP " + response.code);
        } catch (JSONException e) {
            return "HTTP " + response.code;
        }
    }

    public static MinecraftAccount login(String user, String password, String totp)
            throws IOException, JSONException, TwoFactorRequired {
        JSONObject body = new JSONObject();
        body.put("username", user);
        body.put("password", totp == null || totp.isEmpty() ? password : password + ":" + totp);
        body.put("clientToken", UUID.randomUUID().toString());
        Net.Response response = post("authenticate", body);
        if (!response.ok()) {
            String message = errorOf(response);
            if (message.contains("two factor")) throw new TwoFactorRequired();
            throw new IOException(message);
        }
        JSONObject json = new JSONObject(response.text());
        JSONObject profile = json.getJSONObject("selectedProfile");
        String name = profile.getString("name");
        if (!name.matches("[A-Za-z0-9_.\\-]{1,32}") || name.startsWith("."))
            throw new IOException("Unsupported player name: " + name);

        MinecraftAccount existing = MinecraftAccount.load(name);
        if (existing != null && !existing.isElyBy)
            throw new IOException("Another account named " + name + " is already saved. Remove it first.");
        MinecraftAccount account = existing != null ? existing : new MinecraftAccount();
        account.username = name;
        account.profileId = dashed(profile.getString("id"));
        account.accessToken = json.getString("accessToken");
        account.clientToken = json.getString("clientToken");
        account.isElyBy = true;
        account.isMicrosoft = false;
        account.save();
        updateFace(account);
        return account;
    }

    /** Validates the token and refreshes it when expired. Throws when the user must log in again. */
    public static void ensureValid(MinecraftAccount account) throws IOException, JSONException {
        JSONObject body = new JSONObject();
        body.put("accessToken", account.accessToken);
        if (post("validate", body).ok()) return;
        body.put("clientToken", account.clientToken);
        Net.Response response = post("refresh", body);
        if (!response.ok()) throw new IOException(errorOf(response));
        account.accessToken = new JSONObject(response.text()).getString("accessToken");
        account.save();
    }

    /** Invalidates the stored token on logout. Best effort. */
    static void invalidate(MinecraftAccount account) {
        try {
            JSONObject body = new JSONObject();
            body.put("accessToken", account.accessToken);
            body.put("clientToken", account.clientToken);
            post("invalidate", body);
        } catch (IOException | JSONException e) {
            Log.w("ElyByAuth", "Could not invalidate token", e);
        }
    }

    static String skinUrl(String username) {
        return "https://skinsystem.ely.by/skins/" + username + ".png";
    }

    static void updateFace(MinecraftAccount account) {
        try {
            Bitmap skin = SkinImages.decode(Net.download(skinUrl(account.username)));
            if (skin != null) SkinImages.saveFace(skin, account.username);
        } catch (IOException e) {
            Log.w("ElyByAuth", "No skin for " + account.username, e);
        }
    }

    private static String dashed(String id) {
        if (id.length() != 32) return id;
        return id.substring(0, 8) + "-" + id.substring(8, 12) + "-" + id.substring(12, 16) + "-"
                + id.substring(16, 20) + "-" + id.substring(20);
    }
}
