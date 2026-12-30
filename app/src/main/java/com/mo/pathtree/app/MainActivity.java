package com.mo.pathtree.app;

import android.app.Activity;
import android.graphics.Typeface;
import android.os.Bundle;
import android.os.Build;
import android.view.View;
import android.view.Gravity;
import android.view.ViewGroup;
import android.widget.EditText;
import android.widget.FrameLayout;
import android.widget.ImageButton;
import android.widget.ImageView;
import android.widget.LinearLayout;
import android.widget.TextView;
import android.animation.ObjectAnimator;
import android.animation.ValueAnimator;
import android.view.animation.LinearInterpolator;
import android.content.pm.PackageManager;

import com.mo.pathtree.app.ui.FlowLayout;
import com.mo.pathtree.app.ui.CustomToggle;
import com.mo.pathtree.app.ui.ProgressDialogHelper;
import com.mo.pathtree.app.ui.CustomToast;
import com.mo.pathtree.app.ui.FolderBrowserDialog;
import com.mo.pathtree.app.ui.AddPatternDialog;
import com.mo.pathtree.app.ui.ButtonPressAnimator;
import com.mo.pathtree.app.ui.FontHelper;
import com.mo.pathtree.app.core.PathScanner;
import com.mo.pathtree.app.core.TreeGenerator;
import com.mo.pathtree.app.core.ClipboardHelper;
import com.mo.pathtree.app.core.FilterSettings;
import com.mo.pathtree.app.util.PermissionUtil;
import com.mo.pathtree.app.util.PrefHelper;
import com.mo.pathtree.app.ui.TreeListAdapter;
import com.mo.pathtree.app.model.TreeLineData;
import com.mo.pathtree.app.ui.BottomSheetDialog;
import com.mo.pathtree.app.ui.UpdateDialog;
import com.mo.pathtree.app.ui.AboutDialog;
import com.mo.pathtree.app.core.UpdateChecker;

import java.io.File;
import android.content.Intent;
import android.graphics.drawable.GradientDrawable;

public class MainActivity extends Activity {

    private View screenMain;
    private View screenTree;
    private EditText editPath;
    private FlowLayout chipsContainer;
    private FrameLayout toggleContainer;
    private CustomToggle toggle;
    private LinearLayout treeContainer;
    private TreeListAdapter treeAdapter;
    private TextView tvTreePath;
    private TextView tvStats;
    private View pruneHintContainer;
    private View pingDot;
    private ProgressDialogHelper progressDialog;

    private FilterSettings filterSettings;
    private PathScanner scanner;
    private PathScanner.PathNode currentTreeRoot;
    private TreeGenerator treeGenerator;
    private PrefHelper prefHelper;

    private int totalItemsToScan = 0;
    private ObjectAnimator pingAnimator;
    
    private View browsePingDot;
    private ObjectAnimator browsePingAnimator;
    
    private View menuPingDot;
    private UpdateDialog activeUpdateDialog;
    private boolean hasCheckedUpdateThisSession = false;
    private static final int APP_VERSION_CODE = 2;
    private static final String APP_VERSION = "1.1.0";
    private static final String WEBSITE_URL = "https://github.com/MouatezMo/PathTree";
    private static final String GITHUB_ISSUES_URL = "https://github.com/MouatezMo/PathTree/issues/new";

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_main);

        FontHelper.init(this);
        prefHelper = new PrefHelper(this);

        filterSettings = new FilterSettings();
        scanner = new PathScanner();
        treeGenerator = new TreeGenerator();

        // استعادة chips المحفوظة
        if (prefHelper.hasChipsSaved()) {
            filterSettings.getExcludePatterns().clear();
            for (String chip : prefHelper.getChips()) {
                filterSettings.addPattern(chip);
            }
        }

        screenMain = findViewById(R.id.screenMain);
        screenTree = findViewById(R.id.screenTree);
        editPath = (EditText) findViewById(R.id.editPath);
        chipsContainer = (FlowLayout) findViewById(R.id.chipsContainer);
        toggleContainer = (FrameLayout) findViewById(R.id.toggleContainer);
        tvTreePath = (TextView) findViewById(R.id.tvTreePath);
        tvStats = (TextView) findViewById(R.id.tvStats);
        pruneHintContainer = findViewById(R.id.pruneHintContainer);
        pingDot = findViewById(R.id.pingDot);
        browsePingDot = findViewById(R.id.browsePingDot);
        
        menuPingDot = findViewById(R.id.menuPingDot);

        if (prefHelper.isUpdateAvailable()) {
            menuPingDot.setVisibility(View.VISIBLE);
        }

        findViewById(R.id.btnMenuDots).setOnClickListener(new View.OnClickListener() {
                @Override
                public void onClick(View v) {
                    showBottomSheet();
                }
            });

        checkForUpdateSilently();
        
        findViewById(R.id.btnClearAll).setOnClickListener(new View.OnClickListener() {
                @Override
                public void onClick(View v) {
                    filterSettings.getExcludePatterns().clear();
                    saveChips();
                    setupChips();
                }
            });
        
        treeContainer = (LinearLayout) findViewById(R.id.treeContainer);
        treeAdapter = new TreeListAdapter(this, treeContainer);
        if (FontHelper.getJetBrainsMono() != null) {
            treeAdapter.setMonoFont(FontHelper.getJetBrainsMono());
        }
        treeAdapter.setOnItemPrunedListener(new TreeListAdapter.OnItemPrunedListener() {
                @Override
                public void onItemPruned() {
                    // إعادة حساب الإحصائيات بناءً على العناصر غير المستبعدة
                    updateStats();

                    if (!prefHelper.hasPrunedOnce()) {
                        prefHelper.setHasPrunedOnce(true);
                        hidePruneHint();
                    }
                }
            });
        
        if (prefHelper.hasBrowsedOnce()) {
            browsePingDot.setVisibility(View.GONE);
        } else {
            startBrowsePingAnimation();
        }

        progressDialog = new ProgressDialogHelper(this);

        // استعادة آخر مسار
        String lastPath = prefHelper.getLastPath();
        if (!lastPath.isEmpty()) {
            editPath.setText(lastPath);
        }

        setupToggle();
        setupChips();
        setupButtons();
        setupTreeScreen();
        checkPermission();

        // إخفاء مؤشر الكتابة عند فقدان التركيز
        editPath.setOnFocusChangeListener(new View.OnFocusChangeListener() {
                @Override
                public void onFocusChange(View v, boolean hasFocus) {
                    editPath.setCursorVisible(hasFocus);
                }
            });
    }
    
    private void startBrowsePingAnimation() {
        browsePingAnimator = ObjectAnimator.ofFloat(browsePingDot, "alpha", 1f, 0.3f, 1f);
        browsePingAnimator.setDuration(1500);
        browsePingAnimator.setRepeatCount(ValueAnimator.INFINITE);
        browsePingAnimator.setInterpolator(new LinearInterpolator());
        browsePingAnimator.start();
    }
    
    private void updateStats() {
        if (currentTreeRoot == null) return;

        int[] counts = countVisible(currentTreeRoot);
        long size = calcVisibleSize(currentTreeRoot);

        String stats = String.format(getString(R.string.stats_format),
                                     counts[0], counts[1], TreeGenerator.formatSize(size));
        tvStats.setText(stats);
    }

    private int[] countVisible(PathScanner.PathNode node) {
        // [0] = folders, [1] = files
        int[] counts = {0, 0};
        if (node.isPruned()) return counts;

        if (node.isDirectory()) {
            counts[0] = 1;
            for (PathScanner.PathNode child : node.getChildren()) {
                int[] childCounts = countVisible(child);
                counts[0] += childCounts[0];
                counts[1] += childCounts[1];
            }
        } else {
            counts[1] = 1;
        }
        return counts;
    }

    private long calcVisibleSize(PathScanner.PathNode node) {
        if (node.isPruned()) return 0;

        java.io.File file = new java.io.File(node.getAbsolutePath());
        if (!node.isDirectory()) {
            return file.length();
        }

        long size = 0;
        for (PathScanner.PathNode child : node.getChildren()) {
            size += calcVisibleSize(child);
        }
        return size;
    }

    // ── Toggle ──
    private void setupToggle() {
        toggle = new CustomToggle(this);
        toggleContainer.addView(toggle,
                                new FrameLayout.LayoutParams(
                                    FrameLayout.LayoutParams.MATCH_PARENT,
                                    FrameLayout.LayoutParams.MATCH_PARENT));

        toggle.setOnToggleChangedListener(new CustomToggle.OnToggleChangedListener() {
                @Override
                public void onToggleChanged(boolean isOn) {
                    filterSettings.setIncludeHidden(isOn);
                }
            });

        View toggleRow = findViewById(R.id.toggleRow);
        toggleRow.setOnClickListener(new View.OnClickListener() {
                @Override
                public void onClick(View v) {
                    toggle.toggle();
                }
            });
    }

    // ── Chips ──
    private void setupChips() {
        chipsContainer.removeAllViews();
        for (String pattern : filterSettings.getExcludePatterns()) {
            addChip(pattern);
        }
        addAddButton();
    }

    private void saveChips() {
        prefHelper.saveChips(filterSettings.getExcludePatterns());
    }

    private void addChip(final String text) {
        final float d = getResources().getDisplayMetrics().density;

        final LinearLayout chip = new LinearLayout(this);
        chip.setOrientation(LinearLayout.HORIZONTAL);
        chip.setGravity(Gravity.CENTER_VERTICAL);

        GradientDrawable chipBg = new GradientDrawable();
        chipBg.setColor(0xFF09090B);
        chipBg.setStroke((int)(1 * d), 0xFF27272A);
        chipBg.setCornerRadius(8 * d);
        chip.setBackground(chipBg);

        int padH = (int)(12 * d);
        int padV = (int)(6 * d);
        chip.setPadding(padH, padV, padH, padV);

        // Text
        TextView tv = new TextView(this);
        tv.setText(text);
        tv.setTextColor(0xFFD4D4D8);
        tv.setTextSize(13);
        tv.setTypeface(android.graphics.Typeface.DEFAULT);
        chip.addView(tv);

        // Close icon
        ImageView close = new ImageView(this);
        close.setImageResource(R.drawable.ic_close);
        close.setColorFilter(0xFF52525B);
        int iconSize = (int)(16 * d);
        LinearLayout.LayoutParams iconLp = new LinearLayout.LayoutParams(iconSize, iconSize);
        iconLp.leftMargin = (int)(6 * d);
        close.setLayoutParams(iconLp);
        close.setScaleType(ImageView.ScaleType.CENTER_INSIDE);
        close.setOnClickListener(new View.OnClickListener() {
                @Override
                public void onClick(View v) {
                    filterSettings.removePattern(text);
                    chipsContainer.removeView(chip);
                    saveChips();
                }
            });
        chip.addView(close);

        int index = chipsContainer.getChildCount() > 0
            ? chipsContainer.getChildCount() - 1 : 0;
        chipsContainer.addView(chip, index);
    }

    private void addAddButton() {
        final float d = getResources().getDisplayMetrics().density;

        LinearLayout addBtn = new LinearLayout(this);
        addBtn.setOrientation(LinearLayout.HORIZONTAL);
        addBtn.setGravity(Gravity.CENTER_VERTICAL);

        GradientDrawable addBg = new GradientDrawable();
        addBg.setColor(0x00000000);
        addBg.setStroke((int)(1 * d), 0xFF3F3F46);
        addBg.setCornerRadius(8 * d);
        // dashed
        // Android GradientDrawable doesn't support dash in XML programmatically well
        // so we use solid thin border instead — cleaner look
        addBtn.setBackground(addBg);

        int padH = (int)(12 * d);
        int padV = (int)(6 * d);
        addBtn.setPadding(padH, padV, padH, padV);

        ImageView addIcon = new ImageView(this);
        addIcon.setImageResource(R.drawable.ic_add);
        addIcon.setColorFilter(0xFF71717A);
        int iconSize = (int)(14 * d);
        addIcon.setLayoutParams(new LinearLayout.LayoutParams(iconSize, iconSize));
        addIcon.setScaleType(ImageView.ScaleType.CENTER_INSIDE);
        addBtn.addView(addIcon);

        TextView addText = new TextView(this);
        addText.setText("Add Pattern");
        addText.setTextColor(0xFF71717A);
        addText.setTextSize(13);
        addText.setTypeface(android.graphics.Typeface.DEFAULT);
        LinearLayout.LayoutParams textLp = new LinearLayout.LayoutParams(
            ViewGroup.LayoutParams.WRAP_CONTENT, ViewGroup.LayoutParams.WRAP_CONTENT);
        textLp.leftMargin = (int)(4 * d);
        addText.setLayoutParams(textLp);
        addBtn.addView(addText);

        addBtn.setOnClickListener(new View.OnClickListener() {
                @Override
                public void onClick(View v) {
                    new AddPatternDialog(MainActivity.this, new AddPatternDialog.OnPatternAddedListener() {
                            @Override
                            public void onPatternAdded(String pattern) {
                                filterSettings.addPattern(pattern);
                                saveChips();
                                setupChips();
                            }
                        }).show();
                }
            });

        chipsContainer.addView(addBtn);
    }
    
    private void showBottomSheet() {
        new BottomSheetDialog(this, prefHelper.isUpdateAvailable(),
            new BottomSheetDialog.OnMenuItemClickListener() {
                @Override
                public void onCheckUpdate() {
                    checkForUpdateManually();
                }

                @Override
                public void onAbout() {
                    new AboutDialog(MainActivity.this, APP_VERSION, WEBSITE_URL).show();
                }

                @Override
                public void onFeedback() {
                    sendFeedback();
                }
            }).show();
    }


    private void checkForUpdateSilently() {
        if (hasCheckedUpdateThisSession) return;
        hasCheckedUpdateThisSession = true;

        new UpdateChecker(APP_VERSION_CODE).check(new UpdateChecker.UpdateCallback() {
            @Override
            public void onUpdateAvailable(String versionName, int versionCode,
                                           String downloadUrl, String message, boolean forceUpdate) {
                prefHelper.saveUpdateInfo(versionName, downloadUrl, message, forceUpdate);
                menuPingDot.setVisibility(View.VISIBLE);
                String msg = (message != null) ? message : getString(R.string.update_message);
                activeUpdateDialog = new UpdateDialog(
                    MainActivity.this, versionName, downloadUrl, msg, forceUpdate);
                activeUpdateDialog.show();
            }

            @Override
            public void onNoUpdate() {
                prefHelper.setUpdateAvailable(false);
                menuPingDot.setVisibility(View.GONE);
            }

            @Override
            public void onError(String msg) { }
        });
    }

    private void checkForUpdateManually() {
        CustomToast.show(this, getString(R.string.update_checking));

        new UpdateChecker(APP_VERSION_CODE).check(new UpdateChecker.UpdateCallback() {
            @Override
            public void onUpdateAvailable(String versionName, int versionCode,
                                           String downloadUrl, String message, boolean forceUpdate) {
                prefHelper.saveUpdateInfo(versionName, downloadUrl, message, forceUpdate);
                menuPingDot.setVisibility(View.VISIBLE);
                String msg = (message != null) ? message : getString(R.string.update_message);
                activeUpdateDialog = new UpdateDialog(
                    MainActivity.this, versionName, downloadUrl, msg, forceUpdate);
                activeUpdateDialog.show();
            }

            @Override
            public void onNoUpdate() {
                prefHelper.setUpdateAvailable(false);
                menuPingDot.setVisibility(View.GONE);
                CustomToast.show(MainActivity.this, getString(R.string.update_latest));
            }

            @Override
            public void onError(String msg) {
                CustomToast.show(MainActivity.this, "Connection error");
            }
        });
    }

    private void sendFeedback() {
        try {
            String body = "\n\n\n"
                + "——— Device Info (auto-generated) ———\n"
                + "App: PathTree v" + APP_VERSION + "\n"
                + "Device: " + android.os.Build.MANUFACTURER + " " + android.os.Build.MODEL + "\n"
                + "Android: " + android.os.Build.VERSION.RELEASE + " (API " + android.os.Build.VERSION.SDK_INT + ")\n"
                + "CPU: " + android.os.Build.HARDWARE + "\n"
                + "Screen: " + getResources().getDisplayMetrics().widthPixels + "×" + getResources().getDisplayMetrics().heightPixels + "\n"
                + "Density: " + getResources().getDisplayMetrics().densityDpi + "dpi\n"
                + "Locale: " + java.util.Locale.getDefault().toString() + "\n"
                + "———————————————————————";

            String url = GITHUB_ISSUES_URL
                + "?title=" + java.net.URLEncoder.encode("PathTree Feedback — v" + APP_VERSION, "UTF-8")
                + "&body=" + java.net.URLEncoder.encode(body, "UTF-8");
            startActivity(new Intent(Intent.ACTION_VIEW, android.net.Uri.parse(url)));
        } catch (Exception e) {
            CustomToast.show(this, "Could not open browser");
        }
    }

    // ── Buttons ──
    private void setupButtons() {
        View btnGenerate = findViewById(R.id.btnGenerate);
        btnGenerate.setOnClickListener(new View.OnClickListener() {
                @Override
                public void onClick(View v) {
                    if (!PermissionUtil.hasStoragePermission(MainActivity.this)) {
                        PermissionUtil.requestStoragePermission(MainActivity.this);
                        return;
                    }
                    startScan();
                }
            });

        ImageButton btnBrowse = (ImageButton) findViewById(R.id.btnBrowse);
        btnBrowse.setOnClickListener(new View.OnClickListener() {
                @Override
                public void onClick(View v) {
                    if (!PermissionUtil.hasStoragePermission(MainActivity.this)) {
                        PermissionUtil.requestStoragePermission(MainActivity.this);
                        return;
                    }
                    new FolderBrowserDialog(MainActivity.this,
                        new FolderBrowserDialog.OnFolderSelectedListener() {
                            @Override
                            public void onFolderSelected(String path) {
                                editPath.setText(path);
                                prefHelper.saveLastPath(path);
                                
                                if (!prefHelper.hasBrowsedOnce()) {
                                    prefHelper.setHasBrowsedOnce(true);
                                    browsePingDot.setVisibility(View.GONE);
                                    if (browsePingAnimator != null) browsePingAnimator.cancel();
                                }
                            }
                        }).show();
                }
            });

        // Press animation
        ButtonPressAnimator pressAnim = new ButtonPressAnimator();
        btnGenerate.setOnTouchListener(pressAnim);
        findViewById(R.id.btnCopy).setOnTouchListener(pressAnim);
    }

    // ── Tree Screen ──
    private void setupTreeScreen() {
        findViewById(R.id.btnBack).setOnClickListener(new View.OnClickListener() {
                @Override
                public void onClick(View v) {
                    showScreen(false);
                }
            });

        findViewById(R.id.btnCopy).setOnClickListener(new View.OnClickListener() {
                @Override
                public void onClick(View v) {
                    copyTreeToClipboard();
                }
            });
    }

    private void showScreen(boolean showTree) {
        if (showTree) {
            screenMain.setVisibility(View.GONE);
            screenTree.setVisibility(View.VISIBLE);
            // عرض hint إذا لم يُجرّب الاستبعاد
            if (!prefHelper.hasPrunedOnce()) {
                showPruneHint();
            }

        } else {
            screenTree.setVisibility(View.GONE);
            screenMain.setVisibility(View.VISIBLE);
            stopPingAnimation();
        }
    }

    private void showTreeResult(String path, String treeText) {
        tvTreePath.setText(path);

        // عرض الشجرة كعناصر منفصلة
        treeAdapter.setLines(treeGenerator.getLineDataList());

        // إحصائيات
        updateStats();

        showScreen(true);
    }

    private void refreshTree() {
        if (currentTreeRoot == null) return;
        String treeText = treeGenerator.generate(currentTreeRoot);
        treeAdapter.setLines(treeGenerator.getLineDataList());

        updateStats();
    }

    private void showPruneHint() {
        pruneHintContainer.setVisibility(View.VISIBLE);
        // Ping animation
        pingAnimator = ObjectAnimator.ofFloat(pingDot, "alpha", 1f, 0.3f, 1f);
        pingAnimator.setDuration(1500);
        pingAnimator.setRepeatCount(ValueAnimator.INFINITE);
        pingAnimator.setInterpolator(new LinearInterpolator());
        pingAnimator.start();
    }

    private void hidePruneHint() {
        pruneHintContainer.animate().alpha(0f).setDuration(300).withEndAction(new Runnable() {
                @Override
                public void run() {
                    pruneHintContainer.setVisibility(View.GONE);
                    stopPingAnimation();
                }
            }).start();
    }

    private void stopPingAnimation() {
        if (pingAnimator != null) {
            pingAnimator.cancel();
            pingAnimator = null;
        }
    }

    private void copyTreeToClipboard() {
        String text = treeAdapter.getTreeText();
        if (text.isEmpty()) return;

        if (ClipboardHelper.copy(this, "PathTree", text)) {
            CustomToast.show(this, getString(R.string.toast_copied));
        }
    }

    // ── Scan ──
    private void startScan() {
        String path = editPath.getText().toString().trim();
        if (path.isEmpty()) {
            path = "/storage/emulated/0";
        }

        // حفظ المسار
        prefHelper.saveLastPath(path);

        scanner.setExcludePatterns(filterSettings.getExcludePatternsAsSet());
        scanner.setIncludeHidden(filterSettings.isIncludeHidden());

        progressDialog.show(path);

        final String finalPath = path;
        scanner.scan(path, new PathScanner.ScanCallback() {
                @Override
                public void onProgress(int scannedCount, String currentPath) {
                    // نسبة تقريبية
                    if (totalItemsToScan > 0) {
                        float fraction = (float) scannedCount / totalItemsToScan;
                        progressDialog.updateProgress(Math.min(fraction, 0.95f));
                    }
                }

                @Override
                public void onComplete(PathScanner.PathNode rootNode) {
                    currentTreeRoot = rootNode;
                    totalItemsToScan = rootNode.getTotalCount();
                    progressDialog.updateProgress(1f);

                    // تأخير صغير ليرى المستخدم اكتمال الشريط
                    treeContainer.postDelayed(new Runnable() {
                            @Override
                            public void run() {
                                progressDialog.dismiss();
                                String treeText = treeGenerator.generate(currentTreeRoot);
                                showTreeResult(finalPath, treeText);
                            }
                        }, 400);
                }

                @Override
                public void onError(String message) {
                    progressDialog.dismiss();
                    CustomToast.show(MainActivity.this, message);
                }
            });
    }

    // ── Permission ──
    private void checkPermission() {
        if (!PermissionUtil.hasStoragePermission(this)) {
            showPermissionDialog();
        }
    }

    private void showPermissionDialog() {
        final float density = getResources().getDisplayMetrics().density;

        final FrameLayout overlay = new FrameLayout(this);
        overlay.setBackgroundColor(0xCC09090B);
        overlay.setClickable(true);

        // Blur
        android.graphics.Bitmap blurBitmap = com.mo.pathtree.app.ui.BlurHelper.captureBlurAndDarken(this, 25f, 180);
        if (blurBitmap != null) {
            ImageView blurBg = new ImageView(this);
            blurBg.setScaleType(ImageView.ScaleType.CENTER_CROP);
            blurBg.setImageBitmap(blurBitmap);
            overlay.addView(blurBg, 0, new FrameLayout.LayoutParams(
                                ViewGroup.LayoutParams.MATCH_PARENT, ViewGroup.LayoutParams.MATCH_PARENT));
        }

        final LinearLayout box = new LinearLayout(this);
        box.setOrientation(LinearLayout.VERTICAL);

        android.graphics.drawable.GradientDrawable bg = new android.graphics.drawable.GradientDrawable();
        bg.setColor(0xFF0C0C0E);
        bg.setStroke((int)(1 * density), 0xFF27272A);
        bg.setCornerRadius(32 * density);
        box.setBackground(bg);

        int pad = (int)(24 * density);
        box.setPadding(pad, pad, pad, pad);

        FrameLayout.LayoutParams boxLp = new FrameLayout.LayoutParams(
            ViewGroup.LayoutParams.MATCH_PARENT, ViewGroup.LayoutParams.WRAP_CONTENT);
        boxLp.gravity = Gravity.CENTER;
        boxLp.leftMargin = (int)(32 * density);
        boxLp.rightMargin = (int)(32 * density);
        box.setLayoutParams(boxLp);

        TextView title = new TextView(this);
        title.setText(R.string.perm_title);
        title.setTextColor(0xFFF4F4F5);
        title.setTextSize(18);
        box.addView(title);

        TextView desc = new TextView(this);
        desc.setText(R.string.perm_desc);
        desc.setTextColor(0xFF71717A);
        desc.setTextSize(14);
        LinearLayout.LayoutParams descLp = new LinearLayout.LayoutParams(
            ViewGroup.LayoutParams.WRAP_CONTENT, ViewGroup.LayoutParams.WRAP_CONTENT);
        descLp.topMargin = (int)(8 * density);
        desc.setLayoutParams(descLp);
        box.addView(desc);

        LinearLayout btnRow = new LinearLayout(this);
        btnRow.setOrientation(LinearLayout.HORIZONTAL);
        btnRow.setGravity(Gravity.END);
        LinearLayout.LayoutParams rowLp = new LinearLayout.LayoutParams(
            ViewGroup.LayoutParams.MATCH_PARENT, ViewGroup.LayoutParams.WRAP_CONTENT);
        rowLp.topMargin = (int)(20 * density);
        btnRow.setLayoutParams(rowLp);

        TextView btnLater = new TextView(this);
        btnLater.setText(R.string.perm_later);
        btnLater.setTextColor(0xFFA1A1AA);
        btnLater.setTextSize(15);
        int btnPad = (int)(12 * density);
        btnLater.setPadding(btnPad, btnPad, btnPad, btnPad);
        // ripple
        int[] attrs = new int[]{android.R.attr.selectableItemBackgroundBorderless};
        android.content.res.TypedArray ta = obtainStyledAttributes(attrs);
        btnLater.setBackground(ta.getDrawable(0));
        ta.recycle();
        btnLater.setOnClickListener(new View.OnClickListener() {
                @Override
                public void onClick(View v) {
                    ViewGroup root = (ViewGroup) getWindow().getDecorView().findViewById(android.R.id.content);
                    root.removeView(overlay);
                }
            });
        btnRow.addView(btnLater);

        TextView btnAllow = new TextView(this);
        btnAllow.setText(R.string.perm_allow);
        btnAllow.setTextColor(0xFF09090B);
        btnAllow.setTextSize(15);
        btnAllow.setGravity(Gravity.CENTER);

        android.graphics.drawable.GradientDrawable allowBg = new android.graphics.drawable.GradientDrawable();
        allowBg.setColor(0xFFF4F4F5);
        allowBg.setCornerRadius(8 * density);
        btnAllow.setBackground(allowBg);
        btnAllow.setPadding(btnPad * 2, btnPad, btnPad * 2, btnPad);

        LinearLayout.LayoutParams allowLp = new LinearLayout.LayoutParams(
            ViewGroup.LayoutParams.WRAP_CONTENT, ViewGroup.LayoutParams.WRAP_CONTENT);
        allowLp.leftMargin = (int)(8 * density);
        btnAllow.setLayoutParams(allowLp);
        btnAllow.setOnClickListener(new View.OnClickListener() {
                @Override
                public void onClick(View v) {
                    ViewGroup root = (ViewGroup) getWindow().getDecorView().findViewById(android.R.id.content);
                    root.removeView(overlay);
                    PermissionUtil.requestStoragePermission(MainActivity.this);
                }
            });
        btnRow.addView(btnAllow);

        box.addView(btnRow);
        overlay.addView(box);

        ViewGroup root = (ViewGroup) getWindow().getDecorView().findViewById(android.R.id.content);
        root.addView(overlay, new FrameLayout.LayoutParams(
                         ViewGroup.LayoutParams.MATCH_PARENT, ViewGroup.LayoutParams.MATCH_PARENT));
    }

    @Override
    public void onBackPressed() {
        // Update dialog — لا يُغلق بـ Back
        if (activeUpdateDialog != null && activeUpdateDialog.isShowing()) {
            return;
        }
        // Progress — إلغاء المسح
        if (progressDialog != null && progressDialog.isShowing()) {
            scanner.cancel();
            progressDialog.dismiss();
            return;
        }
        // شاشة الشجرة — عودة للشاشة الأولى
        if (screenTree.getVisibility() == View.VISIBLE) {
            showScreen(false);
            return;
        }
        // الشاشة الرئيسية — خروج عادي
        super.onBackPressed();
    }

    @Override
    public void onRequestPermissionsResult(int requestCode, String[] permissions, int[] grantResults) {
        super.onRequestPermissionsResult(requestCode, permissions, grantResults);
        
        if (requestCode == PermissionUtil.REQUEST_CODE_STORAGE) {
            if (grantResults.length > 0 && grantResults[0] == PackageManager.PERMISSION_GRANTED) {
                CustomToast.show(this, "Permission granted");
            } else {
                CustomToast.show(this, "Permission denied");
            }
        }
    }


    @Override
    protected void onActivityResult(int requestCode, int resultCode, android.content.Intent data) {
        super.onActivityResult(requestCode, resultCode, data);
        if (requestCode == PermissionUtil.REQUEST_CODE_MANAGE_STORAGE) {
            if (PermissionUtil.hasStoragePermission(this)) {
                CustomToast.show(this, "Permission granted");
            }
        }
    }
}
