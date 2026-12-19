package com.geek.monstertool;

import android.content.SharedPreferences;
import android.graphics.Canvas;
import android.graphics.Paint;
import android.graphics.Path;
import android.app.Activity;
import android.app.AlertDialog;
import android.app.ProgressDialog;
import android.content.ClipData;
import android.content.ClipboardManager;
import android.content.Context;
import android.content.Intent;
import android.content.res.ColorStateList;
import android.graphics.Bitmap;
import android.graphics.BitmapFactory;
import android.graphics.Color;
import android.graphics.Typeface;
import android.graphics.drawable.GradientDrawable;
import android.graphics.drawable.RippleDrawable;
import android.media.AudioAttributes;
import android.media.AudioFormat;
import android.media.AudioTrack;
import android.net.Uri;
import android.os.Bundle;
import android.provider.MediaStore;
import android.provider.OpenableColumns;
import android.text.InputType;
import android.util.Base64;
import android.view.Gravity;
import android.view.View;
import android.widget.*;

import java.io.BufferedReader;
import java.io.ByteArrayOutputStream;
import java.io.InputStream;
import java.io.InputStreamReader;
import java.nio.charset.StandardCharsets;
import java.security.KeyPair;
import java.security.KeyPairGenerator;
import java.security.PrivateKey;
import java.security.PublicKey;
import java.text.SimpleDateFormat;
import java.util.ArrayList;
import java.util.Date;
import java.util.List;
import java.util.Locale;
import java.util.Random;
import javax.crypto.Cipher;

public class MainActivity extends Activity {

    public native String encrypt(String text);
    public native String base64Encode(String text);
    public native String crc32(String text);
    public native void filterAudio(short[] audioData, int sampleRate);
    public native String sha512(String text);
    public native String derivePassword(String password, int iterations);
    public native String sha256(String text);
    public native String compress(String text);
    public native void mosaic(int[] pixels, int width, int height, int blockSize);
    public native void invertColors(int[] pixels, int width, int height);
    public native void sketch(int[] pixels, int width, int height);
    public native String cppEncrypt(String text);
    public native int sendTcpFile(String ip, int port, byte[] data, byte key);
    public native int shredFileBytes(byte[] data);
    public native int sendTcpFileFd(String ip, int port, int fd, long size, byte key);
    public native int shredFileFd(int fd, long size);
    public native int sendTcpFileFdNamed(String ip, int port, int fd, long size, byte key, String name);

    private static final int PICK_IMAGE_REQUEST = 100;
    private static final int PICK_HASH_FILE_REQUEST = 300;
    private static final int PICK_TCP_FILE_REQUEST = 400;
    private static final int PICK_SHRED_FILE_REQUEST = 500;

    private EditText tcpIpEt, tcpPortEt, tcpKeyEt;

    private final List<String> dictionary = new ArrayList<>();
    private boolean isDataLoaded = false;
    private Bitmap originalBitmap;
    private Bitmap displayBitmap;
    private boolean isLibsLoaded = false;
    private String loadErrorLog = "";

    final int COLOR_BG = Color.parseColor("#0B0E14");
    final int COLOR_SURFACE = Color.parseColor("#151A25");
    final int COLOR_SURFACE_LIGHT = Color.parseColor("#1E2533");
    final int COLOR_TEXT_MAIN = Color.parseColor("#F2F4F8");
    final int COLOR_TEXT_SUB = Color.parseColor("#8B95A5");
    int COLOR_ACCENT_PRIMARY = Color.parseColor("#3B82F6");
    final int COLOR_ACCENT_PURPLE = Color.parseColor("#8B5CF6");
    final int COLOR_ACCENT_GREEN = Color.parseColor("#10B981");
    final int COLOR_ACCENT_RED = Color.parseColor("#EF4444");
    final int COLOR_ACCENT_ORANGE = Color.parseColor("#F59E0B");

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        SharedPreferences prefs = getSharedPreferences("prefs", MODE_PRIVATE);
COLOR_ACCENT_PRIMARY = prefs.getInt("theme_color", Color.parseColor("#3B82F6"));
getWindow().getDecorView().setBackgroundColor(COLOR_BG);
getWindow().getDecorView().setFitsSystemWindows(true);
        getWindow().getDecorView().setBackgroundColor(COLOR_BG);
        isLibsLoaded = loadLibraries();
        showHomeScreen();
    }private boolean navBack = false;
private boolean isFirstPage = true;


@Override
public void setContentView(View view) {
    if (view != null && !isFirstPage) {
        float offset = navBack ? -dp(60) : dp(60);
        view.setAlpha(0f);
        view.setTranslationX(offset);
        super.setContentView(view);
        view.post(() -> view.animate()
                .alpha(1f)
                .translationX(0f)
                .setDuration(200)
                .setInterpolator(new android.view.animation.DecelerateInterpolator())
                .start());
    } else {
        super.setContentView(view);
    }
    isFirstPage = false;
    navBack = false;
}
    private void showHomeScreen() {
        LinearLayout root = new LinearLayout(this);
        root.setOrientation(LinearLayout.VERTICAL);
        root.setBackgroundColor(COLOR_BG);
        root.setGravity(Gravity.CENTER);
        root.setPadding(dp(36), dp(36), dp(36), dp(36));

        TextView icon = new TextView(this);
        icon.setText("⬢");
        icon.setTextSize(64);
        icon.setTextColor(COLOR_ACCENT_PRIMARY);
        icon.setGravity(Gravity.CENTER);
        icon.setPadding(0, 0, 0, dp(16));
        root.addView(icon);

        TextView title = new TextView(this);
        title.setText("MONSTER CORE");
        title.setTextSize(32);
        title.setTextColor(COLOR_TEXT_MAIN);
        title.setTypeface(Typeface.SANS_SERIF, Typeface.BOLD);
        title.setGravity(Gravity.CENTER);
        title.setLetterSpacing(0.1f);
        root.addView(title);

        TextView version = new TextView(this);
        version.setText("SECURE ARCHITECTURE  v1.1.0");
        version.setTextColor(COLOR_TEXT_SUB);
        version.setTypeface(Typeface.MONOSPACE);
        version.setTextSize(12);
        version.setGravity(Gravity.CENTER);
        version.setPadding(0, dp(10), 0, dp(90));
        root.addView(version);

        Button btnStart = createPremiumButton("ENTER DASHBOARD", COLOR_ACCENT_PRIMARY);
        btnStart.setOnClickListener(v -> {
            if (isLibsLoaded) showDashboard();
            else new AlertDialog.Builder(this)
                    .setTitle("⚠️ 底层库加载失败")
                    .setMessage(loadErrorLog)
                    .setPositiveButton("确定", null).show();
        });
        root.addView(btnStart);

        Button btnSettings = createPremiumButton("SYSTEM SETTINGS", COLOR_SURFACE_LIGHT);
        btnSettings.setTextColor(COLOR_TEXT_MAIN);
        LinearLayout.LayoutParams p = new LinearLayout.LayoutParams(-1, dp(125));
        p.setMargins(0, dp(22), 0, 0);
        btnSettings.setLayoutParams(p);
        btnSettings.setOnClickListener(v -> showSettingsScreen());
        root.addView(btnSettings);

        setContentView(root);
    }

    private void showSettingsScreen() {
        ScrollView scrollView = new ScrollView(this);
        scrollView.setBackgroundColor(COLOR_BG);
        LinearLayout root = new LinearLayout(this);
        root.setOrientation(LinearLayout.VERTICAL);
        root.setPadding(dp(12), dp(34), dp(12), dp(70));

        addTopNav(root, "设置");

        addSectionHeader(root, "色彩与存储");
        GridLayout themeGrid = createGrid(root);

        addGridBlock(themeGrid, "切换主题色", "轮换全局强调色", "THEME", COLOR_ACCENT_PRIMARY, v -> {
            if (COLOR_ACCENT_PRIMARY == Color.parseColor("#3B82F6")) COLOR_ACCENT_PRIMARY = COLOR_ACCENT_PURPLE;
            else if (COLOR_ACCENT_PRIMARY == COLOR_ACCENT_PURPLE) COLOR_ACCENT_PRIMARY = COLOR_ACCENT_GREEN;
            else if (COLOR_ACCENT_PRIMARY == COLOR_ACCENT_GREEN) COLOR_ACCENT_PRIMARY = COLOR_ACCENT_ORANGE;
            else COLOR_ACCENT_PRIMARY = Color.parseColor("#3B82F6");
            getSharedPreferences("prefs", MODE_PRIVATE).edit().putInt("theme_color", COLOR_ACCENT_PRIMARY).apply();
            showSettingsScreen();
        });

        addGridBlock(themeGrid, "清空缓存", "释放3MB离线内存", "MEMORY", COLOR_ACCENT_RED, v -> {
            dictionary.clear();
            isDataLoaded = false;
            originalBitmap = null;
            Toast.makeText(this, "内存数据已清空", Toast.LENGTH_SHORT).show();
            showSettingsScreen();
        });

        addSectionHeader(root, "底层引擎矩阵 (11 Cores)");
        String[][] cores = {
                {"Core-01", "数据混淆"}, {"Core-02", "算法加密"},
                {"Core-03", "逻辑校验"}, {"Core-04", "信号处理"},
                {"Core-05", "身份鉴权"}, {"Core-06", "指纹散列"},
                {"Core-07", "资源压缩"}, {"Core-08", "矩阵渲染"},
                {"Core-09", "网络协议"}, {"Core-10", "物理粉碎"},
                {"Core-11", "C++重装引擎"}
        };
        GridLayout coreGrid = createGrid(root);
        for (String[] c : cores) {
            addGridBlock(coreGrid, c[1], c[0] + " 已挂载", "ACTIVE", COLOR_ACCENT_GREEN, null);
        }

        scrollView.addView(root);
        setContentView(scrollView);
    }

    private void showDashboard() {
        ScrollView scrollView = new ScrollView(this);
        scrollView.setBackgroundColor(COLOR_BG);
        LinearLayout root = new LinearLayout(this);
        root.setOrientation(LinearLayout.VERTICAL);
        root.setPadding(dp(12), dp(30), dp(12), dp(85));

        addTopNav(root, "功能中心");

        addSectionHeader(root, "编码与密码学 (Codec & Crypto)");
        GridLayout g1 = createGrid(root);
        addGridBlock(g1, "Base64 编解码", "编码 / 解码", "BASE64", COLOR_ACCENT_PRIMARY, v -> openBase64Page());
        addGridBlock(g1, "AES 查表加密", "S-Box 字节代换", "AES", COLOR_ACCENT_PRIMARY, v -> openAesPage());
        addGridBlock(g1, "SHA-256 散列", "标准64位指纹", "SHA256", COLOR_ACCENT_PRIMARY, v -> openHashPage("SHA-256"));
        addGridBlock(g1, "SHA-512 深层", "标准128位指纹", "SHA512", COLOR_ACCENT_PRIMARY, v -> openHashPage("SHA-512"));
        addGridBlock(g1, "PBKDF2 派生", "自定义盐+迭代次数", "PBKDF2", COLOR_ACCENT_PRIMARY, v -> openPbkdf2Page());
        addGridBlock(g1, "XOR 异或加密", "单字节流密钥异或", "XOR", COLOR_ACCENT_PURPLE, v -> openXorPage());
        addGridBlock(g1, "RSA 2048 加解密", "非对称公钥/私钥", "RSA", COLOR_ACCENT_PURPLE, v -> openRsaPage());

        addSectionHeader(root, "压缩与校验 (Compress & Check)");
        GridLayout g2 = createGrid(root);
        addGridBlock(g2, "LZ77 压缩/解压", "字典压缩", "LZ77", COLOR_ACCENT_PURPLE, v -> openLz77Page());
        addGridBlock(g2, "CRC32 计算/校验", "生成校验码与比对", "CRC32", COLOR_ACCENT_PURPLE, v -> openCrcPage());
        addGridBlock(g2, "C++ 重装特征", "多线程后台计算", "C++", COLOR_ACCENT_PURPLE, v -> openCppPage());

        addSectionHeader(root, "文件与系统 (File & System)");
        GridLayout g3 = createGrid(root);
        addGridBlock(g3, "文件哈希校验", "选文件算 SHA/CRC", "FILE", COLOR_ACCENT_RED, v -> openHashFilePage());
        addGridBlock(g3, "物理文件粉碎", "DoD 35次真实覆写", "SHRED", COLOR_ACCENT_RED, v -> openShredPage());
        addGridBlock(g3, "局域网私有快传", "TCP发送", "TCP", COLOR_ACCENT_PRIMARY, v -> openTcpPage());
        addGridBlock(g3, "十六进制编辑器", "文本↔HEX 互转", "HEX", COLOR_ACCENT_PURPLE, v -> openHexPage());
        addGridBlock(g3, "时间戳转换", "秒/毫秒↔日期时间", "TIME", COLOR_ACCENT_ORANGE, v -> openTimePage());
        addGridBlock(g3, "3MB 数据库抽取", "离线明文+AES加密", "DB", COLOR_ACCENT_RED, v -> openDbPage());

        addSectionHeader(root, "图像与硬件 (Image & DSP)");
        GridLayout g4 = createGrid(root);
        addGridBlock(g4, "图像滤镜工作室", "相册/反色/马赛克/素描", "IMAGE", COLOR_ACCENT_GREEN, v -> openImagePage());
       addGridBlock(g4, "DSP 降噪合成", "FIR滤波音频播放", "AUDIO", COLOR_ACCENT_GREEN, v -> openDspPage());
        scrollView.addView(root);
        setContentView(scrollView);
        loadMegaDatabase();
    }

    private LinearLayout createSubPage(String titleText, String defaultInput, String hint, boolean numeric) {
        ScrollView scrollView = new ScrollView(this);
        scrollView.setBackgroundColor(COLOR_BG);
        LinearLayout root = new LinearLayout(this);
        root.setOrientation(LinearLayout.VERTICAL);
        root.setPadding(dp(16), dp(34), dp(16), dp(85));

        addTopNav(root, titleText);

        EditText input = new EditText(this);
        input.setText(defaultInput);
        input.setHint(hint);
        input.setTextColor(COLOR_ACCENT_PRIMARY);
        input.setHintTextColor(COLOR_TEXT_SUB);
        input.setTypeface(Typeface.MONOSPACE);
        input.setPadding(dp(18), dp(18), dp(18), dp(18));
        input.setBackground(createRoundRect(COLOR_SURFACE, COLOR_SURFACE_LIGHT, 2, 20));
        if (numeric) input.setInputType(InputType.TYPE_CLASS_NUMBER);
        LinearLayout.LayoutParams lp = new LinearLayout.LayoutParams(-1, -2);
        lp.setMargins(dp(4), dp(14), dp(4), dp(16));
        input.setLayoutParams(lp);
        input.setTag("PAGE_INPUT");
        root.addView(input);

        scrollView.addView(root);
        setContentView(scrollView);
        return root;
    }

    private EditText findPageInput(LinearLayout root) {
        return root.findViewWithTag("PAGE_INPUT");
    }

    private void openBase64Page() {
        LinearLayout root = createSubPage("Base64 编解码", "Hello, Monster! 123", "输入待编码或待解码文本", false);
        EditText input = findPageInput(root);
        GridLayout grid = createGrid(root);
        addGridBlock(grid, "Base64 编码", "文本 -> Base64", "ENCODE", COLOR_ACCENT_PRIMARY,
                v -> showSmartResult("Base64 编码", base64Encode(input.getText().toString())));
        addGridBlock(grid, "Base64 解码", "Base64 -> 文本", "DECODE", COLOR_ACCENT_PURPLE, v -> {
            try {
                byte[] decoded = Base64.decode(input.getText().toString().trim(), Base64.DEFAULT);
                showSmartResult("Base64 解码", new String(decoded, StandardCharsets.UTF_8));
            } catch (Exception e) {
                Toast.makeText(this, "无效的 Base64 数据", Toast.LENGTH_SHORT).show();
            }
        });
    }

    private void openAesPage() {
        LinearLayout root = createSubPage("AES S-Box 加密", "Hello, Monster! 123", "输入待加密文本", false);
        EditText input = findPageInput(root);
        GridLayout grid = createGrid(root);
        addGridBlock(grid, "执行 AES 加密", "底层 C 查表加密", "RUN", COLOR_ACCENT_PRIMARY,
                v -> showSmartResult("AES 密文", encrypt(input.getText().toString())));
    }

    private void openHashPage(String type) {
        LinearLayout root = createSubPage(type + " 散列", "Hello, Monster! 123", "输入文本", false);
        EditText input = findPageInput(root);
        GridLayout grid = createGrid(root);
        addGridBlock(grid, "计算 " + type, "底层散列引擎", "HASH", COLOR_ACCENT_PRIMARY, v -> {
            String res = "SHA-256".equals(type) ? sha256(input.getText().toString()) : sha512(input.getText().toString());
            showSmartResult(type, res);
        });
    }

    private void openPbkdf2Page() {
        LinearLayout root = createSubPage("PBKDF2 密钥派生", "Cyberpunk_2077", "输入密码原文", false);
        EditText input = findPageInput(root);

        EditText etSalt = new EditText(this);
        etSalt.setText("geek_salt");
        etSalt.setHint("自定义盐");
        etSalt.setTextColor(COLOR_TEXT_MAIN);
        etSalt.setBackground(createRoundRect(COLOR_SURFACE, COLOR_SURFACE_LIGHT, 2, 16));
        etSalt.setPadding(dp(16), dp(14), dp(16), dp(14));
        LinearLayout.LayoutParams lp1 = new LinearLayout.LayoutParams(-1, -2);
        lp1.setMargins(dp(4), dp(4), dp(4), dp(8));
        etSalt.setLayoutParams(lp1);
        root.addView(etSalt);

        EditText etIter = new EditText(this);
        etIter.setText("10000");
        etIter.setHint("迭代次数");
        etIter.setInputType(InputType.TYPE_CLASS_NUMBER);
        etIter.setTextColor(COLOR_TEXT_MAIN);
        etIter.setBackground(createRoundRect(COLOR_SURFACE, COLOR_SURFACE_LIGHT, 2, 16));
        etIter.setPadding(dp(16), dp(14), dp(16), dp(14));
        LinearLayout.LayoutParams lp2 = new LinearLayout.LayoutParams(-1, -2);
        lp2.setMargins(dp(4), dp(0), dp(4), dp(16));
        etIter.setLayoutParams(lp2);
        root.addView(etIter);

        GridLayout grid = createGrid(root);
        addGridBlock(grid, "开始派生", "后台线程迭代计算", "KDF", COLOR_ACCENT_PRIMARY, v -> {
            String salt = etSalt.getText().toString();
            int iter = 10000;
            try { iter = Integer.parseInt(etIter.getText().toString()); } catch (Exception ignored) {}
            if (iter < 1) iter = 1;
            final int finalIter = iter;
            final String combined = input.getText().toString() + ":" + salt;

            ProgressDialog pd = createProgress("PBKDF2 迭代 " + finalIter + " 次...");
            new Thread(() -> {
                long start = System.currentTimeMillis();
                final String res = derivePassword(combined, finalIter);
                final long cost = System.currentTimeMillis() - start;
                runOnUiThread(() -> {
                    pd.dismiss();
                    showSmartResult("PBKDF2 (" + cost + "ms)", res);
                });
            }).start();
        });
    }

    private void openXorPage() {
        LinearLayout root = createSubPage("XOR 异或加密", "Hello, Monster! 123", "输入文本", false);
        EditText input = findPageInput(root);

        EditText etKey = new EditText(this);
        etKey.setText("88");
        etKey.setHint("密钥 (0-255 或字符)");
        etKey.setTextColor(COLOR_TEXT_MAIN);
        etKey.setBackground(createRoundRect(COLOR_SURFACE, COLOR_SURFACE_LIGHT, 2, 16));
        etKey.setPadding(dp(16), dp(14), dp(16), dp(14));
        LinearLayout.LayoutParams lp = new LinearLayout.LayoutParams(-1, -2);
        lp.setMargins(dp(4), dp(0), dp(4), dp(16));
        etKey.setLayoutParams(lp);
        root.addView(etKey);

        GridLayout grid = createGrid(root);
        addGridBlock(grid, "执行异或", "输出 HEX", "XOR", COLOR_ACCENT_PURPLE, v -> {
            String keyStr = etKey.getText().toString();
            int key;
            try { key = Integer.parseInt(keyStr); } catch (Exception e) { key = keyStr.isEmpty() ? 88 : keyStr.charAt(0); }
            byte[] data = input.getText().toString().getBytes(StandardCharsets.UTF_8);
            for (int i = 0; i < data.length; i++) data[i] ^= (byte) (key & 0xFF);
            showSmartResult("XOR 结果 (HEX)", bytesToHex(data));
        });
    }

    private void openRsaPage() {
        LinearLayout root = createSubPage("RSA 2048 加解密", "Hello, Monster! 123", "输入待加密文本", false);
        EditText input = findPageInput(root);
        GridLayout grid = createGrid(root);
        addGridBlock(grid, "生成密钥并测试", "公钥加密+私钥解密", "RSA", COLOR_ACCENT_PURPLE, v -> {
            final String plain = input.getText().toString();
            ProgressDialog pd = createProgress("RSA 2048 计算中...");
            new Thread(() -> {
                try {
                    KeyPairGenerator kpg = KeyPairGenerator.getInstance("RSA");
                    kpg.initialize(2048);
                    KeyPair kp = kpg.generateKeyPair();
                    PublicKey pub = kp.getPublic();
                    PrivateKey priv = kp.getPrivate();

                    Cipher encCipher = Cipher.getInstance("RSA/ECB/PKCS1Padding");
                    encCipher.init(Cipher.ENCRYPT_MODE, pub);
                    byte[] cipherBytes = encCipher.doFinal(plain.getBytes(StandardCharsets.UTF_8));

                    Cipher decCipher = Cipher.getInstance("RSA/ECB/PKCS1Padding");
                    decCipher.init(Cipher.DECRYPT_MODE, priv);
                    byte[] decBytes = decCipher.doFinal(cipherBytes);

                    String cipherB64 = Base64.encodeToString(cipherBytes, Base64.NO_WRAP);
                    String decStr = new String(decBytes, StandardCharsets.UTF_8);

                    runOnUiThread(() -> {
                        pd.dismiss();
                        showSmartResult("RSA 2048 结果", "密文(Base64):\n" + cipherB64 + "\n\n解密还原:\n" + decStr);
                    });
                } catch (Exception e) {
                    runOnUiThread(() -> {
                        pd.dismiss();
                        Toast.makeText(this, "RSA 失败: " + e.getMessage(), Toast.LENGTH_LONG).show();
                    });
                }
            }).start();
        });
    }

    private void openLz77Page() {
        LinearLayout root = createSubPage("LZ77 压缩/解压", "AAAAABBBBCCCCCCCCCCDDDA", "输入明文或压缩串", false);
        EditText input = findPageInput(root);
        GridLayout grid = createGrid(root);
        addGridBlock(grid, "LZ77 压缩", "压缩", "ZIP", COLOR_ACCENT_PURPLE,
                v -> showSmartResult("LZ77 压缩", compress(input.getText().toString())));
        addGridBlock(grid, "LZ77 解压", "还原 [距离,长度]", "UNZIP", COLOR_ACCENT_PURPLE,
                v -> showSmartResult("LZ77 解压", lz77Decompress(input.getText().toString())));
    }

    private void openCrcPage() {
        LinearLayout root = createSubPage("CRC32 计算/校验", "Hello, Monster! 123", "输入文本", false);
        EditText input = findPageInput(root);

        EditText etExpected = new EditText(this);
        etExpected.setHint("输入期望 CRC32 进行比对");
        etExpected.setTextColor(COLOR_TEXT_MAIN);
        etExpected.setBackground(createRoundRect(COLOR_SURFACE, COLOR_SURFACE_LIGHT, 2, 16));
        etExpected.setPadding(dp(16), dp(14), dp(16), dp(14));
        LinearLayout.LayoutParams lp = new LinearLayout.LayoutParams(-1, -2);
        lp.setMargins(dp(4), dp(0), dp(4), dp(16));
        etExpected.setLayoutParams(lp);
        root.addView(etExpected);

        GridLayout grid = createGrid(root);
        addGridBlock(grid, "计算 CRC32", "生成校验码", "CALC", COLOR_ACCENT_PURPLE,
                v -> showSmartResult("CRC32", crc32(input.getText().toString())));
        addGridBlock(grid, "对比校验", "与期望值比对", "VERIFY", COLOR_ACCENT_PURPLE, v -> {
            String actual = crc32(input.getText().toString());
            String expected = etExpected.getText().toString().trim();
            boolean ok = actual.equalsIgnoreCase(expected);
            showSmartResult("CRC32 校验", ok ? "✅ 一致！\n" + actual : "❌ 不一致\n实际: " + actual + "\n期望: " + expected);
        });
    }

    private void openCppPage() {
        LinearLayout root = createSubPage("C++ 重装特征分析", "Hello, Monster! 123", "输入文本", false);
        EditText input = findPageInput(root);
        GridLayout grid = createGrid(root);
        addGridBlock(grid, "多线程计算", "后台线程防 ANR", "C++", COLOR_ACCENT_PURPLE, v -> {
            final String txt = input.getText().toString();
            ProgressDialog pd = createProgress("C++ 重装引擎计算中...");
            new Thread(() -> {
                final String res = cppEncrypt(txt);
                runOnUiThread(() -> {
                    pd.dismiss();
                    showSmartResult("C++ 特征结果", res);
                });
            }).start();
        });
    }private void openHashFilePage() {
    LinearLayout root = createSubPage("文件哈希校验", "", "选择任意文件计算 CRC32 / SHA-256 / SHA-512", false);
    EditText input = findPageInput(root);
    input.setVisibility(8);

    GridLayout grid = createGrid(root);
    addGridBlock(grid, "选择文件并计算", "读取文件流计算哈希", "SELECT", COLOR_ACCENT_RED, v -> {
        Intent intent = new Intent(Intent.ACTION_GET_CONTENT);
        intent.setType("*/*");
        startActivityForResult(intent, PICK_HASH_FILE_REQUEST);
    });
}private void openDspPage() {
    LinearLayout root = createSubPage("DSP 降噪音频合成", "44100Hz FIR 滤波", "点击下方按钮播放", false);
    EditText input = findPageInput(root);
    input.setVisibility(8);

    GridLayout grid = createGrid(root);
    addGridBlock(grid, "播放滤波音频", "10万系数 FIR 降噪合成", "PLAY", COLOR_ACCENT_GREEN, v -> playFilteredAudio());
}

    private void openTcpPage() {
        LinearLayout root = createSubPage("局域网 TCP 文件快传", "127.0.0.1", "对方IP", false);
        EditText etIp = findPageInput(root);

        EditText etPort = new EditText(this);
        etPort.setText("8888");
        etPort.setHint("端口");
        etPort.setInputType(InputType.TYPE_CLASS_NUMBER);
        etPort.setTextColor(COLOR_TEXT_MAIN);
        etPort.setBackground(createRoundRect(COLOR_SURFACE, COLOR_SURFACE_LIGHT, 2, 16));
        etPort.setPadding(dp(16), dp(14), dp(16), dp(14));
        LinearLayout.LayoutParams lp1 = new LinearLayout.LayoutParams(-1, -2);
        lp1.setMargins(dp(4), dp(0), dp(4), dp(8));
        etPort.setLayoutParams(lp1);
        root.addView(etPort);

        EditText etKey = new EditText(this);
        etKey.setText("0");
        etKey.setHint("密钥(0=明文, 非0=加密)");
        etKey.setInputType(InputType.TYPE_CLASS_NUMBER);
        etKey.setTextColor(COLOR_TEXT_MAIN);
        etKey.setBackground(createRoundRect(COLOR_SURFACE, COLOR_SURFACE_LIGHT, 2, 16));
        etKey.setPadding(dp(16), dp(14), dp(16), dp(14));
        LinearLayout.LayoutParams lp2 = new LinearLayout.LayoutParams(-1, -2);
        lp2.setMargins(dp(4), dp(0), dp(4), dp(16));
        etKey.setLayoutParams(lp2);
        root.addView(etKey);

        GridLayout grid = createGrid(root);

        addGridBlock(grid, "选择文件并发送", "选择文件", "SEND", COLOR_ACCENT_PRIMARY, v -> {
            tcpIpEt = etIp;
            tcpPortEt = etPort;
            tcpKeyEt = etKey;
            Intent intent = new Intent(Intent.ACTION_OPEN_DOCUMENT);
            intent.addCategory(Intent.CATEGORY_OPENABLE);
            intent.setType("*/*");
            startActivityForResult(intent, PICK_TCP_FILE_REQUEST);
        });

        addGridBlock(grid, "接收文件", "接收文件", "RECV", COLOR_ACCENT_GREEN, v -> {
            final ProgressDialog pd = createProgress("等待对方连接...");
            new Thread(() -> {
                java.net.ServerSocket ss = null;
                java.net.Socket sock = null;
                java.io.FileOutputStream fos = null;
                try {
                    ss = new java.net.ServerSocket(8888);
                    ss.setSoTimeout(60000);
                    sock = ss.accept();
                    java.io.DataInputStream dis = new java.io.DataInputStream(sock.getInputStream());

                    int magic = dis.readInt();
                    int nameLen = dis.readInt();
                    long fileSize = dis.readLong();
                    byte[] nameBytes = new byte[nameLen];
                    dis.readFully(nameBytes);
                    String rawName = new String(nameBytes, StandardCharsets.UTF_8);
                    if (magic != 0x4D4F4E53) throw new Exception("协议不匹配");
                    final String safeName = (rawName.contains("/") || rawName.contains("\\")) ? "recv.bin" : rawName;

                    java.io.File outFile = new java.io.File(getExternalFilesDir(null), safeName);
                    fos = new java.io.FileOutputStream(outFile);

                    byte[] buf = new byte[65536];
                    long left = fileSize;
                    while (left > 0) {
                        int n = dis.read(buf, 0, (int) Math.min(buf.length, left));
                        if (n <= 0) break;
                        fos.write(buf, 0, n);
                        left -= n;
                    }
                    fos.flush();
                    final String finalPath = outFile.getAbsolutePath();
                    final long finalSize = fileSize - left;
                    runOnUiThread(() -> {
                        pd.dismiss();
                        showSmartResult("接收成功", "文件: " + safeName + "\n大小: " + finalSize + " 字节\n路径: " + finalPath);
                    });
                } catch (Exception e) {
                    runOnUiThread(() -> {
                        pd.dismiss();
                        Toast.makeText(this, "接收失败: " + e.getMessage(), Toast.LENGTH_LONG).show();
                    });
                } finally {
                    try { if (fos != null) fos.close(); } catch (Exception ignored) {}
                    try { if (sock != null) sock.close(); } catch (Exception ignored) {}
                    try { if (ss != null) ss.close(); } catch (Exception ignored) {}
                }
            }).start();
        });
    }

    private void openShredPage() {
        ScrollView scrollView = new ScrollView(this);
        scrollView.setBackgroundColor(COLOR_BG);
        LinearLayout root = new LinearLayout(this);
        root.setOrientation(LinearLayout.VERTICAL);
        root.setPadding(dp(16), dp(34), dp(16), dp(85));

        addTopNav(root, "物理文件粉碎 (DoD)");

        TextView tv = new TextView(this);
        tv.setText("DoD 5220.22-M 标准 35 次覆写(0x00/0xFF/随机)并删除，不可恢复");
        tv.setTextColor(COLOR_TEXT_SUB);
        tv.setPadding(dp(8), dp(20), dp(8), dp(20));
        root.addView(tv);

        GridLayout grid = createGrid(root);
        addGridBlock(grid, "选择文件并粉碎", "35次覆写 + 删除", "SHRED", COLOR_ACCENT_RED, v -> {
            Intent intent = new Intent(Intent.ACTION_OPEN_DOCUMENT);
            intent.addCategory(Intent.CATEGORY_OPENABLE);
            intent.setType("*/*");
            startActivityForResult(intent, PICK_SHRED_FILE_REQUEST);
        });

        scrollView.addView(root);
        setContentView(scrollView);
    }

    private void openHexPage() {
        LinearLayout root = createSubPage("十六进制编辑器", "Hello, Monster! 123", "输入文本或 HEX", false);
        EditText input = findPageInput(root);
        GridLayout grid = createGrid(root);
        addGridBlock(grid, "文本转 HEX", "UTF-8 字节转十六进制", "TO HEX", COLOR_ACCENT_PURPLE,
                v -> showSmartResult("HEX 结果", bytesToHex(input.getText().toString().getBytes(StandardCharsets.UTF_8))));
        addGridBlock(grid, "HEX 转文本", "十六进制还原文本", "TO TXT", COLOR_ACCENT_PURPLE,
                v -> showSmartResult("文本结果", hexToText(input.getText().toString())));
    }

    private void openTimePage() {
        LinearLayout root = createSubPage("时间戳转换", "1700000000", "输入时间戳或 yyyy-MM-dd HH:mm:ss", false);
        EditText input = findPageInput(root);
        GridLayout grid = createGrid(root);
        addGridBlock(grid, "自动识别转换", "时间戳↔日期", "TIME", COLOR_ACCENT_ORANGE, v -> {
            String in = input.getText().toString().trim();
            SimpleDateFormat sdf = new SimpleDateFormat("yyyy-MM-dd HH:mm:ss", Locale.CHINA);
            try {
                if (in.matches("\\d+")) {
                    long ts = Long.parseLong(in);
                    if (ts < 10000000000L) ts *= 1000L;
                    showSmartResult("时间戳 -> 日期", "时间戳: " + in + "\n日期: " + sdf.format(new Date(ts)));
                    return;
                }
                Date d = sdf.parse(in);
                if (d != null) {
                    showSmartResult("日期 -> 时间戳", "日期: " + in + "\n秒: " + (d.getTime() / 1000) + "\n毫秒: " + d.getTime());
                    return;
                }
            } catch (Exception ignored) {}
            Toast.makeText(this, "格式错误", Toast.LENGTH_SHORT).show();
        });
    }

    private void openDbPage() {
        LinearLayout root = createSubPage("3MB 离线数据库抽取", "点击下方按钮随机抽取", "数据库已加载后可抽取加密", false);
        GridLayout grid = createGrid(root);
        addGridBlock(grid, "随机抽取+AES", "明文与底层密文", "DB", COLOR_ACCENT_RED, v -> {
            if (!isDataLoaded) {
                Toast.makeText(this, "数据加载中...", Toast.LENGTH_SHORT).show();
                return;
            }
            int index = new Random().nextInt(dictionary.size());
            String raw = dictionary.get(index);
            showSmartResult("数据 ID: " + index + "\n明文: " + raw, "AES 密文:\n" + encrypt(raw));
        });
    }

    private void openImagePage() {
        ScrollView scrollView = new ScrollView(this);
        scrollView.setBackgroundColor(COLOR_BG);
        LinearLayout root = new LinearLayout(this);
        root.setOrientation(LinearLayout.VERTICAL);
        root.setPadding(dp(16), dp(34), dp(16), dp(85));

        addTopNav(root, "图像滤镜工作室");

 ImageView iv = new ImageView(this);
        iv.setLayoutParams(new LinearLayout.LayoutParams(-1, dp(340)));
        iv.setScaleType(ImageView.ScaleType.CENTER_CROP);
        iv.setBackground(createRoundRect(COLOR_SURFACE_LIGHT, Color.TRANSPARENT, 0, 18));
        if (originalBitmap == null) loadTestImage(iv);
        else iv.setImageBitmap(displayBitmap);
        root.addView(iv);

        GridLayout grid = createGrid(root);
        addGridBlock(grid, "载入相册", "选择系统图片", "PICK", COLOR_ACCENT_GREEN, v -> {
            Intent intent = new Intent(Intent.ACTION_PICK, MediaStore.Images.Media.EXTERNAL_CONTENT_URI);
            startActivityForResult(intent, PICK_IMAGE_REQUEST);
        });
        addGridBlock(grid, "赛博反色", "像素位取反", "INVERT", COLOR_ACCENT_GREEN, v -> applyImageFilter("invert", iv));
        addGridBlock(grid, "像素马赛克", "矩阵块化", "MOSAIC", COLOR_ACCENT_GREEN, v -> applyImageFilter("mosaic", iv));
        addGridBlock(grid, "底层素描", "Sobel 卷积", "SKETCH", COLOR_ACCENT_GREEN, v -> applyImageFilter("sketch", iv));
        addGridBlock(grid, "恢复原图", "还原未处理图像", "RESET", COLOR_SURFACE_LIGHT, v -> {
            if (originalBitmap != null) iv.setImageBitmap(originalBitmap);
        });

        scrollView.addView(root);
        setContentView(scrollView);
    }

    @Override
    protected void onActivityResult(int requestCode, int resultCode, Intent data) {
        super.onActivityResult(requestCode, resultCode, data);

        if (requestCode == PICK_IMAGE_REQUEST && resultCode == RESULT_OK && data != null && data.getData() != null) {
            try {
                InputStream is = getContentResolver().openInputStream(data.getData());
                originalBitmap = BitmapFactory.decodeStream(is);
                if (originalBitmap != null) {
                    displayBitmap = originalBitmap.copy(Bitmap.Config.ARGB_8888, true);
                    openImagePage();
                    Toast.makeText(this, "图片已载入", Toast.LENGTH_SHORT).show();
                }
                is.close();
            } catch (Exception e) {
                Toast.makeText(this, "图片读取失败", Toast.LENGTH_SHORT).show();
            }
        }

        if (requestCode == PICK_HASH_FILE_REQUEST && resultCode == RESULT_OK && data != null && data.getData() != null) {
            ProgressDialog pd = createProgress("正在读取文件并计算哈希...");
            new Thread(() -> {
                try {
                    byte[] bytes = readAllBytes(data.getData());
                    String hexStr = bytesToHex(bytes);
                    final String c = crc32(hexStr);
                    final String h256 = sha256(hexStr);
                    final String h512 = sha512(hexStr);
                    runOnUiThread(() -> {
                        pd.dismiss();
                        showSmartResult("文件哈希 (" + bytes.length + " 字节)",
                                "CRC32:\n" + c + "\n\nSHA-256:\n" + h256 + "\n\nSHA-512:\n" + h512);
                    });
                } catch (Exception e) {
                    runOnUiThread(() -> {
                        pd.dismiss();
                        Toast.makeText(this, "文件读取失败", Toast.LENGTH_SHORT).show();
                    });
                }
            }).start();
        }

        if (requestCode == PICK_TCP_FILE_REQUEST && resultCode == RESULT_OK && data != null && data.getData() != null) {
            final Uri uri = data.getData();
            final String ip = tcpIpEt != null ? tcpIpEt.getText().toString().trim() : "127.0.0.1";
            int p = 8888;
            try { if (tcpPortEt != null) p = Integer.parseInt(tcpPortEt.getText().toString().trim()); } catch (Exception ignored) {}
            int k = 0;
            try { if (tcpKeyEt != null) k = Integer.parseInt(tcpKeyEt.getText().toString().trim()); } catch (Exception ignored) {}
            final int port = p;
            final byte key = (byte)(k & 0xFF);

            String displayName = "file.bin";
            try (android.database.Cursor cursor = getContentResolver().query(uri, null, null, null, null)) {
                if (cursor != null && cursor.moveToFirst()) {
                    int idx = cursor.getColumnIndex(OpenableColumns.DISPLAY_NAME);
                    if (idx >= 0) displayName = cursor.getString(idx);
                }
            } catch (Exception ignored) {}
            final String fileName = displayName;

            final ProgressDialog pd = createProgress("正在发送: " + fileName);
            new Thread(() -> {
                android.os.ParcelFileDescriptor pfd = null;
                try {
                    pfd = getContentResolver().openFileDescriptor(uri, "r");
                    if (pfd == null) throw new Exception("无法打开文件");
                    int fd = pfd.getFd();
                    long size = pfd.getStatSize();
                    if (size < 0) size = 0;
                    final int res = sendTcpFileFdNamed(ip, port, fd, size, key, fileName);
                    final long finalSize = size;
                    runOnUiThread(() -> {
                        pd.dismiss();
                        showSmartResult("TCP 发送结果", res == 1 ?
                                "✅ 发送成功\n文件: " + fileName + "\n大小: " + finalSize + " 字节" :
                                "❌ 发送失败 code=" + res);
                    });
                } catch (Exception e) {
                    runOnUiThread(() -> {
                        pd.dismiss();
                        Toast.makeText(this, "发送异常: " + e.getMessage(), Toast.LENGTH_LONG).show();
                    });
                } finally {
                    if (pfd != null) try { pfd.close(); } catch (Exception ignored) {}
                }
            }).start();
        }

        if (requestCode == PICK_SHRED_FILE_REQUEST && resultCode == RESULT_OK && data != null && data.getData() != null) {
            final Uri uri = data.getData();
            final ProgressDialog pd = createProgress("正在执行 35 次物理覆写...");
            new Thread(() -> {
                android.os.ParcelFileDescriptor pfd = null;
                boolean deleted = false;
                int passes = 0;
                try {
                    pfd = getContentResolver().openFileDescriptor(uri, "rw");
                    if (pfd == null) throw new Exception("无法获取可写文件描述符");
                    int fd = pfd.getFd();
                    long size = pfd.getStatSize();
                    passes = shredFileFd(fd, size);
                    try { pfd.close(); } catch (Exception ignored) {}
                    pfd = null;

                    try { deleted = android.provider.DocumentsContract.deleteDocument(getContentResolver(), uri); } catch (Exception ignored) {}
                    if (!deleted) {
                        try { deleted = getContentResolver().delete(uri, null, null) > 0; } catch (Exception ignored) {}
                    }
                    final int finalPasses = passes;
                    final boolean finalDeleted = deleted;
                    runOnUiThread(() -> {
                        pd.dismiss();
                        showSmartResult("🔥 物理粉碎结果",
                                "覆写次数: " + finalPasses + "\n覆写状态: " + (finalPasses == 35 ? "已完成 DoD 35次" : "失败 code=" + finalPasses) +
                                "\n删除文件: " + (finalDeleted ? "✅ 已删除" : "⚠️ 已覆写但系统未允许删除该URI"));
                    });
                } catch (Exception e) {
                    runOnUiThread(() -> {
                        pd.dismiss();
                        Toast.makeText(this, "粉碎失败: " + e.getMessage(), Toast.LENGTH_LONG).show();
                    });
                } finally {
                    if (pfd != null) try { pfd.close(); } catch (Exception ignored) {}
                }
            }).start();
        }
    }

    private String lz77Decompress(String compressed) {
        if (compressed == null) return "";
        StringBuilder sb = new StringBuilder();
        int i = 0;
        while (i < compressed.length()) {
            char c = compressed.charAt(i);
            if (c == '[') {
                int end = compressed.indexOf(']', i);
                if (end > i) {
                    String inside = compressed.substring(i + 1, end);
                    String[] parts = inside.split(",");
                    if (parts.length == 2) {
                        try {
                            int dist = Integer.parseInt(parts[0]);
                            int len = Integer.parseInt(parts[1]);
                            int start = sb.length() - dist;
                            if (start >= 0) {
                                for (int k = 0; k < len; k++) sb.append(sb.charAt(start + k));
                            }
                        } catch (Exception ignored) {}
                    }
                    i = end + 1;
                    continue;
                }
            }
            sb.append(c);
            i++;
        }
        return sb.toString();
    }

    private String bytesToHex(byte[] bytes) {
        StringBuilder sb = new StringBuilder();
        for (byte b : bytes) sb.append(String.format("%02X ", b));
        return sb.toString().trim();
    }

    private String hexToText(String hex) {
        String clean = hex.replaceAll("[^0-9A-Fa-f]", "");
        if (clean.length() % 2 != 0) clean = "0" + clean;
        ByteArrayOutputStream bos = new ByteArrayOutputStream();
        for (int i = 0; i < clean.length(); i += 2) {
            bos.write(Integer.parseInt(clean.substring(i, i + 2), 16));
        }
        return new String(bos.toByteArray(), StandardCharsets.UTF_8);
    }

    private void showSmartResult(String title, String rawMsg) {
        final boolean[] isHexMode = {false};
        final String[] textMsg = {rawMsg};

        LinearLayout box = new LinearLayout(this);
        box.setOrientation(LinearLayout.VERTICAL);
        box.setPadding(dp(20), dp(10), dp(20), dp(10));

        final TextView tv = new TextView(this);
        tv.setText(rawMsg);
        tv.setTextIsSelectable(true);
        tv.setTypeface(Typeface.MONOSPACE);
        tv.setTextColor(COLOR_TEXT_MAIN);
        tv.setTextSize(14);
        box.addView(tv);

        LinearLayout row = new LinearLayout(this);
        Button btnCopy = createMiniButton("一键复制");
        btnCopy.setOnClickListener(v -> copyText(tv.getText().toString()));

        Button btnHex = createMiniButton("HEX/文本切换");
        btnHex.setOnClickListener(v -> {
            isHexMode[0] = !isHexMode[0];
            if (isHexMode[0]) tv.setText(bytesToHex(textMsg[0].getBytes(StandardCharsets.UTF_8)));
            else tv.setText(textMsg[0]);
        });

        row.addView(btnCopy);
        row.addView(btnHex);
        box.addView(row);

        new AlertDialog.Builder(this)
                .setTitle(title)
                .setView(box)
                .setPositiveButton("关闭", null)
                .show();
    }

    private void copyText(String text) {
        ClipboardManager cm = (ClipboardManager) getSystemService(Context.CLIPBOARD_SERVICE);
        if (cm != null) {
            cm.setPrimaryClip(ClipData.newPlainText("MonsterCore", text));
            Toast.makeText(this, "已复制到剪贴板", Toast.LENGTH_SHORT).show();
        }
    }

    private ProgressDialog createProgress(String msg) {
        ProgressDialog pd = new ProgressDialog(this);
        pd.setMessage(msg);
        pd.setCancelable(false);
        pd.show();
        return pd;
    }

    private byte[] readAllBytes(Uri uri) throws Exception {
    final long MAX_BYTES = 32L * 1024 * 1024;
    InputStream is = getContentResolver().openInputStream(uri);
    ByteArrayOutputStream buffer = new ByteArrayOutputStream();
    int nRead;
    byte[] chunk = new byte[8192];
    long total = 0;
    while ((nRead = is.read(chunk, 0, chunk.length)) != -1) {
        total += nRead;
        if (total > MAX_BYTES) {
            is.close();
            throw new Exception("文件过大(>32MB)");
        }
        buffer.write(chunk, 0, nRead);
    }
    is.close();
    return buffer.toByteArray();
}

    private void applyImageFilter(String type, ImageView iv) {
        if (displayBitmap == null || originalBitmap == null) {
            Toast.makeText(this, "请先载入相册图片", Toast.LENGTH_SHORT).show();
            return;
        }
        displayBitmap = originalBitmap.copy(Bitmap.Config.ARGB_8888, true);
        int w = displayBitmap.getWidth(), h = displayBitmap.getHeight();
        int[] pixels = new int[w * h];
        displayBitmap.getPixels(pixels, 0, w, 0, 0, w, h);

        if ("invert".equals(type)) invertColors(pixels, w, h);
        else if ("mosaic".equals(type)) mosaic(pixels, w, h, 30);
        else if ("sketch".equals(type)) sketch(pixels, w, h);

        displayBitmap.setPixels(pixels, 0, w, 0, 0, w, h);
        iv.setImageBitmap(displayBitmap);
    }

    private void loadMegaDatabase() {
        if (isDataLoaded) return;
        new Thread(() -> {
            try {
                InputStream is = getAssets().open("dict.txt");
                BufferedReader reader = new BufferedReader(new InputStreamReader(is));
                String line;
                while ((line = reader.readLine()) != null) dictionary.add(line);
                reader.close();
                isDataLoaded = true;
            } catch (Exception e) {}
        }).start();
    }

    private void playFilteredAudio() {
    new Thread(() -> {
        AudioTrack track = null;
        try {
            int sampleRate = 44100;
            short[] audioData = new short[sampleRate];
            for (int i = 0; i < audioData.length; i++) {
                audioData[i] = (short) ((Math.random() * 2 - 1) * 32767);
            }
            filterAudio(audioData, sampleRate);

            track = new AudioTrack.Builder()
                    .setAudioAttributes(new AudioAttributes.Builder()
                            .setUsage(AudioAttributes.USAGE_MEDIA)
                            .setContentType(AudioAttributes.CONTENT_TYPE_MUSIC).build())
                    .setAudioFormat(new AudioFormat.Builder()
                            .setEncoding(AudioFormat.ENCODING_PCM_16BIT)
                            .setSampleRate(sampleRate)
                            .setChannelMask(AudioFormat.CHANNEL_OUT_MONO).build())
                    .setTransferMode(AudioTrack.MODE_STATIC)
                    .setBufferSizeInBytes(audioData.length * 2).build();
            track.write(audioData, 0, audioData.length);
            track.play();

            final AudioTrack finalTrack = track;
            new android.os.Handler(android.os.Looper.getMainLooper()).postDelayed(() -> {
                try { finalTrack.stop(); } catch (Exception ignored) {}
                try { finalTrack.release(); } catch (Exception ignored) {}
            }, 1300);
        } catch (Throwable e) {
            if (track != null) {
                try { track.release(); } catch (Exception ignored) {}
            }
        }
    }).start();
}

    private boolean loadLibraries() {
        String[] libs = {
                "appcore", "base64", "crc32", "dspengine", "password",
                "sha1", "mytool", "imagefilter", "network", "shredder", "heavy_cpp"
        };
        boolean allSuccess = true;
        loadErrorLog = "";
        for (String lib : libs) {
            try {
                System.loadLibrary(lib);
            } catch (Throwable e) {
                allSuccess = false;
                loadErrorLog += "❌ " + lib + " : " + e.getMessage() + "\n\n";
            }
        }
        return allSuccess;
    }

    private void loadTestImage(ImageView imgView) {
        try {
            InputStream is = getAssets().open("test_image.jpg");
            originalBitmap = BitmapFactory.decodeStream(is);
            displayBitmap = originalBitmap.copy(Bitmap.Config.ARGB_8888, true);
            imgView.setImageBitmap(displayBitmap);
            is.close();
        } catch (Exception e) {}
    }

    private GridLayout createGrid(LinearLayout root) {
        GridLayout grid = new GridLayout(this);
        grid.setColumnCount(2);
        grid.setAlignmentMode(GridLayout.ALIGN_MARGINS);
        grid.setUseDefaultMargins(false);
        grid.setLayoutParams(new LinearLayout.LayoutParams(
                LinearLayout.LayoutParams.MATCH_PARENT,
                LinearLayout.LayoutParams.WRAP_CONTENT));
        root.addView(grid);
        return grid;
    }

    private void addGridBlock(GridLayout parent, String title, String subtitle, String badge,
                              int accentColor, View.OnClickListener listener) {
        int blockHeight = dp(150);

        LinearLayout block = new LinearLayout(this);
        block.setOrientation(LinearLayout.VERTICAL);
        block.setPadding(dp(14), dp(12), dp(12), dp(12));
        block.setBackground(createRoundRect(COLOR_SURFACE, adjustAlpha(accentColor, 0.45f), 2, 24));

        LinearLayout topRow = new LinearLayout(this);
        topRow.setOrientation(LinearLayout.HORIZONTAL);
        topRow.setGravity(Gravity.CENTER_VERTICAL);

        View bar = new View(this);
        LinearLayout.LayoutParams barLp = new LinearLayout.LayoutParams(dp(5), dp(15));
        bar.setLayoutParams(barLp);
        bar.setBackgroundColor(accentColor);
        topRow.addView(bar);

        TextView tvBadge = new TextView(this);
        tvBadge.setText(badge);
        tvBadge.setTextSize(10);
        tvBadge.setTypeface(Typeface.MONOSPACE, Typeface.BOLD);
        tvBadge.setTextColor(accentColor);
        LinearLayout.LayoutParams badgeLp = new LinearLayout.LayoutParams(-2, -2);
        badgeLp.setMargins(dp(8), 0, 0, 0);
        tvBadge.setLayoutParams(badgeLp);
        topRow.addView(tvBadge);
        block.addView(topRow);

        TextView tvTitle = new TextView(this);
        tvTitle.setText(title);
        tvTitle.setTextColor(COLOR_TEXT_MAIN);
        tvTitle.setTextSize(14);
        tvTitle.setTypeface(Typeface.SANS_SERIF, Typeface.BOLD);
        tvTitle.setPadding(0, dp(8), 0, dp(4));
        block.addView(tvTitle);

        TextView tvSub = new TextView(this);
        tvSub.setText(subtitle);
        tvSub.setTextColor(COLOR_TEXT_SUB);
        tvSub.setTextSize(10);
        tvSub.setMaxLines(2);
        block.addView(tvSub);

        GridLayout.LayoutParams lp = new GridLayout.LayoutParams();
        lp.width = 0;
        lp.height = blockHeight;
        lp.columnSpec = GridLayout.spec(GridLayout.UNDEFINED, 1, 1f);
        lp.setMargins(dp(5), dp(5), dp(5), dp(5));
        block.setLayoutParams(lp);

        if (listener != null) {
            block.setClickable(true);
            block.setOnClickListener(listener);
        }
        parent.addView(block);
    }

    private void addSectionHeader(LinearLayout root, String title) {
        TextView tv = new TextView(this);
        tv.setText(title.toUpperCase());
        tv.setTextColor(COLOR_TEXT_SUB);
        tv.setTextSize(11);
        tv.setLetterSpacing(0.12f);
        tv.setTypeface(Typeface.SANS_SERIF, Typeface.BOLD);
        tv.setPadding(dp(8), dp(26), 0, dp(8));
        root.addView(tv);
    }private View createBackButton(final String titleText) {
    View v = new View(this) {
        @Override
        protected void onDraw(Canvas canvas) {
            super.onDraw(canvas);
            float w = getWidth(), h = getHeight();
            float cx = w / 2f, cy = h / 2f;
            float s = Math.min(w, h);

            float left = cx - s * 0.24f;
            float right = cx + s * 0.24f;
            float wingX = left + s * 0.20f;
            float wingY = s * 0.24f;
            float halfH = s * 0.08f;

            Path path = new Path();
            path.moveTo(left, cy);
            path.lineTo(wingX, cy - wingY);
            path.lineTo(wingX, cy - halfH);
            path.lineTo(right, cy - halfH);
            path.lineTo(right, cy + halfH);
            path.lineTo(wingX, cy + halfH);
            path.lineTo(wingX, cy + wingY);
            path.close();

            Paint p = new Paint(Paint.ANTI_ALIAS_FLAG);
            p.setColor(COLOR_TEXT_MAIN);
            p.setStyle(Paint.Style.FILL);
            p.setStrokeWidth(dp(2));
            p.setStrokeJoin(Paint.Join.ROUND);
            p.setStrokeCap(Paint.Cap.ROUND);
            canvas.drawPath(path, p);
        }
    };
    v.setClickable(true);
    v.setOnClickListener(view -> {
        navBack = true;
        if ("功能中心".equals(titleText) || "设置".equals(titleText)) showHomeScreen();
        else showDashboard();
    });
    return v;
}
    private void addTopNav(LinearLayout root, String titleText) {
        LinearLayout nav = new LinearLayout(this);
        nav.setGravity(Gravity.CENTER_VERTICAL);
        View btnBack = createBackButton(titleText);
LinearLayout.LayoutParams backLp = new LinearLayout.LayoutParams(dp(42), dp(42));
backLp.setMargins(0, 0, dp(8), 0);
btnBack.setLayoutParams(backLp);
nav.addView(btnBack);

        TextView title = new TextView(this);
        title.setText(titleText);
        title.setTextSize(24);
        title.setTextColor(COLOR_TEXT_MAIN);
        title.setTypeface(Typeface.SANS_SERIF, Typeface.BOLD);
        nav.addView(title);
        root.addView(nav);
    }

    private Button createPremiumButton(String text, int bgColor) {
        Button btn = new Button(this);
        btn.setText(text);
        btn.setTextSize(14);
        btn.setTextColor(Color.WHITE);
        btn.setTypeface(Typeface.MONOSPACE, Typeface.BOLD);
        GradientDrawable shape = new GradientDrawable(GradientDrawable.Orientation.TOP_BOTTOM,
                new int[]{bgColor, adjustAlpha(bgColor, 0.8f)});
        shape.setCornerRadius(dp(30));
        RippleDrawable ripple = new RippleDrawable(ColorStateList.valueOf(adjustAlpha(Color.WHITE, 0.3f)), shape, null);
        btn.setBackground(ripple);
        btn.setLayoutParams(new LinearLayout.LayoutParams(-1, dp(125)));
        btn.setStateListAnimator(null);
        return btn;
    }

    private Button createMiniButton(String text) {
        Button btn = new Button(this);
        btn.setText(text);
        btn.setTextSize(12);
        btn.setTextColor(COLOR_TEXT_MAIN);
        btn.setBackground(createRoundRect(COLOR_SURFACE_LIGHT, Color.TRANSPARENT, 0, 16));
        btn.setStateListAnimator(null);
        LinearLayout.LayoutParams p = new LinearLayout.LayoutParams(0, dp(85), 1f);
        p.setMargins(dp(4), dp(8), dp(4), 0);
        btn.setLayoutParams(p);
        return btn;
    }

    private GradientDrawable createRoundRect(int fillColor, int strokeColor, int strokeWidth, int radiusDp) {
        GradientDrawable shape = new GradientDrawable();
        shape.setShape(GradientDrawable.RECTANGLE);
        shape.setColor(fillColor);
        shape.setCornerRadius(dp(radiusDp));
        if (strokeWidth > 0) shape.setStroke(strokeWidth, strokeColor);
        return shape;
    }

    private int adjustAlpha(int color, float factor) {
        int alpha = Math.round(Color.alpha(color) * factor);
        return Color.argb(alpha, Color.red(color), Color.green(color), Color.blue(color));
    }

    private int dp(int v) {
        return (int) (v * getResources().getDisplayMetrics().density);
    }
}