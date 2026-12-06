package org.helioos.parts;

import android.app.Activity;
import android.app.AlertDialog;
import android.content.Intent;
import android.os.Bundle;
import android.view.Gravity;
import android.view.View;
import android.widget.Button;
import android.widget.LinearLayout;
import android.widget.ScrollView;
import android.widget.TextView;
import android.widget.Toast;

import java.util.List;

public class SandboxActivity extends Activity {
    private static final int REQUEST_PROVISION = 42;
    private SandboxManager mManager;
    private LinearLayout mRoot;
    private int mSandboxUserId = -1;

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        mManager = new SandboxManager(this);
        ScrollView scroll = new ScrollView(this);
        mRoot = new LinearLayout(this);
        mRoot.setOrientation(LinearLayout.VERTICAL);
        mRoot.setPadding(48, 48, 48, 48);
        scroll.addView(mRoot);
        setContentView(scroll);
        refresh();
    }

    @Override
    protected void onActivityResult(int requestCode, int resultCode, Intent data) {
        super.onActivityResult(requestCode, resultCode, data);
        if (requestCode == REQUEST_PROVISION && resultCode == RESULT_OK) {
            mManager.adoptCreatedProfile();
            toast(R.string.sandbox_created);
        }
        refresh();
    }

    private void refresh() {
        mRoot.removeAllViews();
        mSandboxUserId = mManager.findSandboxUserId();

        TextView intro = new TextView(this);
        intro.setText(R.string.sandbox_intro);
        intro.setPadding(0, 0, 0, 32);
        mRoot.addView(intro);

        if (mSandboxUserId == -1) {
            if (mManager.hasForeignProfile()) {
                TextView warning = new TextView(this);
                warning.setText(R.string.sandbox_foreign_profile);
                mRoot.addView(warning);
                return;
            }
            Button create = new Button(this);
            create.setText(R.string.sandbox_create);
            create.setOnClickListener(v -> {
                try {
                    startActivityForResult(mManager.createProvisioningIntent(),
                            REQUEST_PROVISION);
                } catch (Exception e) {
                    toast(R.string.sandbox_unavailable);
                }
            });
            mRoot.addView(create);
            return;
        }

        List<String> inSandbox = mManager.sandboxPackages(mSandboxUserId);
        addHeader(R.string.sandbox_in_title);
        if (inSandbox.isEmpty()) {
            addNote(R.string.sandbox_empty);
        }
        for (String pkg : inSandbox) {
            mRoot.addView(appRow(pkg, true));
        }

        addHeader(R.string.sandbox_add_title);
        for (String pkg : mManager.mainPackages()) {
            if (!inSandbox.contains(pkg) && !pkg.equals(getPackageName())) {
                mRoot.addView(appRow(pkg, false));
            }
        }

        Button remove = new Button(this);
        remove.setText(R.string.sandbox_remove);
        remove.setOnClickListener(v -> new AlertDialog.Builder(this)
                .setTitle(R.string.sandbox_remove)
                .setMessage(R.string.sandbox_remove_confirm)
                .setPositiveButton(android.R.string.ok, (d, w) -> {
                    if (mManager.removeSandbox(mSandboxUserId)) {
                        toast(R.string.sandbox_removed);
                    }
                    refresh();
                })
                .setNegativeButton(android.R.string.cancel, null)
                .show());
        LinearLayout.LayoutParams params = new LinearLayout.LayoutParams(
                LinearLayout.LayoutParams.MATCH_PARENT,
                LinearLayout.LayoutParams.WRAP_CONTENT);
        params.topMargin = 48;
        remove.setLayoutParams(params);
        mRoot.addView(remove);
    }

    private View appRow(String pkg, boolean inSandbox) {
        LinearLayout row = new LinearLayout(this);
        row.setOrientation(LinearLayout.HORIZONTAL);
        row.setGravity(Gravity.CENTER_VERTICAL);
        row.setPadding(0, 16, 0, 16);

        LinearLayout texts = new LinearLayout(this);
        texts.setOrientation(LinearLayout.VERTICAL);
        texts.setLayoutParams(new LinearLayout.LayoutParams(0,
                LinearLayout.LayoutParams.WRAP_CONTENT, 1f));
        TextView label = new TextView(this);
        label.setText(mManager.label(pkg));
        label.setTextSize(16);
        TextView name = new TextView(this);
        name.setText(pkg);
        name.setTextSize(12);
        texts.addView(label);
        texts.addView(name);
        row.addView(texts);

        Button action = new Button(this);
        if (inSandbox) {
            action.setText(R.string.sandbox_launch);
            action.setOnClickListener(v -> {
                if (!mManager.launchApp(pkg, mSandboxUserId)) {
                    toast(R.string.sandbox_no_launcher);
                }
            });
            Button remove = new Button(this);
            remove.setText(R.string.sandbox_remove_app);
            remove.setOnClickListener(v -> {
                mManager.removeApp(pkg, mSandboxUserId);
                toast(R.string.sandbox_app_removed);
                mRoot.postDelayed(this::refresh, 600);
            });
            row.addView(remove);
        } else {
            action.setText(R.string.sandbox_add);
            action.setOnClickListener(v -> {
                if (mManager.cloneApp(pkg, mSandboxUserId)) {
                    toast(R.string.sandbox_app_added);
                } else {
                    toast(R.string.sandbox_add_failed);
                }
                refresh();
            });
        }
        row.addView(action);
        return row;
    }

    private void addHeader(int resId) {
        TextView header = new TextView(this);
        header.setText(resId);
        header.setTextSize(18);
        header.setPadding(0, 40, 0, 8);
        mRoot.addView(header);
    }

    private void addNote(int resId) {
        TextView note = new TextView(this);
        note.setText(resId);
        mRoot.addView(note);
    }

    private void toast(int resId) {
        Toast.makeText(this, resId, Toast.LENGTH_SHORT).show();
    }
}
