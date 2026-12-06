package org.helioos.parts;

import android.app.Activity;
import android.app.AlertDialog;
import android.content.ClipData;
import android.content.ClipboardManager;
import android.content.Context;
import android.content.pm.ApplicationInfo;
import android.os.Bundle;
import android.os.PowerManager;
import android.provider.Settings;
import android.text.InputType;
import android.view.View;
import android.widget.AdapterView;
import android.widget.ArrayAdapter;
import android.widget.Button;
import android.widget.EditText;
import android.widget.LinearLayout;
import android.widget.ListView;
import android.widget.TextView;
import android.widget.Toast;

import java.util.ArrayList;
import java.util.LinkedHashMap;
import java.util.List;
import java.util.Map;

public class DeviceIdActivity extends Activity {
    private SsaidManager mManager;
    private Map<String, String> mIds = new LinkedHashMap<>();
    private List<String> mPackages = new ArrayList<>();
    private ArrayAdapter<String> mAdapter;
    private TextView mOwnIdView;

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        mManager = new SsaidManager(this);

        LinearLayout root = new LinearLayout(this);
        root.setOrientation(LinearLayout.VERTICAL);
        int pad = (int) (16 * getResources().getDisplayMetrics().density);
        root.setPadding(pad, pad, pad, pad);

        TextView ownLabel = new TextView(this);
        ownLabel.setText(R.string.device_id_own_label);
        root.addView(ownLabel);

        mOwnIdView = new TextView(this);
        mOwnIdView.setTextIsSelectable(true);
        root.addView(mOwnIdView);

        LinearLayout buttons = new LinearLayout(this);
        buttons.setOrientation(LinearLayout.HORIZONTAL);
        buttons.addView(makeButton(R.string.device_id_randomize_all, v -> confirmRandomizeAll()));
        buttons.addView(makeButton(R.string.device_id_save_profile, v -> promptSaveProfile()));
        buttons.addView(makeButton(R.string.device_id_profiles, v -> showProfiles()));
        root.addView(buttons);

        LinearLayout buttons2 = new LinearLayout(this);
        buttons2.setOrientation(LinearLayout.HORIZONTAL);
        buttons2.addView(makeButton(R.string.device_id_restore_original, v -> confirmRestoreOriginal()));
        buttons2.addView(makeButton(R.string.device_id_reboot, v -> confirmReboot()));
        root.addView(buttons2);

        TextView note = new TextView(this);
        note.setText(R.string.device_id_note);
        root.addView(note);

        ListView list = new ListView(this);
        mAdapter = new ArrayAdapter<>(this, android.R.layout.simple_list_item_2,
                android.R.id.text1, new ArrayList<>());
        list.setAdapter(mAdapter);
        list.setOnItemClickListener(this::onAppClick);
        root.addView(list);

        setContentView(root);
        refresh();
    }

    private Button makeButton(int textRes, View.OnClickListener listener) {
        Button button = new Button(this);
        button.setText(textRes);
        button.setOnClickListener(listener);
        return button;
    }

    private String ownId() {
        String id = Settings.Secure.getString(getContentResolver(), Settings.Secure.ANDROID_ID);
        return id == null ? "" : id;
    }

    private void refresh() {
        mOwnIdView.setText(ownId());
        try {
            mIds = mManager.loadIds();
        } catch (Exception e) {
            mIds = new LinkedHashMap<>();
            toast(R.string.device_id_access_error);
        }
        mPackages = new ArrayList<>();
        for (String pkg : mManager.installedPackages()) {
            if (mIds.containsKey(pkg)) {
                mPackages.add(pkg);
            }
        }
        List<String> rows = new ArrayList<>();
        for (String pkg : mPackages) {
            rows.add(appLabel(pkg) + "\n" + mIds.get(pkg));
        }
        mAdapter.clear();
        mAdapter.addAll(rows);
        mAdapter.notifyDataSetChanged();
    }

    private String appLabel(String pkg) {
        try {
            ApplicationInfo info = getPackageManager().getApplicationInfo(pkg, 0);
            return getPackageManager().getApplicationLabel(info).toString();
        } catch (Exception e) {
            return pkg;
        }
    }

    private void onAppClick(AdapterView<?> parent, View view, int position, long id) {
        String pkg = mPackages.get(position);
        String current = mIds.get(pkg);
        String[] actions = {
                getString(R.string.device_id_action_randomize),
                getString(R.string.device_id_action_custom),
                getString(R.string.device_id_action_copy),
        };
        new AlertDialog.Builder(this)
                .setTitle(appLabel(pkg) + "\n" + current)
                .setItems(actions, (dialog, which) -> {
                    if (which == 0) {
                        applyOne(pkg, SsaidManager.randomId());
                    } else if (which == 1) {
                        promptCustomId(pkg, current);
                    } else {
                        copyText(current);
                    }
                })
                .show();
    }

    private void promptCustomId(String pkg, String current) {
        EditText input = new EditText(this);
        input.setInputType(InputType.TYPE_CLASS_TEXT);
        input.setText(current);
        new AlertDialog.Builder(this)
                .setTitle(appLabel(pkg))
                .setView(input)
                .setPositiveButton(android.R.string.ok, (dialog, which) -> {
                    String value = input.getText().toString().trim().toLowerCase();
                    if (value.matches("[0-9a-f]{16}")) {
                        applyOne(pkg, value);
                    } else {
                        toast(R.string.device_id_invalid);
                    }
                })
                .setNegativeButton(android.R.string.cancel, null)
                .show();
    }

    private void applyOne(String pkg, String value) {
        try {
            mManager.setId(pkg, value);
            toast(R.string.device_id_applied);
            refresh();
        } catch (Exception e) {
            toast(R.string.device_id_access_error);
        }
    }

    private void confirmRandomizeAll() {
        new AlertDialog.Builder(this)
                .setMessage(R.string.device_id_randomize_all_confirm)
                .setPositiveButton(android.R.string.ok, (dialog, which) -> {
                    try {
                        Map<String, String> updates = new LinkedHashMap<>();
                        for (String pkg : mIds.keySet()) {
                            updates.put(pkg, SsaidManager.randomId());
                        }
                        mManager.applyIds(updates);
                        Settings.Secure.putString(getContentResolver(),
                                Settings.Secure.ANDROID_ID, SsaidManager.randomId());
                        toast(R.string.device_id_applied);
                        refresh();
                    } catch (Exception e) {
                        toast(R.string.device_id_access_error);
                    }
                })
                .setNegativeButton(android.R.string.cancel, null)
                .show();
    }

    private void promptSaveProfile() {
        EditText input = new EditText(this);
        input.setInputType(InputType.TYPE_CLASS_TEXT);
        input.setHint(R.string.device_id_profile_name_hint);
        new AlertDialog.Builder(this)
                .setTitle(R.string.device_id_save_profile)
                .setView(input)
                .setPositiveButton(android.R.string.ok, (dialog, which) -> {
                    String name = input.getText().toString().trim();
                    if (name.isEmpty()) {
                        return;
                    }
                    try {
                        mManager.saveProfile(name);
                        toast(R.string.device_id_profile_saved);
                    } catch (Exception e) {
                        toast(R.string.device_id_access_error);
                    }
                })
                .setNegativeButton(android.R.string.cancel, null)
                .show();
    }

    private void showProfiles() {
        List<String> profiles = mManager.listProfiles();
        if (profiles.isEmpty()) {
            toast(R.string.device_id_no_profiles);
            return;
        }
        new AlertDialog.Builder(this)
                .setTitle(R.string.device_id_profiles)
                .setItems(profiles.toArray(new String[0]), (dialog, which) -> {
                    String name = profiles.get(which);
                    new AlertDialog.Builder(this)
                            .setTitle(name)
                            .setItems(new String[]{
                                    getString(R.string.device_id_profile_apply),
                                    getString(R.string.device_id_profile_delete),
                            }, (d2, w2) -> {
                                if (w2 == 0) {
                                    try {
                                        mManager.applyProfile(name);
                                        toast(R.string.device_id_applied);
                                        refresh();
                                    } catch (Exception e) {
                                        toast(R.string.device_id_access_error);
                                    }
                                } else {
                                    mManager.deleteProfile(name);
                                }
                            })
                            .show();
                })
                .show();
    }

    private void confirmRestoreOriginal() {
        if (!mManager.hasOriginal()) {
            toast(R.string.device_id_no_original);
            return;
        }
        new AlertDialog.Builder(this)
                .setMessage(R.string.device_id_restore_confirm)
                .setPositiveButton(android.R.string.ok, (dialog, which) -> {
                    try {
                        mManager.restoreOriginal();
                        toast(R.string.device_id_applied);
                        refresh();
                    } catch (Exception e) {
                        toast(R.string.device_id_access_error);
                    }
                })
                .setNegativeButton(android.R.string.cancel, null)
                .show();
    }

    private void confirmReboot() {
        new AlertDialog.Builder(this)
                .setMessage(R.string.device_id_reboot_confirm)
                .setPositiveButton(android.R.string.ok, (dialog, which) -> {
                    PowerManager pm = (PowerManager) getSystemService(Context.POWER_SERVICE);
                    if (pm != null) {
                        pm.reboot(null);
                    }
                })
                .setNegativeButton(android.R.string.cancel, null)
                .show();
    }

    private void copyText(String text) {
        ClipboardManager clipboard = (ClipboardManager) getSystemService(Context.CLIPBOARD_SERVICE);
        if (clipboard != null) {
            clipboard.setPrimaryClip(ClipData.newPlainText("id", text));
            toast(R.string.device_id_copied);
        }
    }

    private void toast(int res) {
        Toast.makeText(this, res, Toast.LENGTH_SHORT).show();
    }
}
