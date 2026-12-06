package org.helioos.parts;

import android.content.Context;
import android.content.pm.PackageInfo;
import android.util.Xml;

import org.json.JSONObject;
import org.xmlpull.v1.XmlPullParser;

import java.io.File;
import java.io.FileInputStream;
import java.io.FileOutputStream;
import java.io.InputStream;
import java.nio.charset.StandardCharsets;
import java.security.SecureRandom;
import java.util.ArrayList;
import java.util.Collections;
import java.util.LinkedHashMap;
import java.util.List;
import java.util.Map;
import java.util.regex.Matcher;
import java.util.regex.Pattern;

public class SsaidManager {
    private static final File SSAID_FILE = new File("/data/system/users/0/settings_ssaid.xml");
    private final Context mContext;

    public SsaidManager(Context context) {
        mContext = context;
    }

    public boolean isAccessible() {
        return SSAID_FILE.canRead() && SSAID_FILE.canWrite();
    }

    public static String randomId() {
        byte[] bytes = new byte[8];
        new SecureRandom().nextBytes(bytes);
        StringBuilder builder = new StringBuilder();
        for (byte b : bytes) {
            builder.append(String.format("%02x", b & 0xff));
        }
        return builder.toString();
    }

    public Map<String, String> loadIds() throws Exception {
        Map<String, String> ids = new LinkedHashMap<>();
        InputStream in = new FileInputStream(SSAID_FILE);
        try {
            XmlPullParser parser = Xml.newPullParser();
            parser.setInput(in, StandardCharsets.UTF_8.name());
            int event;
            while ((event = parser.next()) != XmlPullParser.END_DOCUMENT) {
                if (event == XmlPullParser.START_TAG && "setting".equals(parser.getName())) {
                    String pkg = parser.getAttributeValue(null, "package");
                    String value = parser.getAttributeValue(null, "value");
                    if (pkg != null && value != null) {
                        ids.put(pkg, value);
                    }
                }
            }
        } finally {
            in.close();
        }
        return ids;
    }

    public List<String> installedPackages() {
        List<String> packages = new ArrayList<>();
        for (PackageInfo info : mContext.getPackageManager().getInstalledPackages(0)) {
            packages.add(info.packageName);
        }
        Collections.sort(packages);
        return packages;
    }

    public void setId(String pkg, String value) throws Exception {
        Map<String, String> update = new LinkedHashMap<>();
        update.put(pkg, value);
        applyIds(update);
    }

    public void applyIds(Map<String, String> updates) throws Exception {
        backupOriginal();
        String text = readRaw();
        for (Map.Entry<String, String> entry : updates.entrySet()) {
            text = replaceValue(text, entry.getKey(), entry.getValue());
        }
        writeRaw(text);
    }

    private String replaceValue(String text, String pkg, String value) {
        Pattern tagPattern = Pattern.compile(
                "<setting\\b[^>]*\\bpackage=\"" + Pattern.quote(pkg) + "\"[^>]*>");
        Matcher matcher = tagPattern.matcher(text);
        if (!matcher.find()) {
            return text;
        }
        String tag = matcher.group();
        String newTag = tag.replaceAll("value=\"[^\"]*\"", "value=\"" + value + "\"");
        return text.substring(0, matcher.start()) + newTag + text.substring(matcher.end());
    }

    private String readRaw() throws Exception {
        FileInputStream in = new FileInputStream(SSAID_FILE);
        try {
            byte[] data = new byte[(int) SSAID_FILE.length()];
            int read = in.read(data);
            return new String(data, 0, read, StandardCharsets.UTF_8);
        } finally {
            in.close();
        }
    }

    private void writeRaw(String text) throws Exception {
        FileOutputStream out = new FileOutputStream(SSAID_FILE, false);
        try {
            out.write(text.getBytes(StandardCharsets.UTF_8));
            out.getFD().sync();
        } finally {
            out.close();
        }
    }

    private File originalFile() {
        return new File(mContext.getFilesDir(), "ssaid_original.xml");
    }

    private void backupOriginal() throws Exception {
        File backup = originalFile();
        if (backup.exists()) {
            return;
        }
        String text = readRaw();
        FileOutputStream out = new FileOutputStream(backup);
        try {
            out.write(text.getBytes(StandardCharsets.UTF_8));
        } finally {
            out.close();
        }
    }

    public boolean hasOriginal() {
        return originalFile().exists();
    }

    public void restoreOriginal() throws Exception {
        File backup = originalFile();
        FileInputStream in = new FileInputStream(backup);
        String text;
        try {
            byte[] data = new byte[(int) backup.length()];
            int read = in.read(data);
            text = new String(data, 0, read, StandardCharsets.UTF_8);
        } finally {
            in.close();
        }
        writeRaw(text);
    }

    private File profilesDir() {
        File dir = new File(mContext.getFilesDir(), "profiles");
        dir.mkdirs();
        return dir;
    }

    public List<String> listProfiles() {
        List<String> names = new ArrayList<>();
        File[] files = profilesDir().listFiles();
        if (files != null) {
            for (File file : files) {
                String name = file.getName();
                if (name.endsWith(".json")) {
                    names.add(name.substring(0, name.length() - 5));
                }
            }
        }
        Collections.sort(names);
        return names;
    }

    public void saveProfile(String name) throws Exception {
        JSONObject json = new JSONObject();
        for (Map.Entry<String, String> entry : loadIds().entrySet()) {
            json.put(entry.getKey(), entry.getValue());
        }
        FileOutputStream out = new FileOutputStream(new File(profilesDir(), name + ".json"));
        try {
            out.write(json.toString().getBytes(StandardCharsets.UTF_8));
        } finally {
            out.close();
        }
    }

    public void applyProfile(String name) throws Exception {
        File file = new File(profilesDir(), name + ".json");
        FileInputStream in = new FileInputStream(file);
        String text;
        try {
            byte[] data = new byte[(int) file.length()];
            int read = in.read(data);
            text = new String(data, 0, read, StandardCharsets.UTF_8);
        } finally {
            in.close();
        }
        JSONObject json = new JSONObject(text);
        Map<String, String> updates = new LinkedHashMap<>();
        java.util.Iterator<String> keys = json.keys();
        while (keys.hasNext()) {
            String key = keys.next();
            updates.put(key, json.getString(key));
        }
        applyIds(updates);
    }

    public void deleteProfile(String name) {
        new File(profilesDir(), name + ".json").delete();
    }
}
