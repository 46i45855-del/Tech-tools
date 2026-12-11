package com.techtools;

import org.json.JSONArray;
import org.json.JSONObject;

import java.io.ByteArrayOutputStream;
import java.io.IOException;
import java.io.InputStream;
import java.io.OutputStream;
import java.io.UnsupportedEncodingException;
import java.net.HttpURLConnection;
import java.net.URL;
import java.net.URLEncoder;

/** The only two things that talk to the internet: the translation service and the photo reading service. */
final class Net {

    private static final String TRANSLATE = "https://translate.googleapis.com/translate_a/single";
    private static final String OCR = "https://api.ocr.space/parse/image";

    static final class Translation {
        final String text;
        final String detected;

        Translation(String text, String detected) {
            this.text = text;
            this.detected = detected;
        }
    }

    static final class NetException extends Exception {
        final String kind;

        NetException(String kind) {
            super(kind);
            this.kind = kind;
        }
    }

    private Net() { }

    static Translation translate(String text, String toCode) throws NetException {
        String query;
        try {
            query = URLEncoder.encode(text, "UTF-8");
        } catch (UnsupportedEncodingException problem) {
            throw new NetException("unreachable");
        }
        String address = TRANSLATE + "?client=gtx&sl=auto&tl=" + toCode + "&dt=t&q=" + query;
        HttpURLConnection connection = null;
        try {
            connection = (HttpURLConnection) new URL(address).openConnection();
            connection.setConnectTimeout(20000);
            connection.setReadTimeout(40000);
            connection.setRequestMethod("GET");
            int status = connection.getResponseCode();
            if (status != 200) throw new NetException("unreachable");
            String body = readAll(connection.getInputStream());
            JSONArray root = new JSONArray(body);
            JSONArray segments = root.optJSONArray(0);
            StringBuilder out = new StringBuilder();
            if (segments != null) {
                for (int i = 0; i < segments.length(); i++) {
                    JSONArray segment = segments.optJSONArray(i);
                    if (segment != null) out.append(segment.optString(0, ""));
                }
            }
            String translated = out.toString().trim();
            if (translated.isEmpty()) throw new NetException("unreachable");
            String detected = root.optString(2, "");
            return new Translation(translated, detected);
        } catch (NetException known) {
            throw known;
        } catch (Exception problem) {
            throw new NetException("unreachable");
        } finally {
            if (connection != null) connection.disconnect();
        }
    }

    static String readPhoto(byte[] jpeg, String key, String language) throws NetException {
        String boundary = "----techtools" + System.currentTimeMillis();
        HttpURLConnection connection = null;
        try {
            connection = (HttpURLConnection) new URL(OCR).openConnection();
            connection.setConnectTimeout(20000);
            connection.setReadTimeout(90000);
            connection.setRequestMethod("POST");
            connection.setDoOutput(true);
            connection.setRequestProperty("Content-Type", "multipart/form-data; boundary=" + boundary);

            OutputStream out = connection.getOutputStream();
            writeField(out, boundary, "apikey", key);
            writeField(out, boundary, "language", language);
            writeField(out, boundary, "OCREngine", "1");
            writeField(out, boundary, "isOverlayRequired", "false");
            writeField(out, boundary, "scale", "true");
            writeFile(out, boundary, "file", "photo.jpg", "image/jpeg", jpeg);
            out.write(("--" + boundary + "--\r\n").getBytes("UTF-8"));
            out.flush();
            out.close();

            int status = connection.getResponseCode();
            InputStream stream = status >= 400 ? connection.getErrorStream() : connection.getInputStream();
            String body = stream == null ? "" : readAll(stream);
            if (status == 429) throw new NetException("busy");
            if (status == 401 || status == 403) throw new NetException("key");
            if (status != 200) throw new NetException("unreachable");

            JSONObject json = new JSONObject(body);
            if (json.optBoolean("IsErroredOnProcessing", false)) {
                Object raw = json.opt("ErrorMessage");
                String message = raw == null ? "" : String.valueOf(raw);
                if (message.contains("E581") || message.toLowerCase().contains("rate limit")) throw new NetException("busy");
                if (message.contains("apikey") || message.contains("API key") || message.contains("E5")) throw new NetException("key");
                throw new NetException("service");
            }
            JSONArray results = json.optJSONArray("ParsedResults");
            StringBuilder text = new StringBuilder();
            if (results != null) {
                for (int i = 0; i < results.length(); i++) {
                    JSONObject result = results.optJSONObject(i);
                    if (result != null) {
                        String part = result.optString("ParsedText", "");
                        if (!part.trim().isEmpty()) {
                            if (text.length() > 0) text.append('\n');
                            text.append(part.trim());
                        }
                    }
                }
            }
            return text.toString().trim();
        } catch (NetException known) {
            throw known;
        } catch (Exception problem) {
            throw new NetException("unreachable");
        } finally {
            if (connection != null) connection.disconnect();
        }
    }

    private static void writeField(OutputStream out, String boundary, String name, String value) throws IOException {
        String head = "--" + boundary + "\r\n"
                + "Content-Disposition: form-data; name=\"" + name + "\"\r\n\r\n"
                + value + "\r\n";
        out.write(head.getBytes("UTF-8"));
    }

    private static void writeFile(OutputStream out, String boundary, String name, String filename,
                                  String type, byte[] bytes) throws IOException {
        String head = "--" + boundary + "\r\n"
                + "Content-Disposition: form-data; name=\"" + name + "\"; filename=\"" + filename + "\"\r\n"
                + "Content-Type: " + type + "\r\n\r\n";
        out.write(head.getBytes("UTF-8"));
        out.write(bytes);
        out.write("\r\n".getBytes("UTF-8"));
    }

    private static String readAll(InputStream in) throws IOException {
        ByteArrayOutputStream buffer = new ByteArrayOutputStream();
        byte[] chunk = new byte[8192];
        int read;
        while ((read = in.read(chunk)) != -1) {
            buffer.write(chunk, 0, read);
        }
        in.close();
        return new String(buffer.toByteArray(), "UTF-8");
    }
}
