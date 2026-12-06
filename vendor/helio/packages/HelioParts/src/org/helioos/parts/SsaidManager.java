package org.helioos.parts;

import android.content.Context;
import android.content.pm.PackageInfo;
import android.util.Xml;

import com.android.internal.util.BinaryXmlPullParser;
import com.android.internal.util.BinaryXmlSerializer;

import org.json.JSONObject;
import org.xmlpull.v1.XmlPullParser;
import org.xmlpull.v1.XmlSerializer;

import java.io.ByteArrayInputStream;
import java.io.ByteArrayOutputStream;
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

    private byte[] readBytes(File file) throws Exception {
        FileInputStream in = new FileInputStream(file);
        try {
            ByteArrayOutputStream out = new ByteArrayOutputStream();
            byte[] buffer = new byte[8192];
            int read;
            while ((read = in.read(buffer)) != -1) {
                out.write(buffer, 0, read);
            }
            return out.toByteArray();
        } finally {
            in.close();
        }
    }

    private void writeBytes(File file, byte[] data) throws Exception {
        FileOutputStream out = new FileOutputStream(file, false);
        try {
            out.write(data);
            out.getFD().sync();
        } finally {
            out.close();
        }
    }

    private boolean isAbx(byte[] data) {
        return data.length > 4 && data[0] == 'A' && data[1] == 'B' && data[2] == 'X'
                && data[3] == 0;
    }

    private XmlPullParser newParser(byte[] data) throws Exception {
        XmlPullParser parser;
        InputStream in = new ByteArrayInputStream(data);
        if (isAbx(data)) {
            parser = new BinaryXmlPullParser();
            parser.setInput(in, null);
        } else {
            parser = Xml.newPullParser();
            parser.setInput(in, StandardCharsets.UTF_8.name());
        }
        return parser;
    }

    public Map<String, String> loadIds() throws Exception {
        Map<String, String> ids = new LinkedHashMap<>();
        XmlPullParser parser = newParser(readBytes(SSAID_FILE));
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
        byte[] data = readBytes(SSAID_FILE);
        byte[] result;
        if (isAbx(data)) {
            result = rewriteAbx(data, updates);
        } else {
            String text = new String(data, StandardCharsets.UTF_8);
            for (Map.Entry<String, String> entry : updates.entrySet()) {
                text = replaceValue(text, entry.getKey(), entry.getValue());
            }
            result = text.getBytes(StandardCharsets.UTF_8);
        }
        writeBytes(SSAID_FILE, result);
    }

    private byte[] rewriteAbx(byte[] data, Map<String, String> updates) throws Exception {
        XmlPullParser parser = newParser(data);
        ByteArrayOutputStream out = new ByteArrayOutputStream();
        XmlSerializer serializer = new BinaryXmlSerializer();
        serializer.setOutput(out, StandardCharsets.UTF_8.name());
        int event = parser.getEventType();
        while (event != XmlPullParser.END_DOCUMENT) {
            switch (event) {
                case XmlPullParser.START_DOCUMENT:
                    serializer.startDocument(StandardCharsets.UTF_8.name(), Boolean.TRUE);
                    break;
                case XmlPullParser.START_TAG: {
                    serializer.startTag(parser.getNamespace(), parser.getName());
                    String pkg = parser.getAttributeValue(null, "package");
                    String replacement = pkg == null ? null : updates.get(pkg);
                    for (int i = 0; i < parser.getAttributeCount(); i++) {
                        String attrName = parser.getAttributeName(i);
                        String attrValue = parser.getAttributeValue(i);
                        if (replacement != null && "value".equals(attrName)
                                && "setting".equals(parser.getName())) {
                            attrValue = replacement;
                        }
                        serializer.attribute(parser.getAttributeNamespace(i), attrName, attrValue);
                    }
                    break;
                }
                case XmlPullParser.END_TAG:
                    serializer.endTag(parser.getNamespace(), parser.getName());
                    break;
                case XmlPullParser.TEXT:
                    serializer.text(parser.getText());
                    break;
                default:
                    break;
            }
            event = parser.next();
        }
        serializer.endDocument();
        serializer.flush();
        return out.toByteArray();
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

    private File originalFile() {
        return new File(mContext.getFilesDir(), "ssaid_original.xml");
    }

    private void backupOriginal() throws Exception {
        File backup = originalFile();
        if (backup.exists()) {
            return;
        }
        writeBytes(backup, readBytes(SSAID_FILE));
    }

    public boolean hasOriginal() {
        return originalFile().exists();
    }

    public void restoreOriginal() throws Exception {
        writeBytes(SSAID_FILE, readBytes(originalFile()));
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
        writeBytes(new File(profilesDir(), name + ".json"),
                json.toString().getBytes(StandardCharsets.UTF_8));
    }

    public void applyProfile(String name) throws Exception {
        File file = new File(profilesDir(), name + ".json");
        JSONObject json = new JSONObject(
                new String(readBytes(file), StandardCharsets.UTF_8));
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
