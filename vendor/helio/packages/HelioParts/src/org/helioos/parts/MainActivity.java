package org.helioos.parts;

import android.app.Activity;
import android.os.Bundle;
import android.os.SystemProperties;
import android.preference.Preference;
import android.preference.PreferenceFragment;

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

        private void setSummary(String key, String value) {
            Preference preference = findPreference(key);
            if (preference != null) {
                preference.setSummary(value);
            }
        }
    }
}
