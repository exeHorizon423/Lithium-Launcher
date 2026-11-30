package net.kdt.pojavlaunch.lithium;

import org.json.JSONArray;
import org.json.JSONException;
import org.json.JSONObject;

import java.io.ByteArrayOutputStream;
import java.io.IOException;
import java.nio.charset.Charset;
import java.util.ArrayList;
import java.util.List;
import java.util.UUID;

/** Skin and cape endpoints of api.minecraftservices.com for Microsoft accounts. */
final class MojangProfileApi {
    private static final String BASE = "https://api.minecraftservices.com/minecraft/profile";
    private static final Charset UTF8 = Charset.forName("UTF-8");

    static final class Cape {
        String id, name, url;
        boolean active;
    }

    static final class Profile {
        String skinUrl;
        boolean slim;
        final List<Cape> capes = new ArrayList<>();
    }

    private static Net.Response check(Net.Response response) throws IOException {
        if (response.ok()) return response;
        if (response.code == 401) throw new IOException("Session expired. Select the account again to refresh it.");
        if (response.code == 429) throw new IOException("Too many requests. Wait a minute and try again.");
        String message = "HTTP " + response.code;
        try {
            message = new JSONObject(response.text()).optString("errorMessage", message);
        } catch (JSONException ignored) {}
        throw new IOException(message);
    }

    static Profile load(String token) throws IOException, JSONException {
        JSONObject json = new JSONObject(check(Net.request("GET", BASE, token, null, null)).text());
        Profile profile = new Profile();
        JSONArray skins = json.optJSONArray("skins");
        for (int i = 0; skins != null && i < skins.length(); i++) {
            JSONObject skin = skins.getJSONObject(i);
            if (!"ACTIVE".equals(skin.optString("state"))) continue;
            profile.skinUrl = https(skin.optString("url"));
            profile.slim = "SLIM".equalsIgnoreCase(skin.optString("variant"));
        }
        JSONArray capes = json.optJSONArray("capes");
        for (int i = 0; capes != null && i < capes.length(); i++) {
            JSONObject entry = capes.getJSONObject(i);
            Cape cape = new Cape();
            cape.id = entry.getString("id");
            cape.name = entry.optString("alias", "Cape");
            cape.url = https(entry.optString("url"));
            cape.active = "ACTIVE".equals(entry.optString("state"));
            profile.capes.add(cape);
        }
        return profile;
    }

    static void uploadSkin(String token, byte[] png, boolean slim) throws IOException {
        String boundary = "lithium" + UUID.randomUUID().toString().replace("-", "");
        ByteArrayOutputStream body = new ByteArrayOutputStream();
        body.write(("--" + boundary + "\r\nContent-Disposition: form-data; name=\"variant\"\r\n\r\n"
                + (slim ? "slim" : "classic") + "\r\n").getBytes(UTF8));
        body.write(("--" + boundary + "\r\nContent-Disposition: form-data; name=\"file\"; filename=\"skin.png\"\r\n"
                + "Content-Type: image/png\r\n\r\n").getBytes(UTF8));
        body.write(png);
        body.write(("\r\n--" + boundary + "--\r\n").getBytes(UTF8));
        check(Net.request("POST", BASE + "/skins", token, "multipart/form-data; boundary=" + boundary, body.toByteArray()));
    }

    static void resetSkin(String token) throws IOException {
        check(Net.request("DELETE", BASE + "/skins/active", token, null, null));
    }

    static void showCape(String token, String capeId) throws IOException, JSONException {
        byte[] body = new JSONObject().put("capeId", capeId).toString().getBytes(UTF8);
        check(Net.request("PUT", BASE + "/capes/active", token, "application/json", body));
    }

    static void hideCape(String token) throws IOException {
        check(Net.request("DELETE", BASE + "/capes/active", token, null, null));
    }

    private static String https(String url) {
        return url.startsWith("http://") ? "https://" + url.substring(7) : url;
    }
}
