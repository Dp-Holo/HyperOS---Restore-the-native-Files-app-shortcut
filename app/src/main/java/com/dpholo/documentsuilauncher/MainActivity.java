package com.dpholo.documentsuilauncher;

import android.app.Activity;
import android.content.ComponentName;
import android.content.Intent;
import android.content.pm.ActivityInfo;
import android.content.pm.ApplicationInfo;
import android.content.pm.PackageManager;
import android.content.pm.ShortcutInfo;
import android.content.pm.ShortcutManager;
import android.graphics.Bitmap;
import android.graphics.Canvas;
import android.graphics.Color;
import android.graphics.Typeface;
import android.graphics.drawable.Drawable;
import android.graphics.drawable.GradientDrawable;
import android.graphics.drawable.Icon;
import android.os.Build;
import android.os.Bundle;
import android.util.TypedValue;
import android.view.Gravity;
import android.view.View;
import android.view.ViewGroup;
import android.view.Window;
import android.widget.Button;
import android.widget.ImageView;
import android.widget.LinearLayout;
import android.widget.ScrollView;
import android.widget.TextView;
import android.widget.Toast;

import java.util.List;

public final class MainActivity extends Activity {
    private static final String TARGET_PACKAGE = "com.google.android.documentsui";
    private static final String TARGET_ACTIVITY = "com.android.documentsui.LauncherActivity";
    private static final String SHORTCUT_ID = "native_files_launcher_v1";

    private static final int COLOR_BACKGROUND = Color.rgb(246, 247, 251);
    private static final int COLOR_SURFACE = Color.WHITE;
    private static final int COLOR_TEXT = Color.rgb(17, 24, 39);
    private static final int COLOR_SECONDARY = Color.rgb(75, 85, 99);
    private static final int COLOR_MUTED = Color.rgb(107, 114, 128);
    private static final int COLOR_ACCENT = Color.rgb(37, 99, 235);
    private static final int COLOR_STATUS_BACKGROUND = Color.rgb(234, 242, 255);

    private TextView statusText;
    private Button pinButton;

    private boolean targetAvailable;
    private CharSequence targetLabel;
    private Drawable targetIcon;

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        configureWindow();
        targetAvailable = resolveTarget();
        setContentView(buildContent());
    }

    @Override
    protected void onResume() {
        super.onResume();
        if (statusText != null) {
            updatePinState();
        }
    }

    private void configureWindow() {
        Window window = getWindow();
        window.setStatusBarColor(COLOR_BACKGROUND);
        window.setNavigationBarColor(COLOR_BACKGROUND);

        int flags = View.SYSTEM_UI_FLAG_LIGHT_STATUS_BAR;
        if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.O) {
            flags |= View.SYSTEM_UI_FLAG_LIGHT_NAVIGATION_BAR;
        }
        window.getDecorView().setSystemUiVisibility(flags);
    }

    private boolean resolveTarget() {
        PackageManager packageManager = getPackageManager();
        ComponentName component = new ComponentName(TARGET_PACKAGE, TARGET_ACTIVITY);
        try {
            ActivityInfo activityInfo = packageManager.getActivityInfo(component, 0);
            if (!activityInfo.enabled || !activityInfo.exported) {
                targetLabel = "原生文件";
                return false;
            }

            ApplicationInfo applicationInfo = packageManager.getApplicationInfo(TARGET_PACKAGE, 0);
            targetLabel = packageManager.getApplicationLabel(applicationInfo);
            targetIcon = packageManager.getApplicationIcon(applicationInfo);
            return true;
        } catch (PackageManager.NameNotFoundException exception) {
            targetLabel = "原生文件";
            targetIcon = null;
            return false;
        }
    }

    private View buildContent() {
        ScrollView scrollView = new ScrollView(this);
        scrollView.setFillViewport(true);
        scrollView.setBackgroundColor(COLOR_BACKGROUND);

        LinearLayout root = new LinearLayout(this);
        root.setOrientation(LinearLayout.VERTICAL);
        root.setPadding(dp(24), dp(28), dp(24), dp(32));
        scrollView.addView(root, new ScrollView.LayoutParams(
                ViewGroup.LayoutParams.MATCH_PARENT, ViewGroup.LayoutParams.WRAP_CONTENT));

        TextView eyebrow = textView("ANDROID 固定快捷方式", 12, COLOR_ACCENT, Typeface.BOLD);
        eyebrow.setLetterSpacing(0.08f);
        eyebrow.setPadding(dp(10), dp(5), dp(10), dp(5));
        eyebrow.setBackground(rounded(COLOR_STATUS_BACKGROUND, dp(20), 0, 0));
        root.addView(eyebrow, wrapParams(0, 0, 0, 14));

        TextView title = textView("文件快捷方式", 28, COLOR_TEXT, Typeface.BOLD);
        root.addView(title, matchParams(0, 0, 0, 8));

        TextView subtitle = textView("为系统原生「文件」创建一个可直接启动的桌面入口。", 15, COLOR_SECONDARY, Typeface.NORMAL);
        subtitle.setLineSpacing(dp(3), 1f);
        root.addView(subtitle, matchParams(0, 0, 0, 22));

        root.addView(buildTargetCard(), matchParams(0, 0, 0, 16));
        root.addView(buildStatusCard(), matchParams(0, 0, 0, 20));

        pinButton = new Button(this);
        pinButton.setAllCaps(false);
        pinButton.setText("创建桌面快捷方式");
        pinButton.setTextSize(TypedValue.COMPLEX_UNIT_SP, 16);
        pinButton.setTypeface(Typeface.DEFAULT, Typeface.BOLD);
        pinButton.setTextColor(Color.WHITE);
        pinButton.setGravity(Gravity.CENTER);
        pinButton.setPadding(dp(16), dp(15), dp(16), dp(15));
        pinButton.setMinHeight(0);
        pinButton.setMinimumHeight(0);
        pinButton.setMinWidth(0);
        pinButton.setMinimumWidth(0);
        pinButton.setStateListAnimator(null);
        pinButton.setBackground(rounded(COLOR_ACCENT, dp(16), 0, 0));
        pinButton.setOnClickListener(new View.OnClickListener() {
            @Override
            public void onClick(View view) {
                requestShortcutPin();
            }
        });
        root.addView(pinButton, matchParams(0, 0, 0, 12));

        Button openButton = new Button(this);
        openButton.setAllCaps(false);
        openButton.setText("先打开原生文件");
        openButton.setTextSize(TypedValue.COMPLEX_UNIT_SP, 15);
        openButton.setTypeface(Typeface.DEFAULT, Typeface.BOLD);
        openButton.setTextColor(COLOR_ACCENT);
        openButton.setGravity(Gravity.CENTER);
        openButton.setPadding(dp(16), dp(13), dp(16), dp(13));
        openButton.setMinHeight(0);
        openButton.setMinimumHeight(0);
        openButton.setMinWidth(0);
        openButton.setMinimumWidth(0);
        openButton.setStateListAnimator(null);
        openButton.setBackground(rounded(Color.TRANSPARENT, dp(16), dp(1), Color.rgb(147, 180, 245)));
        openButton.setOnClickListener(new View.OnClickListener() {
            @Override
            public void onClick(View view) {
                openNativeFiles();
            }
        });
        root.addView(openButton, matchParams(0, 0, 0, 24));

        TextView footer = textView(
                "不申请任何权限。添加操作由 Android 交给当前桌面确认，快捷方式也由当前桌面保存。\n\n"
                        + "这是固定快捷方式，不会让原应用重新出现在应用抽屉中；卸载本应用可能使该快捷方式失效。",
                13, COLOR_MUTED, Typeface.NORMAL);
        footer.setLineSpacing(dp(3), 1f);
        root.addView(footer, matchParams(0, 0, 0, 0));

        return scrollView;
    }

    private View buildTargetCard() {
        LinearLayout card = new LinearLayout(this);
        card.setOrientation(LinearLayout.HORIZONTAL);
        card.setGravity(Gravity.CENTER_VERTICAL);
        card.setPadding(dp(18), dp(18), dp(18), dp(18));
        card.setBackground(rounded(COLOR_SURFACE, dp(20), 0, 0));
        card.setElevation(dp(1));

        ImageView iconView = new ImageView(this);
        iconView.setScaleType(ImageView.ScaleType.FIT_CENTER);
        if (targetIcon != null) {
            iconView.setImageDrawable(targetIcon);
        } else {
            iconView.setImageResource(R.mipmap.ic_launcher);
        }
        LinearLayout.LayoutParams iconParams = new LinearLayout.LayoutParams(dp(58), dp(58));
        iconParams.rightMargin = dp(15);
        card.addView(iconView, iconParams);

        LinearLayout textColumn = new LinearLayout(this);
        textColumn.setOrientation(LinearLayout.VERTICAL);

        String label = targetLabel != null ? targetLabel.toString() : "原生文件";
        TextView targetTitle = textView(label, 19, COLOR_TEXT, Typeface.BOLD);
        textColumn.addView(targetTitle, matchWidthWrap(0));

        TextView packageText = textView(TARGET_PACKAGE, 12, COLOR_SECONDARY, Typeface.NORMAL);
        packageText.setTypeface(Typeface.MONOSPACE);
        packageText.setPadding(0, dp(4), 0, 0);
        textColumn.addView(packageText, matchWidthWrap(0));

        TextView activityText = textView(TARGET_ACTIVITY, 12, COLOR_MUTED, Typeface.NORMAL);
        activityText.setTypeface(Typeface.MONOSPACE);
        activityText.setPadding(0, dp(2), 0, 0);
        textColumn.addView(activityText, matchWidthWrap(0));

        card.addView(textColumn, new LinearLayout.LayoutParams(0, ViewGroup.LayoutParams.WRAP_CONTENT, 1f));
        return card;
    }

    private View buildStatusCard() {
        statusText = textView("正在检查快捷方式状态…", 14, Color.rgb(30, 64, 175), Typeface.NORMAL);
        statusText.setLineSpacing(dp(3), 1f);
        statusText.setPadding(dp(16), dp(14), dp(16), dp(14));
        statusText.setBackground(rounded(COLOR_STATUS_BACKGROUND, dp(16), 0, 0));
        return statusText;
    }

    private void requestShortcutPin() {
        if (!targetAvailable) {
            setStatus("没有找到系统原生「文件」或其桌面启动组件，无法创建快捷方式。");
            return;
        }

        ShortcutManager shortcutManager = getSystemService(ShortcutManager.class);
        if (shortcutManager == null || !shortcutManager.isRequestPinShortcutSupported()) {
            setStatus("当前桌面不支持 Android 固定快捷方式，因此本应用无法替它添加图标。");
            return;
        }

        try {
            ShortcutInfo shortcut = buildShortcut();
            boolean requested = shortcutManager.requestPinShortcut(shortcut, null);
            if (requested) {
                setStatus("已向小米桌面发送添加请求。若桌面弹出确认提示，请允许添加，然后返回桌面查看「文件」图标。");
            } else {
                setStatus("桌面拒绝了添加请求，没有创建快捷方式。");
            }
        } catch (RuntimeException exception) {
            setStatus("请求失败：" + exception.getClass().getSimpleName()
                    + (exception.getMessage() == null ? "" : "（" + exception.getMessage() + "）"));
        }
    }

    private ShortcutInfo buildShortcut() {
        Intent launchIntent = new Intent(Intent.ACTION_MAIN);
        launchIntent.setComponent(new ComponentName(TARGET_PACKAGE, TARGET_ACTIVITY));
        launchIntent.addCategory(Intent.CATEGORY_LAUNCHER);
        launchIntent.addFlags(Intent.FLAG_ACTIVITY_NEW_TASK | Intent.FLAG_ACTIVITY_CLEAR_TOP);

        String label = targetLabel != null && targetLabel.length() > 0
                ? targetLabel.toString() : "文件";

        ShortcutInfo.Builder builder = new ShortcutInfo.Builder(this, SHORTCUT_ID)
                .setShortLabel(label)
                .setLongLabel("打开原生文件")
                .setIntent(launchIntent);

        if (targetIcon != null) {
            builder.setIcon(Icon.createWithBitmap(drawableToBitmap(targetIcon, dp(96))));
        }
        return builder.build();
    }

    private void updatePinState() {
        if (!targetAvailable) {
            setStatus("没有找到系统原生「文件」或其桌面启动组件。请确认该应用仍已安装且未被停用。");
            setPinEnabled(false);
            return;
        }

        ShortcutManager shortcutManager = getSystemService(ShortcutManager.class);
        if (shortcutManager == null || !shortcutManager.isRequestPinShortcutSupported()) {
            setStatus("当前桌面不支持 Android 固定快捷方式，因此本应用无法替它添加图标。");
            setPinEnabled(false);
            return;
        }

        try {
            if (isPinned(shortcutManager)) {
                setStatus("快捷方式已在桌面。返回桌面点击「文件」，即可直接打开原生文件。");
                pinButton.setText("快捷方式已创建");
                setPinEnabled(false);
            } else {
                setStatus("尚未创建。点击下方按钮，然后在小米桌面的确认提示中允许添加。");
                pinButton.setText("创建桌面快捷方式");
                setPinEnabled(true);
            }
        } catch (RuntimeException exception) {
            setStatus("无法读取快捷方式状态：" + exception.getClass().getSimpleName());
            setPinEnabled(true);
        }
    }

    private boolean isPinned(ShortcutManager shortcutManager) {
        List<ShortcutInfo> pinned = shortcutManager.getPinnedShortcuts();
        for (ShortcutInfo shortcut : pinned) {
            if (SHORTCUT_ID.equals(shortcut.getId())) {
                return true;
            }
        }
        return false;
    }

    private void setPinEnabled(boolean enabled) {
        if (pinButton == null) {
            return;
        }
        pinButton.setEnabled(enabled);
        pinButton.setAlpha(enabled ? 1f : 0.45f);
    }

    private void openNativeFiles() {
        if (!targetAvailable) {
            Toast.makeText(this, "没有找到系统原生文件应用。", Toast.LENGTH_SHORT).show();
            return;
        }

        Intent intent = new Intent(Intent.ACTION_MAIN);
        intent.setComponent(new ComponentName(TARGET_PACKAGE, TARGET_ACTIVITY));
        intent.addCategory(Intent.CATEGORY_LAUNCHER);
        try {
            startActivity(intent);
        } catch (RuntimeException exception) {
            Toast.makeText(this, "无法启动原生文件：" + exception.getClass().getSimpleName(),
                    Toast.LENGTH_SHORT).show();
        }
    }

    private void setStatus(String message) {
        if (statusText != null) {
            statusText.setText(message);
        }
    }

    private Bitmap drawableToBitmap(Drawable drawable, int size) {
        Bitmap bitmap = Bitmap.createBitmap(size, size, Bitmap.Config.ARGB_8888);
        Canvas canvas = new Canvas(bitmap);
        drawable.setBounds(0, 0, size, size);
        drawable.draw(canvas);
        return bitmap;
    }

    private TextView textView(String text, int sizeSp, int color, int style) {
        TextView view = new TextView(this);
        view.setText(text);
        view.setTextSize(TypedValue.COMPLEX_UNIT_SP, sizeSp);
        view.setTextColor(color);
        view.setTypeface(Typeface.DEFAULT, style);
        view.setLineSpacing(dp(2), 1f);
        return view;
    }

    private GradientDrawable rounded(int color, int radius, int strokeWidth, int strokeColor) {
        GradientDrawable drawable = new GradientDrawable();
        drawable.setShape(GradientDrawable.RECTANGLE);
        drawable.setColor(color);
        drawable.setCornerRadius(radius);
        if (strokeWidth > 0) {
            drawable.setStroke(strokeWidth, strokeColor);
        }
        return drawable;
    }

    private LinearLayout.LayoutParams matchParams(int left, int top, int right, int bottom) {
        LinearLayout.LayoutParams params = new LinearLayout.LayoutParams(
                ViewGroup.LayoutParams.MATCH_PARENT, ViewGroup.LayoutParams.WRAP_CONTENT);
        params.setMargins(left, top, right, bottom);
        return params;
    }

    private LinearLayout.LayoutParams matchWidthWrap(int top) {
        LinearLayout.LayoutParams params = new LinearLayout.LayoutParams(
                ViewGroup.LayoutParams.MATCH_PARENT, ViewGroup.LayoutParams.WRAP_CONTENT);
        params.topMargin = top;
        return params;
    }

    private LinearLayout.LayoutParams wrapParams(int left, int top, int right, int bottom) {
        LinearLayout.LayoutParams params = new LinearLayout.LayoutParams(
                ViewGroup.LayoutParams.WRAP_CONTENT, ViewGroup.LayoutParams.WRAP_CONTENT);
        params.setMargins(left, top, right, bottom);
        return params;
    }

    private int dp(int value) {
        return Math.round(value * getResources().getDisplayMetrics().density);
    }
}
