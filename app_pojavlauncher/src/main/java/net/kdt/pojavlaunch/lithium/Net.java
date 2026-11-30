package net.kdt.pojavlaunch.lithium;

import java.io.ByteArrayOutputStream;
import java.io.IOException;
import java.io.InputStream;
import java.io.OutputStream;
import java.net.HttpURLConnection;
import java.net.URL;

/** Minimal HTTP helper. All calls block, so use them off the main thread. */
final class Net {
    static final class Response {
        final int code;
        final byte[] body;
        Response(int code, byte[] body) { this.code = code; this.body = body; }
        boolean ok() { return code >= 200 && code < 300; }
        String text() { return new String(body, java.nio.charset.Charset.forName("UTF-8")); }
    }

    static Response request(String method, String url, String bearer, String contentType, byte[] body) throws IOException {
        HttpURLConnection connection = (HttpURLConnection) new URL(url).openConnection();
        try {
            connection.setConnectTimeout(15000);
            connection.setReadTimeout(20000);
            connection.setRequestMethod(method);
            connection.setRequestProperty("User-Agent", "LithiumLauncher");
            if (bearer != null) connection.setRequestProperty("Authorization", "Bearer " + bearer);
            if (contentType != null) connection.setRequestProperty("Content-Type", contentType);
            if (body != null) {
                connection.setDoOutput(true);
                try (OutputStream out = connection.getOutputStream()) {
                    out.write(body);
                }
            }
            int code = connection.getResponseCode();
            InputStream in = code >= 400 ? connection.getErrorStream() : connection.getInputStream();
            ByteArrayOutputStream result = new ByteArrayOutputStream();
            if (in != null) {
                try (InputStream stream = in) {
                    byte[] buffer = new byte[8192];
                    int read;
                    while ((read = stream.read(buffer)) != -1) {
                        result.write(buffer, 0, read);
                        if (result.size() > 8 * 1024 * 1024) throw new IOException("Response too large");
                    }
                }
            }
            return new Response(code, result.toByteArray());
        } finally {
            connection.disconnect();
        }
    }

    static byte[] download(String url) throws IOException {
        Response response = request("GET", url, null, null, null);
        if (!response.ok()) throw new IOException("HTTP " + response.code);
        return response.body;
    }
}
