package com.abdullah.mudirinst;

import android.app.Activity;
import android.content.ClipData;
import android.content.ClipboardManager;
import android.content.Context;
import android.graphics.Color;
import android.os.Bundle;
import android.os.Handler;
import android.os.Looper;
import android.view.View;
import android.widget.Button;
import android.widget.EditText;
import android.widget.LinearLayout;
import android.widget.ScrollView;
import android.widget.TextView;
import org.json.JSONObject;

/** إعدادات الباكند: بلوك من إنست صاحب الحساب، بيتحقق منه قبل الحفظ، وفيه رجوع بضغطة. */
public class BackendActivity extends Activity {
    private final Handler h = new Handler(Looper.getMainLooper());
    private EditText input;
    private EditText owner;
    private TextView status;
    private TextView current;
    private Button apply;
    private Button revert;

    @Override
    protected void onCreate(Bundle bundle) {
        super.onCreate(bundle);
        Api.init(this);
        getWindow().setStatusBarColor(Color.BLACK);
        ScrollView scroll = new ScrollView(this);
        scroll.setBackgroundColor(Color.BLACK);
        scroll.setLayoutDirection(1);
        LinearLayout root = new LinearLayout(this);
        root.setOrientation(1);
        root.setPadding(Ui.dp(this, 16), Ui.dp(this, 32), Ui.dp(this, 16), Ui.dp(this, 32));
        scroll.addView(root);
        setContentView(scroll);

        root.addView(Ui.tv(this, "إعدادات الباكند", 24, Ui.TXT, true));
        TextView sub = Ui.tv(this, "لو إنست صاحب الحساب بعتلك بلوك إعدادات، الصقه هنا. من غير بلوك التطبيق شغال على الإعدادات الافتراضية زي ما هو.", 14, Ui.MUTED, false);
        sub.setPadding(0, Ui.dp(this, 4), 0, Ui.dp(this, 20));
        root.addView(sub);

        LinearLayout card = Ui.card(this);
        this.current = Ui.tv(this, "", 14, Ui.MUTED, false);
        card.addView(this.current);
        root.addView(card);

        LinearLayout ownCard = Ui.card(this);
        ownCard.addView(Ui.tv(this, "uid حساب المالك (اختياري)", 14, Ui.TXT, true));
        TextView ownHint = Ui.tv(this, "لو المساعد بيقرا نتايج الأوامر من /res، حط هنا uid حساب المالك، وهو بيتحط لوحده جوه القواعد اللي زرار «انسخ القواعد» بينسخها.", 12, Ui.MUTED, false);
        ownHint.setPadding(0, Ui.dp(this, 4), 0, Ui.dp(this, 8));
        ownCard.addView(ownHint);
        this.owner = new EditText(this);
        this.owner.setHint("مثال: MSJoNj1ip9Ob4Kec6kfyem4Tym53");
        this.owner.setTextColor(Ui.TXT);
        this.owner.setHintTextColor(Ui.MUTED);
        this.owner.setBackgroundColor(Color.parseColor("#141414"));
        this.owner.setTextSize(13);
        this.owner.setSingleLine(true);
        this.owner.setGravity(3);
        this.owner.setPadding(Ui.dp(this, 10), Ui.dp(this, 10), Ui.dp(this, 10), Ui.dp(this, 10));
        this.owner.setText(Cfg.ownerUid(this));
        ownCard.addView(this.owner);
        LinearLayout.LayoutParams lpOwn = new LinearLayout.LayoutParams(-1, -2);
        lpOwn.setMargins(0, Ui.dp(this, 10), 0, Ui.dp(this, 10));
        root.addView(ownCard, lpOwn);

        LinearLayout row = new LinearLayout(this);
        row.setOrientation(0);
        Button bRules = Ui.btn(this, "انسخ القواعد", Ui.S1, Ui.TXT);
        Button bScript = Ui.btn(this, "انسخ السكربت", Ui.S1, Ui.TXT);
        LinearLayout.LayoutParams half = new LinearLayout.LayoutParams(0, Ui.dp(this, 48), 1f);
        half.setMargins(0, 0, Ui.dp(this, 6), 0);
        LinearLayout.LayoutParams half2 = new LinearLayout.LayoutParams(0, Ui.dp(this, 48), 1f);
        row.addView(bRules, half);
        row.addView(bScript, half2);
        root.addView(row, new LinearLayout.LayoutParams(-1, -2));
        bRules.setOnClickListener(new View.OnClickListener() {
            @Override
            public void onClick(View view) {
                String uid = owner.getText().toString();
                Cfg.setOwnerUid(BackendActivity.this, uid);
                copy("القواعد", Bridge.rules(uid));
            }
        });
        bScript.setOnClickListener(new View.OnClickListener() {
            @Override
            public void onClick(View view) {
                copy("السكربت", Bridge.SCRIPT);
            }
        });

        this.input = new EditText(this);
        this.input.setHint("MUDIRCFG\n db=...\n key=...\n cmd=...");
        this.input.setTextColor(Ui.TXT);
        this.input.setHintTextColor(Ui.MUTED);
        this.input.setBackgroundColor(Color.parseColor("#141414"));
        this.input.setTextSize(13);
        this.input.setMinLines(6);
        this.input.setGravity(3);
        this.input.setPadding(Ui.dp(this, 10), Ui.dp(this, 10), Ui.dp(this, 10), Ui.dp(this, 10));
        LinearLayout.LayoutParams lpIn = new LinearLayout.LayoutParams(-1, -2);
        lpIn.setMargins(0, Ui.dp(this, 8), 0, Ui.dp(this, 12));
        root.addView(this.input, lpIn);

        this.apply = Ui.btn(this, "تحقق واحفظ", Ui.S1, Ui.TXT);
        root.addView(this.apply, new LinearLayout.LayoutParams(-1, Ui.dp(this, 48)));
        this.apply.setOnClickListener(new View.OnClickListener() {
            @Override
            public void onClick(View view) {
                check();
            }
        });

        this.revert = Ui.btn(this, "رجوع للإعدادات القديمة", Ui.RED, Ui.TXT);
        LinearLayout.LayoutParams lp2 = new LinearLayout.LayoutParams(-1, Ui.dp(this, 48));
        lp2.setMargins(0, Ui.dp(this, 10), 0, 0);
        root.addView(this.revert, lp2);
        this.revert.setOnClickListener(new View.OnClickListener() {
            @Override
            public void onClick(View view) {
                back();
            }
        });

        this.status = Ui.tv(this, "", 15, Ui.TXT, false);
        this.status.setPadding(0, Ui.dp(this, 16), 0, 0);
        root.addView(this.status);
    }

    @Override
    protected void onResume() {
        super.onResume();
        render();
    }

    private void render() {
        String line = Cfg.custom(this)
                ? "القاعدة الحالية: " + Cfg.db(this)
                : "القاعدة الحالية: الافتراضية";
        String cmd = Cfg.cmd(this);
        if (!cmd.isEmpty()) {
            line = line + "\nرابط الأوامر: " + cmd;
        }
        this.current.setText(line);
        this.revert.setEnabled(Cfg.prev(this) != null);
    }

    private void say(String text, int color) {
        this.status.setTextColor(color);
        this.status.setText(text);
    }

    /** البلوك: أسطر key=value، وأول سطر MUDIRCFG اختياري. */
    private JSONObject parse(String text) throws Exception {
        if (text == null || text.trim().isEmpty()) {
            throw new Exception("الصق البلوك الأول");
        }
        JSONObject o = new JSONObject();
        String[] lines = text.replace("\r", "").split("\n");
        for (int i = 0; i < lines.length; i++) {
            String line = lines[i].trim().replace("\u200f", "").replace("\u200e", "");
            int at = line.indexOf('=');
            if (at <= 0) {
                continue;
            }
            String k = line.substring(0, at).trim().toLowerCase();
            String v = line.substring(at + 1).trim();
            if (k.equals("db") || k.equals("key") || k.equals("cmd") || k.equals("dev") || k.equals("fp")) {
                o.put(k, v);
            }
        }
        String db = o.optString("db");
        if (!db.startsWith("https://") || !(db.contains("firebaseio.com") || db.contains("firebasedatabase.app"))) {
            throw new Exception("رابط القاعدة ناقص أو غلط");
        }
        if (o.optString("key").isEmpty()) {
            throw new Exception("مفتاح الويب ناقص");
        }
        return o;
    }

    private void check() {
        final String text = this.input.getText().toString();
        final JSONObject cfg;
        try {
            cfg = parse(text);
        } catch (Exception e) {
            say(e.getMessage(), Ui.RED);
            return;
        }
        say("بجرب الاتصال بالقاعدة الجديدة...", Ui.MUTED);
        this.apply.setEnabled(false);
        new Thread(new Runnable() {
            @Override
            public void run() {
                String error = null;
                String note = "";
                JSONObject prev = Cfg.snapshot(BackendActivity.this);
                Cfg.write(BackendActivity.this, cfg);
                try {
                    String uid = Auth.uid(BackendActivity.this);
                    String probe = String.valueOf(System.currentTimeMillis());
                    Net.patch(BackendActivity.this, "/pub/" + uid, "{\"probe\":" + probe + "}");
                    String back = Net.get(BackendActivity.this, "/pub/" + uid + "/probe").trim();
                    if (!probe.equals(back)) {
                        throw new Exception("القاعدة ردت " + back + "، غالبًا القواعد مش متظبطة");
                    }
                    Cfg.savePrev(BackendActivity.this, prev);
                    try {
                        if (!Pair.pairToken(BackendActivity.this).isEmpty()) {
                            Pair.acceptKey(BackendActivity.this, "");
                            note = " واتربط تاني على القاعدة الجديدة.";
                        }
                    } catch (Exception e2) {
                        note = " الربط محتاج «كود جديد» وربط.";
                    }
                } catch (Exception e) {
                    Cfg.restore(BackendActivity.this, prev);
                    String m = e.getMessage();
                    error = "مش اتحفظ. " + (m == null ? e.toString() : m);
                }
                final String fe = error;
                final String fn = note;
                h.post(new Runnable() {
                    @Override
                    public void run() {
                        apply.setEnabled(true);
                        render();
                        if (fe != null) {
                            say(fe, Ui.RED);
                        } else {
                            say("تم. الباكند اتحقق واتحفظ." + fn, Ui.S1);
                        }
                    }
                });
            }
        }).start();
    }

    private void back() {
        JSONObject prev = Cfg.prev(this);
        if (prev == null) {
            say("مفيش إعدادات قديمة محفوظة", Ui.RED);
            return;
        }
        Cfg.restore(this, prev);
        Cfg.savePrev(this, null);
        render();
        say("رجعت للإعدادات القديمة زي ما كانت.", Ui.S1);
    }

    private void copy(String label, String text) {
        try {
            ClipboardManager cm = (ClipboardManager) getSystemService(Context.CLIPBOARD_SERVICE);
            cm.setPrimaryClip(ClipData.newPlainText("mudir", text));
            say("اتنسخ " + label + " (" + text.length() + " حرف)", Ui.S1);
        } catch (Exception e) {
            say("النسخ فشل: " + e.getMessage(), Ui.RED);
        }
    }
}
