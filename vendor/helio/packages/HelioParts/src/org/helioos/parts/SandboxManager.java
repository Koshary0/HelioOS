package org.helioos.parts;

import android.content.ComponentName;
import android.content.Context;
import android.content.Intent;
import android.content.pm.IPackageDeleteObserver;
import android.content.pm.LauncherActivityInfo;
import android.content.pm.LauncherApps;
import android.content.pm.PackageInfo;
import android.content.pm.PackageManager;
import android.content.pm.UserInfo;
import android.os.UserHandle;
import android.os.UserManager;

import java.util.ArrayList;
import java.util.Collections;
import java.util.List;

public class SandboxManager {
    public static final String PROFILE_NAME = "HelioSandbox";
    private final Context mContext;
    private final UserManager mUserManager;
    private final PackageManager mPackageManager;

    public SandboxManager(Context context) {
        mContext = context;
        mUserManager = context.getSystemService(UserManager.class);
        mPackageManager = context.getPackageManager();
    }

    public int findSandboxUserId() {
        int saved = mContext.getSharedPreferences("sandbox", Context.MODE_PRIVATE)
                .getInt("user_id", -1);
        int fallback = -1;
        for (UserInfo info : mUserManager.getProfiles(UserHandle.myUserId())) {
            if (info.isManagedProfile()) {
                if (info.id == saved || PROFILE_NAME.equals(info.name)) {
                    return info.id;
                }
                fallback = info.id;
            }
        }
        return saved == -1 ? fallback : -1;
    }

    public boolean hasForeignProfile() {
        int saved = mContext.getSharedPreferences("sandbox", Context.MODE_PRIVATE)
                .getInt("user_id", -1);
        for (UserInfo info : mUserManager.getProfiles(UserHandle.myUserId())) {
            if (info.isManagedProfile() && info.id != saved
                    && !PROFILE_NAME.equals(info.name)) {
                return true;
            }
        }
        return false;
    }

    public Intent createProvisioningIntent() {
        Intent intent = new Intent(
                android.app.admin.DevicePolicyManager.ACTION_PROVISION_MANAGED_PROFILE);
        intent.putExtra(
                android.app.admin.DevicePolicyManager.EXTRA_PROVISIONING_DEVICE_ADMIN_COMPONENT_NAME,
                new ComponentName(mContext, SandboxAdminReceiver.class));
        intent.putExtra(
                android.app.admin.DevicePolicyManager.EXTRA_PROVISIONING_PROFILE_NAME,
                PROFILE_NAME);
        return intent;
    }

    public void adoptCreatedProfile() {
        for (UserInfo info : mUserManager.getProfiles(UserHandle.myUserId())) {
            if (info.isManagedProfile() && PROFILE_NAME.equals(info.name)) {
                mContext.getSharedPreferences("sandbox", Context.MODE_PRIVATE)
                        .edit().putInt("user_id", info.id).apply();
            }
        }
    }

    public List<String> sandboxPackages(int userId) {
        List<String> packages = new ArrayList<>();
        for (PackageInfo info : mPackageManager.getInstalledPackagesAsUser(0, userId)) {
            if ((info.applicationInfo.flags & android.content.pm.ApplicationInfo.FLAG_SYSTEM) == 0
                    || (info.applicationInfo.flags
                            & android.content.pm.ApplicationInfo.FLAG_UPDATED_SYSTEM_APP) != 0) {
                packages.add(info.packageName);
            }
        }
        Collections.sort(packages);
        return packages;
    }

    public List<String> mainPackages() {
        List<String> packages = new ArrayList<>();
        for (PackageInfo info : mPackageManager.getInstalledPackages(0)) {
            packages.add(info.packageName);
        }
        Collections.sort(packages);
        return packages;
    }

    public boolean cloneApp(String pkg, int userId) {
        return mPackageManager.installExistingPackageAsUser(pkg, userId)
                == PackageManager.INSTALL_SUCCEEDED;
    }

    public void removeApp(String pkg, int userId) {
        mPackageManager.deletePackageAsUser(pkg, new IPackageDeleteObserver.Stub() {
            @Override
            public void onPackageDeleted(String packageName, int returnCode) {
            }
        }, 0, userId);
    }

    public boolean launchApp(String pkg, int userId) {
        LauncherApps launcherApps = mContext.getSystemService(LauncherApps.class);
        UserHandle handle = UserHandle.of(userId);
        List<LauncherActivityInfo> activities = launcherApps.getActivityList(pkg, handle);
        if (activities.isEmpty()) {
            return false;
        }
        launcherApps.startMainActivity(activities.get(0).getComponentName(), handle, null, null);
        return true;
    }

    public boolean removeSandbox(int userId) {
        boolean removed = mUserManager.removeUser(userId);
        if (removed) {
            mContext.getSharedPreferences("sandbox", Context.MODE_PRIVATE)
                    .edit().remove("user_id").apply();
        }
        return removed;
    }

    public String label(String pkg) {
        try {
            return mPackageManager.getApplicationLabel(
                    mPackageManager.getApplicationInfo(pkg, 0)).toString();
        } catch (PackageManager.NameNotFoundException e) {
            return pkg;
        }
    }
}
