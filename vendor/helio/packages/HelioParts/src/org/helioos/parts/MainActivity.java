package org.helioos.parts;

import android.app.Activity;
import android.content.ActivityNotFoundException;
import android.content.Intent;
import android.os.Bundle;
import android.os.SystemProperties;
import android.preference.Preference;
import android.preference.PreferenceFragment;
import android.preference.PreferenceScreen;
import android.widget.Toast;

public class MainActivity extends Activity {
    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        getFragmentManager().beginTransaction()
                .replace(android.R.id.content, new PartsFragment())
                .commit();
    }

    public static class PartsFragment extends PreferenceFragment {
        @Override
        public void onCreate(Bundle savedInstanceState) {
            super.onCreate(savedInstanceState);
            addPreferencesFromResource(R.xml.personalize);
            setSummary("version", SystemProperties.get("ro.helio.version.display", ""));
            setSummary("device", SystemProperties.get("ro.product.device", ""));
            setSummary("build_type", SystemProperties.get("ro.helio.buildtype", ""));
            setSummary("android_version",
                    SystemProperties.get("ro.helio.android.version", ""));
        }

        @Override
        public boolean onPreferenceTreeClick(PreferenceScreen screen, Preference preference) {
            String key = preference.getKey();
            if (key == null) {
                return super.onPreferenceTreeClick(screen, preference);
            }
            switch (key) {
                case "lockscreen":
                    return launch(new Intent("android.settings.SECURITY_SETTINGS")
                            .setPackage("com.android.settings"));
                case "ui_features":
                    return launch(lineageParts("org.lineageos.lineageparts.STATUS_BAR_SETTINGS"));
                case "sound":
                    return launch(new Intent("android.settings.SOUND_SETTINGS")
                            .setPackage("com.android.settings"));
                case "gestures":
                    return launch(lineageParts(
                            "org.lineageos.lineageparts.TOUCHSCREEN_GESTURE_SETTINGS"));
                case "buttons":
                    return launch(lineageParts("org.lineageos.lineageparts.BUTTON_SETTINGS"));
                case "routines":
                    return launch(lineageParts("org.lineageos.lineageparts.PROFILES_SETTINGS"));
                case "performance":
                    return launch(lineageParts(
                            "org.lineageos.lineageparts.CHARGING_CONTROL_SETTINGS"));
                case "battery":
                    return launch(new Intent(Intent.ACTION_POWER_USAGE_SUMMARY)
                            .setPackage("com.android.settings"));
                case "multitasking":
                    return launch(new Intent(Intent.ACTION_MAIN)
                            .setClassName("com.android.launcher3",
                                    "com.android.launcher3.settings.SettingsActivity"));
                case "display_engine":
                    return launch(lineageParts("org.lineageos.lineageparts.LIVEDISPLAY_SETTINGS"));
                case "diagnostics":
                    return launch(new Intent("android.settings.DEVICE_INFO_SETTINGS")
                            .setPackage("com.android.settings"));
                case "trust":
                    return launch(lineageParts("org.lineageos.lineageparts.TRUST_INTERFACE"));
                default:
                    return super.onPreferenceTreeClick(screen, preference);
            }
        }

        private Intent lineageParts(String action) {
            return new Intent(action).setPackage("org.lineageos.lineageparts");
        }

        private boolean launch(Intent intent) {
            try {
                startActivity(intent);
            } catch (ActivityNotFoundException e) {
                Toast.makeText(getActivity(), R.string.not_available, Toast.LENGTH_SHORT).show();
            }
            return true;
        }

        private void setSummary(String key, String value) {
            Preference preference = findPreference(key);
            if (preference != null) {
                preference.setSummary(value);
            }
        }
    }
}
