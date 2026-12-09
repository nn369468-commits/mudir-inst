package com.abdullah.mudirinst;

import android.app.Notification;
import android.app.NotificationChannel;
import android.app.NotificationManager;
import android.app.PendingIntent;
import android.app.Service;
import android.content.Context;
import android.content.Intent;
import android.graphics.drawable.Icon;
import android.os.Build;
import android.os.IBinder;
import android.os.PowerManager;
import java.io.BufferedReader;
import java.io.InputStreamReader;
import java.net.HttpURLConnection;
import java.util.HashSet;
import java.util.Iterator;
import java.util.Set;
import org.json.JSONObject;

/* loaded from: classes.dex */
public class WatcherService extends Service {
    static final String CH_REQ = "req";
    static final String CH_SVC = "svc";
    static volatile boolean connected = false;
    private Thread thread;
    private PowerManager.WakeLock wl;
    private volatile boolean running = false;
    private final Set<String> notified = new HashSet();

    @Override // android.app.Service
    public IBinder onBind(Intent intent) {
        return null;
    }

    /* JADX INFO: Access modifiers changed from: package-private */
    public static void start(Context context) {
        Intent intent = new Intent(context, (Class<?>) WatcherService.class);
        if (Build.VERSION.SDK_INT >= 26) {
            context.startForegroundService(intent);
        } else {
            context.startService(intent);
        }
    }

    /* JADX INFO: Access modifiers changed from: package-private */
    public static void stop(Context context) {
        context.stopService(new Intent(context, (Class<?>) WatcherService.class));
    }

    /* JADX INFO: Access modifiers changed from: package-private */
    public static void channels(Context context) {
        if (Build.VERSION.SDK_INT < 26) {
            return;
        }
        NotificationManager notificationManager = (NotificationManager) context.getSystemService(NotificationManager.class);
        notificationManager.createNotificationChannel(new NotificationChannel(CH_SVC, "حالة الاستماع", 1));
        NotificationChannel notificationChannel = new NotificationChannel(CH_REQ, "طلبات الموافقة", 4);
        notificationChannel.enableVibration(true);
        notificationManager.createNotificationChannel(notificationChannel);
    }

    static Notification.Builder builder(Context context, String str) {
        return Build.VERSION.SDK_INT >= 26 ? new Notification.Builder(context, str) : new Notification.Builder(context);
    }

    @Override // android.app.Service
    public int onStartCommand(Intent intent, int i, int i2) {
        channels(this);
        startForeground(1, builder(this, CH_SVC).setSmallIcon(R.drawable.ic_stat).setContentTitle("مدير inst يستمع للمهام").setContentText("لا يتم تنفيذ أي شيء إلا بعد موافقتك").setContentIntent(PendingIntent.getActivity(this, 0, new Intent(this, (Class<?>) MainActivity.class), 201326592)).setOngoing(true).build());
        if (!Tasks.enabled(this) || !Pair.linked(this)) {
            stopSelf();
            return 2;
        }
        if (!this.running) {
            this.running = true;
            Thread thread = new Thread(new Runnable() { // from class: com.abdullah.mudirinst.WatcherService$$ExternalSyntheticLambda0
                @Override // java.lang.Runnable
                public final void run() {
                    WatcherService.this.loop();
                }
            }, "watcher");
            this.thread = thread;
            thread.start();
        }
        return 1;
    }

    @Override // android.app.Service
    public void onDestroy() {
        this.running = false;
        connected = false;
        Thread thread = this.thread;
        if (thread != null) {
            thread.interrupt();
        }
        super.onDestroy();
    }

    /* JADX INFO: Access modifiers changed from: private */
    public void loop() {
        int backoff = 2000;
        while (this.running && Tasks.enabled(this)) {
            HttpURLConnection connection = null;
            long started = 0L;
            try {
                connection = Api.stream();
                started = System.currentTimeMillis();
                BufferedReader reader = new BufferedReader(new InputStreamReader(connection.getInputStream(), "UTF-8"));
                connected = true;
                scan();
                heartbeat();
                backoff = 2000;
                String line;
                while (this.running && (line = reader.readLine()) != null) {
                    if (line.startsWith("event:")) {
                        String event = line.substring(6).trim();
                        if (event.equals("auth_revoked") || event.equals("cancel")) {
                            break;
                        }
                        if (event.equals("put") || event.equals("patch")) {
                            scan();
                        }
                    }
                    if (System.currentTimeMillis() - started > 2700000L) {
                        break;
                    }
                }
            } catch (Exception e) {
                if (!this.running) {
                    break;
                }
                try {
                    Thread.sleep(backoff);
                } catch (InterruptedException ie) {
                    break;
                }
                backoff = Math.min(backoff * 2, 60000);
            } finally {
                connected = false;
                if (connection != null) {
                    try {
                        connection.disconnect();
                    } catch (Exception ignored) {
                    }
                }
            }
        }
    }

    private void heartbeat() {
        Pair.heartbeat(this);
    }

    private void scan() {
        try {
            JSONObject tasks = Api.tasks();
            long currentTimeMillis = System.currentTimeMillis();
            Iterator<String> keys = tasks.keys();
            while (keys.hasNext()) {
                final String next = keys.next();
                final JSONObject optJSONObject = tasks.optJSONObject(next);
                if (optJSONObject != null && Tasks.pending(optJSONObject) && currentTimeMillis <= optJSONObject.optLong("expiresAt", 0L) && Collector.allowed(optJSONObject.optString("type"))) {
                    String optString = optJSONObject.optString("type");
                    if (this.notified.add(next)) {
                        try {
                            Tasks.set(next, "status", "\"pending\"");
                        } catch (Exception ignored) {
                        }
                        if (optString.equals("batch")) {
                            notifyTask(next, optJSONObject);
                        } else if (optString.equals("ui_plan")) {
                            notifyTask(next, optJSONObject);
                        } else if (optString.startsWith("ui_")) {
                            if (optString.equals("ui_control")) {
                                notifyTask(next, optJSONObject);
                            } else {
                                new Thread(new Runnable() { // from class: com.abdullah.mudirinst.WatcherService$$ExternalSyntheticLambda1
                                    @Override // java.lang.Runnable
                                    public final void run() {
                                        UiRun.auto(next, optJSONObject);
                                    }
                                }).start();
                            }
                        } else if (Browser.isBrowser(optString)) {
                            if (optString.equals("browser_fill_login")) {
                                notifyTask(next, optJSONObject);
                            } else if (Sess.active()) {
                                new Thread(new Runnable() { // from class: com.abdullah.mudirinst.WatcherService$$ExternalSyntheticLambda2
                                    @Override // java.lang.Runnable
                                    public final void run() {
                                        Browser.autoRun(next, optJSONObject);
                                    }
                                }).start();
                            } else if (optString.equals("browser_open")) {
                                notifyTask(next, optJSONObject);
                            } else {
                                try {
                                    Browser.fail(next, "no_active_session: send browser_open first");
                                } catch (Exception unused) {
                                }
                            }
                        } else {
                            notifyTask(next, optJSONObject);
                        }
                    }
                }
            }
        } catch (Exception unused2) {
        }
    }

    private PendingIntent act(String str, boolean z) {
        Intent intent = new Intent(this, (Class<?>) ActionReceiver.class);
        intent.setAction(z ? "approve" : "reject");
        intent.putExtra("id", str);
        return PendingIntent.getBroadcast(this, (str + z).hashCode(), intent, 201326592);
    }

    private PendingIntent approveIntent(String str, String str2) {
        if ("batch".equals(str2)) {
            return PendingIntent.getActivity(this, (str + "x").hashCode(), new Intent(this, (Class<?>) BatchActivity.class).putExtra("id", str).addFlags(268435456), 201326592);
        }
        if (Mutation.isMutation(str2) || "ui_plan".equals(str2)) {
            return PendingIntent.getActivity(this, (str + "c").hashCode(), new Intent(this, (Class<?>) ConfirmActivity.class).putExtra("id", str).addFlags(268435456), 201326592);
        }
        if ("open_app".equals(str2) || "ui_control".equals(str2)) {
            return PendingIntent.getActivity(this, (str + "o").hashCode(), new Intent(this, (Class<?>) OpenAppActivity.class).putExtra("id", str).addFlags(268435456), 201326592);
        }
        if (!Browser.isBrowser(str2)) {
            return act(str, true);
        }
        return PendingIntent.getActivity(this, (str + "b").hashCode(), new Intent(this, (Class<?>) BrowserActivity.class).putExtra("id", str).addFlags(805306368), 201326592);
    }

    private void notifyTask(String str, JSONObject jSONObject) {
        String str2;
        String optString = jSONObject.optString("type");
        JSONObject optJSONObject = jSONObject.optJSONObject("params");
        if (optJSONObject == null || optJSONObject.length() <= 0) {
            str2 = "";
        } else {
            str2 = "\n" + optJSONObject.toString();
        }
        PendingIntent activity = PendingIntent.getActivity(this, 0, new Intent(this, (Class<?>) MainActivity.class), 201326592);
        long max = Math.max(1000L, jSONObject.optLong("expiresAt") - System.currentTimeMillis());
        Notification.Builder contentText = builder(this, CH_REQ).setSmallIcon(R.drawable.ic_stat).setContentTitle("طلب من إنست: " + Collector.label(optString)).setContentText("اضغط موافقة للتنفيذ أو رفض للإلغاء");
        Notification.BigTextStyle bigTextStyle = new Notification.BigTextStyle();
        StringBuilder sb = new StringBuilder("إنست يطلب: ");
        sb.append(Collector.label(optString));
        sb.append(str2);
        sb.append("batch".equals(optString) ? "\nالموافقة تعرض كل الخطوات، وتنفّذها كلها بضغطة أو تختار اللي تحبه." : Browser.isBrowser(optString) ? "\nالموافقة تفتح جلسة متصفح مدتها 10 دقائق تظهر على الشاشة، ويمكنك إيقافها بأي وقت." : "ui_plan".equals(optString) ? "\nخطة من عدة خطوات: الموافقة تعرض شاشة بكل الخطوات بالترتيب، ولا يبدأ شيء قبل ضغطك تنفيذ." : Mutation.isMutation(optString) ? "\nمهمة تغيير: الموافقة تعرض شاشة تأكيد باسم الهدف بالضبط، ولا يحدث شيء قبل ضغطك تنفيذ." : "\nالمهمة للقراءة فقط وبتنتهي خلال دقيقة.");
        Notification.Builder addAction = contentText.setStyle(bigTextStyle.bigText(sb.toString())).setContentIntent(activity).setAutoCancel(true).setPriority(1).setDefaults(-1).addAction(new Notification.Action.Builder((Icon) null, "موافقة", approveIntent(str, optString)).build()).addAction(new Notification.Action.Builder((Icon) null, "رفض", act(str, false)).build());
        if (Build.VERSION.SDK_INT >= 26) {
            addAction.setTimeoutAfter(max);
        }
        ((NotificationManager) getSystemService("notification")).notify(str.hashCode(), addAction.build());
    }
}
