package com.abdullah.mudirinst;

import android.app.ActivityManager;
import android.content.Context;
import android.content.Intent;
import android.content.IntentFilter;
import android.content.pm.ApplicationInfo;
import android.content.pm.PackageInfo;
import android.content.pm.PackageManager;
import android.content.pm.ResolveInfo;
import android.media.AudioAttributes;
import android.media.Ringtone;
import android.media.RingtoneManager;
import android.net.ConnectivityManager;
import android.net.DhcpInfo;
import android.net.LinkAddress;
import android.net.LinkProperties;
import android.net.Network;
import android.net.NetworkCapabilities;
import android.net.TransportInfo;
import android.net.Uri;
import android.net.wifi.ScanResult;
import android.net.wifi.WifiInfo;
import android.net.wifi.WifiManager;
import android.os.BatteryManager;
import android.os.Build;
import android.os.Environment;
import android.os.PowerManager;
import android.os.StatFs;
import android.os.SystemClock;
import android.provider.Settings;
import android.util.DisplayMetrics;
import java.io.File;
import java.io.InputStream;
import java.net.HttpURLConnection;
import java.net.InetAddress;
import java.net.URL;
import java.text.SimpleDateFormat;
import java.util.Arrays;
import java.util.Collection;
import java.util.Collections;
import java.util.Comparator;
import java.util.Date;
import java.util.HashSet;
import java.util.Iterator;
import java.util.List;
import java.util.Locale;
import java.util.TimeZone;
import java.util.concurrent.CountDownLatch;
import java.util.concurrent.TimeUnit;
import org.json.JSONArray;
import org.json.JSONObject;

/* JADX INFO: Access modifiers changed from: package-private */
/* loaded from: classes.dex */
public final class Collector {
    static final String[] TYPES = {"batch", "wifi", "battery", "storage", "memory", "network", "internet", "device", "apps", "app_info", "browsers", "open_app", "ui_control", "ui_read", "ui_tap", "ui_type", "ui_scroll", "ui_back", "ui_screenshot", "ui_close", "browser_open", "browser_fill_login", "browser_save_login", "browser_read", "browser_click", "browser_type", "browser_scroll", "browser_screenshot", "browser_back", "browser_close", "storage_full", "big_files", "files_list", "write_file", "apps_storage", "perms_report", "delete_file", "move_file", "uninstall_app", "set_brightness", "set_screen_timeout", "set_ringer", "set_volume", "ring_phone", "ui_plan", "ui_act", "app_log"};
    static final SimpleDateFormat DF = new SimpleDateFormat("yyyy-MM-dd HH:mm", Locale.US);

    Collector() {
    }

    /* JADX INFO: Access modifiers changed from: package-private */
    public static String label(String str) {
        if ("batch".equals(str)) {
            return "عدة عمليات";
        }
        str.hashCode();
        char c = 65535;
        switch (str.hashCode()) {
            case -1884274053:
                if (str.equals("storage")) {
                    c = 0;
                    break;
                }
                break;
            case -1596743322:
                if (str.equals("files_list")) {
                    c = 1;
                    break;
                }
                break;
            case -1519495759:
                if (str.equals("browser_click")) {
                    c = 2;
                    break;
                }
                break;
            case -1519489503:
                if (str.equals("browser_close")) {
                    c = 3;
                    break;
                }
                break;
            case -1518526034:
                if (str.equals("apps_storage")) {
                    c = 4;
                    break;
                }
                break;
            case -1335157162:
                if (str.equals("device")) {
                    c = 5;
                    break;
                }
                break;
            case -1208379046:
                if (str.equals("set_ringer")) {
                    c = 6;
                    break;
                }
                break;
            case -1122239600:
                if (str.equals("delete_file")) {
                    c = 7;
                    break;
                }
                break;
            case -1088367209:
                if (str.equals("set_volume")) {
                    c = '\b';
                    break;
                }
                break;
            case -1077756671:
                if (str.equals("memory")) {
                    c = '\t';
                    break;
                }
                break;
            case -906492200:
                if (str.equals("ui_scroll")) {
                    c = '\n';
                    break;
                }
                break;
            case -845460377:
                if (str.equals("ui_act")) {
                    c = 11;
                    break;
                }
                break;
            case -845442184:
                if (str.equals("ui_tap")) {
                    c = '\f';
                    break;
                }
                break;
            case -805334716:
                if (str.equals("uninstall_app")) {
                    c = '\r';
                    break;
                }
                break;
            case -736489331:
                if (str.equals("ui_close")) {
                    c = 14;
                    break;
                }
                break;
            case -636524068:
                if (str.equals("write_file")) {
                    c = 15;
                    break;
                }
                break;
            case -504325460:
                if (str.equals("open_app")) {
                    c = 16;
                    break;
                }
                break;
            case -497702389:
                if (str.equals("set_screen_timeout")) {
                    c = 17;
                    break;
                }
                break;
            case -466245923:
                if (str.equals("browser_screenshot")) {
                    c = 18;
                    break;
                }
                break;
            case -439440462:
                if (str.equals("ui_back")) {
                    c = 19;
                    break;
                }
                break;
            case -439012876:
                if (str.equals("ui_plan")) {
                    c = 20;
                    break;
                }
                break;
            case -438960031:
                if (str.equals("ui_read")) {
                    c = 21;
                    break;
                }
                break;
            case -438880763:
                if (str.equals("ui_type")) {
                    c = 22;
                    break;
                }
                break;
            case -331239923:
                if (str.equals("battery")) {
                    c = 23;
                    break;
                }
                break;
            case -289473756:
                if (str.equals("browser_fill_login")) {
                    c = 24;
                    break;
                }
                break;
            case 3000946:
                if (str.equals("apps")) {
                    c = 25;
                    break;
                }
                break;
            case 3649301:
                if (str.equals("wifi")) {
                    c = 26;
                    break;
                }
                break;
            case 384186955:
                if (str.equals("browsers")) {
                    c = 27;
                    break;
                }
                break;
            case 430833008:
                if (str.equals("perms_report")) {
                    c = 28;
                    break;
                }
                break;
            case 570410817:
                if (str.equals("internet")) {
                    c = 29;
                    break;
                }
                break;
            case 590306244:
                if (str.equals("browser_scroll")) {
                    c = 30;
                    break;
                }
                break;
            case 748725919:
                if (str.equals("ring_phone")) {
                    c = 31;
                    break;
                }
                break;
            case 897052115:
                if (str.equals("storage_full")) {
                    c = ' ';
                    break;
                }
                break;
            case 988366514:
                if (str.equals("ui_control")) {
                    c = '!';
                    break;
                }
                break;
            case 1068051754:
                if (str.equals("move_file")) {
                    c = '\"';
                    break;
                }
                break;
            case 1167511564:
                if (str.equals("app_info")) {
                    c = '#';
                    break;
                }
                break;
            case 1310382712:
                if (str.equals("big_files")) {
                    c = '$';
                    break;
                }
                break;
            case 1372235761:
                if (str.equals("ui_screenshot")) {
                    c = '%';
                    break;
                }
                break;
            case 1752058782:
                if (str.equals("browser_back")) {
                    c = '&';
                    break;
                }
                break;
            case 1752460545:
                if (str.equals("browser_open")) {
                    c = '\'';
                    break;
                }
                break;
            case 1752539213:
                if (str.equals("browser_read")) {
                    c = '(';
                    break;
                }
                break;
            case 1752618481:
                if (str.equals("browser_type")) {
                    c = ')';
                    break;
                }
                break;
            case 1843485230:
                if (str.equals("network")) {
                    c = '*';
                    break;
                }
                break;
            case 1951568974:
                if (str.equals("set_brightness")) {
                    c = '+';
                    break;
                }
                break;
        }
        switch (c) {
            case 0:
                return "مساحة التخزين";
            case 1:
                return "عرض محتويات مجلد";
            case 2:
                return "ضغط على عنصر في الصفحة";
            case 3:
                return "إنهاء جلسة المتصفح";
            case 4:
                return "أحجام بيانات التطبيقات وكاشها";
            case 5:
                return "معلومات الجهاز";
            case 6:
                return "تغيير وضع الرنين";
            case 7:
                return "حذف ملف نهائيًا";
            case '\b':
                return "تغيير مستوى الصوت";
            case '\t':
                return "الذاكرة (الرام)";
            case '\n':
                return "تمرير داخل التطبيق";
            case 11:
                return "عدة خطوات سريعة داخل الجلسة المسموحة";
            case '\f':
                return "ضغط داخل التطبيق";
            case '\r':
                return "إزالة تطبيق (عبر شاشة النظام)";
            case 14:
                return "إنهاء جلسة التطبيق";
            case 15:
                return "إنشاء ملف نصي في التنزيلات";
            case 16:
                return "فتح تطبيق على الهاتف";
            case 17:
                return "تغيير مهلة قفل الشاشة";
            case 18:
                return "لقطة شاشة للصفحة";
            case 19:
                return "رجوع داخل التطبيق";
            case 20:
                return "خطة داخل تطبيق (عدة خطوات بموافقة واحدة)";
            case 21:
                return "قراءة شاشة التطبيق";
            case 22:
                return "كتابة داخل التطبيق";
            case 23:
                return "حالة البطارية";
            case 24:
                return "تسجيل الدخول المحفوظ في موقع";
            case 25:
                return "قائمة التطبيقات المثبتة";
            case 26:
                return "فحص شبكة الواي فاي";
            case 27:
                return "المتصفحات المثبتة";
            case 28:
                return "تقرير الأذونات الحساسة للتطبيقات";
            case 29:
                return "اختبار سرعة الإنترنت";
            case 30:
                return "تمرير الصفحة";
            case 31:
                return "تشغيل رنين الهاتف (10 ثواني للعثور عليه)";
            case ' ':
                return "تقرير التخزين الكامل (تفصيل المجلدات)";
            case '!':
                return "التحكم داخل تطبيق (جلسة 10 دقائق)";
            case '\"':
                return "نقل ملف";
            case '#':
                return "تفاصيل تطبيق مثبت";
            case '$':
                return "أكبر الملفات على الهاتف";
            case '%':
                return "لقطة شاشة للتطبيق";
            case '&':
                return "الرجوع للصفحة السابقة";
            case '\'':
                return "فتح صفحة في المتصفح المصغّر";
            case '(':
                return "قراءة الصفحة المفتوحة";
            case ')':
                return "كتابة في حقل بالصفحة";
            case '*':
                return "حالة الاتصال بالشبكة";
            case '+':
                return "تغيير سطوع الشاشة";
            default:
                return str;
        }
    }

    /* JADX INFO: Access modifiers changed from: package-private */
    public static boolean allowed(String str) {
        for (String str2 : TYPES) {
            if (str2.equals(str)) {
                return true;
            }
        }
        return false;
    }

    /* JADX INFO: Access modifiers changed from: package-private */
    /** سجل التطبيق: آخر خطأ محفوظ + آخر أحداث الجلسة، عشان مشاكل الشاشات تتشخص عن بعد. */
    static JSONObject appLog(Context context) throws Exception {
        JSONObject o = new JSONObject();
        o.put("crash", Crash.text(context));
        JSONArray arr = new JSONArray();
        List<String> lines = SessLog.read(context);
        int from = Math.max(0, lines.size() - 40);
        for (int i = from; i < lines.size(); i++) {
            arr.put(lines.get(i));
        }
        o.put("log", arr);
        try {
            o.put("version", context.getPackageManager().getPackageInfo(context.getPackageName(), 0).versionName);
        } catch (Throwable ignored) {
        }
        o.put("sdk", Build.VERSION.SDK_INT);
        return o;
    }

    public static JSONObject run(Context context, String str, JSONObject jSONObject) throws Exception {
        if ("app_log".equals(str)) {
            return appLog(context);
        }
        str.hashCode();
        char c = 65535;
        switch (str.hashCode()) {
            case -1884274053:
                if (str.equals("storage")) {
                    c = 0;
                    break;
                }
                break;
            case -1596743322:
                if (str.equals("files_list")) {
                    c = 1;
                    break;
                }
                break;
            case -1518526034:
                if (str.equals("apps_storage")) {
                    c = 2;
                    break;
                }
                break;
            case -1335157162:
                if (str.equals("device")) {
                    c = 3;
                    break;
                }
                break;
            case -1077756671:
                if (str.equals("memory")) {
                    c = 4;
                    break;
                }
                break;
            case -636524068:
                if (str.equals("write_file")) {
                    c = 5;
                    break;
                }
                break;
            case -331239923:
                if (str.equals("battery")) {
                    c = 6;
                    break;
                }
                break;
            case 3000946:
                if (str.equals("apps")) {
                    c = 7;
                    break;
                }
                break;
            case 3649301:
                if (str.equals("wifi")) {
                    c = '\b';
                    break;
                }
                break;
            case 384186955:
                if (str.equals("browsers")) {
                    c = '\t';
                    break;
                }
                break;
            case 430833008:
                if (str.equals("perms_report")) {
                    c = '\n';
                    break;
                }
                break;
            case 570410817:
                if (str.equals("internet")) {
                    c = 11;
                    break;
                }
                break;
            case 748725919:
                if (str.equals("ring_phone")) {
                    c = '\f';
                    break;
                }
                break;
            case 897052115:
                if (str.equals("storage_full")) {
                    c = '\r';
                    break;
                }
                break;
            case 1167511564:
                if (str.equals("app_info")) {
                    c = 14;
                    break;
                }
                break;
            case 1310382712:
                if (str.equals("big_files")) {
                    c = 15;
                    break;
                }
                break;
            case 1843485230:
                if (str.equals("network")) {
                    c = 16;
                    break;
                }
                break;
        }
        switch (c) {
            case 0:
                return storage();
            case 1:
                return Files.filesList(context, jSONObject);
            case 2:
                return Files.appsStorage(context);
            case 3:
                return device(context);
            case 4:
                return memory(context);
            case 5:
                return Files.writeFile(context, jSONObject);
            case 6:
                return battery(context);
            case 7:
                return apps(context, jSONObject);
            case '\b':
                return wifi(context);
            case '\t':
                return browsers(context);
            case '\n':
                return Files.permsReport(context, jSONObject);
            case 11:
                return internet();
            case '\f':
                return ring(context);
            case '\r':
                return Files.storageFull(context);
            case 14:
                return appInfo(context, jSONObject);
            case 15:
                return Files.bigFiles(context, jSONObject);
            case 16:
                return network(context);
            default:
                throw new IllegalArgumentException("unsupported type");
        }
    }

    static String ip(int i) {
        return (i & 255) + "." + ((i >> 8) & 255) + "." + ((i >> 16) & 255) + "." + ((i >> 24) & 255);
    }

    static WifiInfo modernWifiInfo(Context context) {
        if (Build.VERSION.SDK_INT < 31) {
            return null;
        }
        ConnectivityManager connectivityManager = (ConnectivityManager) context.getSystemService("connectivity");
        final WifiInfo[] wifiInfoArr = new WifiInfo[1];
        final CountDownLatch countDownLatch = new CountDownLatch(1);
        ConnectivityManager.NetworkCallback networkCallback = new ConnectivityManager.NetworkCallback(1) { // from class: com.abdullah.mudirinst.Collector.1
            @Override // android.net.ConnectivityManager.NetworkCallback
            public void onCapabilitiesChanged(Network network, NetworkCapabilities networkCapabilities) {
                TransportInfo transportInfo = networkCapabilities.getTransportInfo();
                if (transportInfo instanceof WifiInfo) {
                    WifiInfo[] wifiInfoArr2 = wifiInfoArr;
                    if (wifiInfoArr2[0] == null) {
                        wifiInfoArr2[0] = (WifiInfo) transportInfo;
                        countDownLatch.countDown();
                    }
                }
            }
        };
        try {
            connectivityManager.registerDefaultNetworkCallback(networkCallback);
            countDownLatch.await(4L, TimeUnit.SECONDS);
        } catch (Exception unused) {
        } finally {
            try {
                connectivityManager.unregisterNetworkCallback(networkCallback);
            } catch (Exception unused2) {
            }
        }
        return wifiInfoArr[0];
    }

    static JSONObject wifi(Context context) throws Exception {
        JSONObject jSONObject = new JSONObject();
        WifiManager wifiManager = (WifiManager) context.getApplicationContext().getSystemService("wifi");
        ConnectivityManager connectivityManager = (ConnectivityManager) context.getSystemService("connectivity");
        jSONObject.put("wifi_enabled", wifiManager.isWifiEnabled());
        boolean z = context.checkSelfPermission("android.permission.ACCESS_FINE_LOCATION") == 0;
        jSONObject.put("location_permission", z);
        Network activeNetwork = connectivityManager.getActiveNetwork();
        NetworkCapabilities networkCapabilities = activeNetwork == null ? null : connectivityManager.getNetworkCapabilities(activeNetwork);
        boolean z2 = networkCapabilities != null && networkCapabilities.hasTransport(1);
        WifiInfo modernWifiInfo = modernWifiInfo(context);
        if (modernWifiInfo == null) {
            modernWifiInfo = wifiManager.getConnectionInfo();
        }
        boolean z3 = z2 || !(modernWifiInfo == null || modernWifiInfo.getNetworkId() == -1);
        jSONObject.put("connected", z3);
        if (modernWifiInfo != null && z3) {
            String ssid = modernWifiInfo.getSSID();
            if (ssid != null && ssid.startsWith("\"")) {
                ssid = ssid.substring(1, ssid.length() - 1);
            }
            jSONObject.put("ssid", ssid);
            jSONObject.put("bssid", modernWifiInfo.getBSSID());
            if (modernWifiInfo.getRssi() > -127) {
                jSONObject.put("rssi_dbm", modernWifiInfo.getRssi());
                jSONObject.put("signal_level_0_to_4", WifiManager.calculateSignalLevel(modernWifiInfo.getRssi(), 5));
            }
            jSONObject.put("link_speed_mbps", modernWifiInfo.getLinkSpeed());
            if (Build.VERSION.SDK_INT >= 29) {
                jSONObject.put("tx_link_speed_mbps", modernWifiInfo.getTxLinkSpeedMbps());
                jSONObject.put("rx_link_speed_mbps", modernWifiInfo.getRxLinkSpeedMbps());
            }
            int frequency = modernWifiInfo.getFrequency();
            jSONObject.put("frequency_mhz", frequency);
            jSONObject.put("band", frequency > 5900 ? "6GHz" : frequency > 4900 ? "5GHz" : frequency > 0 ? "2.4GHz" : "unknown");
            if (Build.VERSION.SDK_INT >= 30) {
                jSONObject.put("wifi_standard", modernWifiInfo.getWifiStandard());
            }
            jSONObject.put("ip", ip(modernWifiInfo.getIpAddress()));
            DhcpInfo dhcpInfo = wifiManager.getDhcpInfo();
            if (dhcpInfo != null) {
                jSONObject.put("gateway", ip(dhcpInfo.gateway));
                jSONObject.put("dns1", ip(dhcpInfo.dns1));
                jSONObject.put("dns2", ip(dhcpInfo.dns2));
            }
            if (ssid == null || "<unknown ssid>".equals(ssid)) {
                jSONObject.put("note", "اسم الشبكة مخفي: فعّل الموقع (GPS) واسمح للتطبيق بالموقع من إعدادات التطبيق");
            }
        }
        if (z) {
            try {
                JSONArray jSONArray = new JSONArray();
                List<ScanResult> scanResults = wifiManager.getScanResults();
                if (scanResults != null) {
                    Collections.sort(scanResults, new Comparator() { // from class: com.abdullah.mudirinst.Collector$$ExternalSyntheticLambda0
                        @Override // java.util.Comparator
                        public final int compare(Object obj, Object obj2) {
                            return Collector.lambda$wifi$0((ScanResult) obj, (ScanResult) obj2);
                        }
                    });
                    for (int i = 0; i < Math.min(12, scanResults.size()); i++) {
                        ScanResult scanResult = scanResults.get(i);
                        JSONObject jSONObject2 = new JSONObject();
                        jSONObject2.put("ssid", scanResult.SSID);
                        jSONObject2.put("rssi_dbm", scanResult.level);
                        jSONObject2.put("freq_mhz", scanResult.frequency);
                        jSONObject2.put("security", scanResult.capabilities);
                        jSONArray.put(jSONObject2);
                    }
                }
                jSONObject.put("nearby_cached_scan", jSONArray);
            } catch (Exception unused) {
            }
        }
        return jSONObject;
    }

    /* JADX INFO: Access modifiers changed from: package-private */
    public static /* synthetic */ int lambda$wifi$0(ScanResult scanResult, ScanResult scanResult2) {
        return scanResult2.level - scanResult.level;
    }

    static JSONObject battery(Context context) throws Exception {
        Intent registerReceiver = context.registerReceiver(null, new IntentFilter("android.intent.action.BATTERY_CHANGED"));
        JSONObject jSONObject = new JSONObject();
        jSONObject.put("percent", (registerReceiver.getIntExtra("level", -1) * 100) / Math.max(registerReceiver.getIntExtra("scale", 100), 1));
        int intExtra = registerReceiver.getIntExtra("status", -1);
        String str = "unknown";
        jSONObject.put("status", intExtra == 2 ? "charging" : intExtra == 3 ? "discharging" : intExtra == 4 ? "not_charging" : intExtra == 5 ? "full" : "unknown");
        int intExtra2 = registerReceiver.getIntExtra("plugged", 0);
        jSONObject.put("plugged", intExtra2 == 1 ? "ac" : intExtra2 == 2 ? "usb" : intExtra2 == 4 ? "wireless" : "no");
        jSONObject.put("temperature_c", registerReceiver.getIntExtra("temperature", 0) / 10.0d);
        jSONObject.put("voltage_mv", registerReceiver.getIntExtra("voltage", 0));
        int intExtra3 = registerReceiver.getIntExtra("health", 1);
        if (intExtra3 == 2) {
            str = "good";
        } else if (intExtra3 == 3) {
            str = "overheat";
        } else if (intExtra3 == 4) {
            str = "dead";
        } else if (intExtra3 == 5) {
            str = "over_voltage";
        } else if (intExtra3 == 7) {
            str = "cold";
        }
        jSONObject.put("health", str);
        jSONObject.put("technology", registerReceiver.getStringExtra("technology"));
        jSONObject.put("current_now_ua", ((BatteryManager) context.getSystemService("batterymanager")).getIntProperty(2));
        jSONObject.put("power_saver_on", ((PowerManager) context.getSystemService("power")).isPowerSaveMode());
        return jSONObject;
    }

    static JSONObject vol(File file) throws Exception {
        StatFs statFs = new StatFs(file.getPath());
        JSONObject jSONObject = new JSONObject();
        long totalBytes = statFs.getTotalBytes();
        long availableBytes = statFs.getAvailableBytes();
        jSONObject.put("total_gb", Math.round(totalBytes / 1.0E8d) / 10.0d);
        jSONObject.put("free_gb", Math.round(availableBytes / 1.0E8d) / 10.0d);
        jSONObject.put("used_percent", Math.round(((totalBytes - availableBytes) * 100.0d) / totalBytes));
        return jSONObject;
    }

    /* JADX INFO: Access modifiers changed from: package-private */
    public static JSONObject storage() throws Exception {
        JSONObject jSONObject = new JSONObject();
        jSONObject.put("internal_data", vol(Environment.getDataDirectory()));
        jSONObject.put("shared_storage", vol(Environment.getExternalStorageDirectory()));
        return jSONObject;
    }

    static JSONObject memory(Context context) throws Exception {
        ActivityManager activityManager = (ActivityManager) context.getSystemService("activity");
        ActivityManager.MemoryInfo memoryInfo = new ActivityManager.MemoryInfo();
        activityManager.getMemoryInfo(memoryInfo);
        JSONObject jSONObject = new JSONObject();
        jSONObject.put("total_mb", memoryInfo.totalMem / 1048576);
        jSONObject.put("available_mb", memoryInfo.availMem / 1048576);
        jSONObject.put("used_percent", 100 - ((memoryInfo.availMem * 100) / memoryInfo.totalMem));
        jSONObject.put("low_memory", memoryInfo.lowMemory);
        jSONObject.put("low_threshold_mb", memoryInfo.threshold / 1048576);
        return jSONObject;
    }

    static JSONObject network(Context context) throws Exception {
        String str;
        ConnectivityManager connectivityManager = (ConnectivityManager) context.getSystemService("connectivity");
        JSONObject jSONObject = new JSONObject();
        Network activeNetwork = connectivityManager.getActiveNetwork();
        jSONObject.put("airplane_mode", Settings.Global.getInt(context.getContentResolver(), "airplane_mode_on", 0) == 1);
        if (activeNetwork == null) {
            jSONObject.put("connected", false);
            return jSONObject;
        }
        NetworkCapabilities networkCapabilities = connectivityManager.getNetworkCapabilities(activeNetwork);
        jSONObject.put("connected", true);
        if (networkCapabilities != null) {
            if (networkCapabilities.hasTransport(1)) {
                str = "wifi";
            } else if (networkCapabilities.hasTransport(0)) {
                str = "mobile_data";
            } else {
                str = networkCapabilities.hasTransport(3) ? "ethernet" : "other";
            }
            jSONObject.put("transport", str);
            jSONObject.put("internet_validated", networkCapabilities.hasCapability(16));
            jSONObject.put("metered", !networkCapabilities.hasCapability(11));
            jSONObject.put("vpn", networkCapabilities.hasTransport(4) || !networkCapabilities.hasCapability(15));
            jSONObject.put("downstream_kbps", networkCapabilities.getLinkDownstreamBandwidthKbps());
            jSONObject.put("upstream_kbps", networkCapabilities.getLinkUpstreamBandwidthKbps());
        }
        LinkProperties linkProperties = connectivityManager.getLinkProperties(activeNetwork);
        if (linkProperties != null) {
            jSONObject.put("interface", linkProperties.getInterfaceName());
            JSONArray jSONArray = new JSONArray();
            Iterator<InetAddress> it = linkProperties.getDnsServers().iterator();
            while (it.hasNext()) {
                jSONArray.put(it.next().getHostAddress());
            }
            jSONObject.put("dns", jSONArray);
            JSONArray jSONArray2 = new JSONArray();
            Iterator<LinkAddress> it2 = linkProperties.getLinkAddresses().iterator();
            while (it2.hasNext()) {
                jSONArray2.put(it2.next().getAddress().getHostAddress());
            }
            jSONObject.put("addresses", jSONArray2);
            if (Build.VERSION.SDK_INT >= 28) {
                jSONObject.put("private_dns", linkProperties.isPrivateDnsActive() ? linkProperties.getPrivateDnsServerName() : null);
            }
        }
        return jSONObject;
    }

    static JSONObject internet() throws Exception {
        JSONObject jSONObject = new JSONObject();
        long nanoTime = System.nanoTime();
        try {
            InetAddress.getByName("www.google.com");
            jSONObject.put("dns_lookup_ms", (System.nanoTime() - nanoTime) / 1000000);
        } catch (Exception e) {
            jSONObject.put("dns_error", String.valueOf(e));
        }
        JSONArray jSONArray = new JSONArray();
        for (int i = 0; i < 3; i++) {
            try {
                long nanoTime2 = System.nanoTime();
                HttpURLConnection httpURLConnection = (HttpURLConnection) new URL("https://clients3.google.com/generate_204").openConnection();
                httpURLConnection.setConnectTimeout(8000);
                httpURLConnection.setReadTimeout(8000);
                httpURLConnection.getResponseCode();
                httpURLConnection.disconnect();
                jSONArray.put((System.nanoTime() - nanoTime2) / 1000000);
            } catch (Exception unused) {
                jSONArray.put(-1);
            }
        }
        jSONObject.put("http_latency_ms", jSONArray);
        try {
            long nanoTime3 = System.nanoTime();
            HttpURLConnection httpURLConnection2 = (HttpURLConnection) new URL("https://speed.cloudflare.com/__down?bytes=5000000").openConnection();
            httpURLConnection2.setConnectTimeout(8000);
            httpURLConnection2.setReadTimeout(15000);
            InputStream inputStream = httpURLConnection2.getInputStream();
            byte[] bArr = new byte[65536];
            long j = 0;
            while (true) {
                int read = inputStream.read(bArr);
                if (read <= 0) {
                    break;
                }
                j += read;
            }
            jSONObject.put("download_mbps", Math.round(((8 * j) / ((System.nanoTime() - nanoTime3) / 1.0E9d)) / 100000.0d) / 10.0d);
            jSONObject.put("downloaded_mb", Math.round(j / 100000.0d) / 10.0d);
        } catch (Exception e2) {
            jSONObject.put("download_error", String.valueOf(e2));
        }
        return jSONObject;
    }

    static JSONObject ring(Context context) throws Exception {
        Ringtone ringtone = RingtoneManager.getRingtone(context, RingtoneManager.getDefaultUri(1));
        if (ringtone == null) {
            throw new IllegalStateException("no_ringtone_available");
        }
        ringtone.setAudioAttributes(new AudioAttributes.Builder().setUsage(4).build());
        if (Build.VERSION.SDK_INT >= 28) {
            ringtone.setVolume(1.0f);
        }
        long currentTimeMillis = System.currentTimeMillis() + 10000;
        try {
            ringtone.play();
            while (System.currentTimeMillis() < currentTimeMillis) {
                Thread.sleep(250L);
            }
            ringtone.stop();
            JSONObject jSONObject = new JSONObject();
            jSONObject.put("played", true);
            jSONObject.put("max_seconds", 10);
            return jSONObject;
        } catch (Throwable th) {
            ringtone.stop();
            throw th;
        }
    }

    static JSONObject device(Context context) throws Exception {
        JSONObject jSONObject = new JSONObject();
        jSONObject.put("manufacturer", Build.MANUFACTURER);
        jSONObject.put("model", Build.MODEL);
        jSONObject.put("brand", Build.BRAND);
        jSONObject.put("device", Build.DEVICE);
        jSONObject.put("android", Build.VERSION.RELEASE);
        jSONObject.put("sdk", Build.VERSION.SDK_INT);
        jSONObject.put("security_patch", Build.VERSION.SECURITY_PATCH);
        jSONObject.put("build_id", Build.DISPLAY);
        jSONObject.put("abis", new JSONArray((Collection) Arrays.asList(Build.SUPPORTED_ABIS)));
        jSONObject.put("locale", Locale.getDefault().toString());
        jSONObject.put("timezone", TimeZone.getDefault().getID());
        jSONObject.put("uptime_hours", Math.round(SystemClock.elapsedRealtime() / 360000.0d) / 10.0d);
        DisplayMetrics displayMetrics = context.getResources().getDisplayMetrics();
        jSONObject.put("screen", displayMetrics.widthPixels + "x" + displayMetrics.heightPixels + " @" + displayMetrics.densityDpi + "dpi");
        jSONObject.put("cpu_cores", Runtime.getRuntime().availableProcessors());
        return jSONObject;
    }

    /* JADX INFO: Access modifiers changed from: package-private */
    public static String label(PackageManager packageManager, ApplicationInfo applicationInfo) {
        try {
            return String.valueOf(packageManager.getApplicationLabel(applicationInfo));
        } catch (Exception unused) {
            return applicationInfo.packageName;
        }
    }

    static JSONObject apps(Context context, JSONObject jSONObject) throws Exception {
        final PackageManager packageManager = context.getPackageManager();
        boolean z = jSONObject != null && jSONObject.optBoolean("system", false);
        JSONArray jSONArray = new JSONArray();
        List<PackageInfo> installedPackages = packageManager.getInstalledPackages(0);
        Collections.sort(installedPackages, new Comparator() { // from class: com.abdullah.mudirinst.Collector$$ExternalSyntheticLambda1
            @Override // java.util.Comparator
            public final int compare(Object obj, Object obj2) {
                int compareToIgnoreCase;
                compareToIgnoreCase = Collector.label(packageManager, ((PackageInfo) obj).applicationInfo).compareToIgnoreCase(Collector.label(packageManager, ((PackageInfo) obj2).applicationInfo));
                return compareToIgnoreCase;
            }
        });
        int i = 0;
        for (PackageInfo packageInfo : installedPackages) {
            if (!((packageInfo.applicationInfo.flags & 1) != 0 && (packageInfo.applicationInfo.flags & 128) == 0) || z) {
                i++;
                if (jSONArray.length() < 400) {
                    JSONObject jSONObject2 = new JSONObject();
                    jSONObject2.put("name", label(packageManager, packageInfo.applicationInfo));
                    jSONObject2.put("package", packageInfo.packageName);
                    jSONObject2.put("version", packageInfo.versionName);
                    jSONArray.put(jSONObject2);
                }
            }
        }
        JSONObject jSONObject3 = new JSONObject();
        jSONObject3.put("count", i);
        jSONObject3.put("includes_system", z);
        jSONObject3.put("apps", jSONArray);
        return jSONObject3;
    }

    static JSONObject appInfo(Context context, JSONObject jSONObject) throws Exception {
        PackageInfo packageInfo;
        PackageManager packageManager = context.getPackageManager();
        String trim = jSONObject == null ? "" : jSONObject.optString("package", jSONObject.optString("query", "")).trim();
        if (trim.isEmpty()) {
            throw new IllegalArgumentException("params.package or params.query required");
        }
        List<PackageInfo> installedPackages = packageManager.getInstalledPackages(4096);
        JSONArray jSONArray = new JSONArray();
        Iterator<PackageInfo> it = installedPackages.iterator();
        while (true) {
            if (!it.hasNext()) {
                packageInfo = null;
                break;
            }
            packageInfo = it.next();
            if (packageInfo.packageName.equalsIgnoreCase(trim)) {
                break;
            }
        }
        if (packageInfo == null) {
            String lowerCase = trim.toLowerCase(Locale.ROOT);
            for (PackageInfo packageInfo2 : installedPackages) {
                if (label(packageManager, packageInfo2.applicationInfo).toLowerCase(Locale.ROOT).contains(lowerCase) || packageInfo2.packageName.toLowerCase(Locale.ROOT).contains(lowerCase)) {
                    if (packageInfo == null) {
                        packageInfo = packageInfo2;
                    } else if (jSONArray.length() < 8) {
                        jSONArray.put(packageInfo2.packageName);
                    }
                }
            }
        }
        if (packageInfo == null) {
            JSONObject jSONObject2 = new JSONObject();
            jSONObject2.put("found", false);
            jSONObject2.put("query", trim);
            return jSONObject2;
        }
        ApplicationInfo applicationInfo = packageInfo.applicationInfo;
        JSONObject jSONObject3 = new JSONObject();
        jSONObject3.put("found", true);
        jSONObject3.put("name", label(packageManager, applicationInfo));
        jSONObject3.put("package", packageInfo.packageName);
        jSONObject3.put("version_name", packageInfo.versionName);
        jSONObject3.put("version_code", Build.VERSION.SDK_INT >= 28 ? packageInfo.getLongVersionCode() : packageInfo.versionCode);
        SimpleDateFormat simpleDateFormat = DF;
        jSONObject3.put("first_install", simpleDateFormat.format(new Date(packageInfo.firstInstallTime)));
        jSONObject3.put("last_update", simpleDateFormat.format(new Date(packageInfo.lastUpdateTime)));
        jSONObject3.put("target_sdk", applicationInfo.targetSdkVersion);
        jSONObject3.put("min_sdk", Integer.valueOf(applicationInfo.minSdkVersion));
        jSONObject3.put("system_app", (applicationInfo.flags & 1) != 0);
        jSONObject3.put("enabled", applicationInfo.enabled);
        jSONObject3.put("debuggable", (applicationInfo.flags & 2) != 0);
        try {
            jSONObject3.put("installer", Build.VERSION.SDK_INT >= 30 ? packageManager.getInstallSourceInfo(packageInfo.packageName).getInstallingPackageName() : packageManager.getInstallerPackageName(packageInfo.packageName));
        } catch (Exception unused) {
        }
        jSONObject3.put("apk_size_mb", Math.round(new File(applicationInfo.sourceDir).length() / 100000.0d) / 10.0d);
        jSONObject3.put("launchable", packageManager.getLaunchIntentForPackage(packageInfo.packageName) != null);
        JSONArray jSONArray2 = new JSONArray();
        JSONArray jSONArray3 = new JSONArray();
        if (packageInfo.requestedPermissions != null) {
            for (int i = 0; i < packageInfo.requestedPermissions.length; i++) {
                ((packageInfo.requestedPermissionsFlags[i] & 2) != 0 ? jSONArray2 : jSONArray3).put(packageInfo.requestedPermissions[i].replace("android.permission.", ""));
            }
        }
        jSONObject3.put("permissions_granted", jSONArray2);
        jSONObject3.put("permissions_not_granted", jSONArray3);
        if (jSONArray.length() > 0) {
            jSONObject3.put("other_matches", jSONArray);
        }
        return jSONObject3;
    }

    static JSONObject browsers(Context context) throws Exception {
        PackageManager packageManager = context.getPackageManager();
        Intent intent = new Intent("android.intent.action.VIEW", Uri.parse("https://example.com"));
        intent.addCategory("android.intent.category.BROWSABLE");
        List<ResolveInfo> queryIntentActivities = packageManager.queryIntentActivities(intent, 131072);
        ResolveInfo resolveActivity = packageManager.resolveActivity(intent, 65536);
        JSONArray jSONArray = new JSONArray();
        HashSet hashSet = new HashSet();
        for (ResolveInfo resolveInfo : queryIntentActivities) {
            String str = resolveInfo.activityInfo.packageName;
            if (hashSet.add(str)) {
                JSONObject jSONObject = new JSONObject();
                jSONObject.put("name", label(packageManager, resolveInfo.activityInfo.applicationInfo));
                jSONObject.put("package", str);
                try {
                    jSONObject.put("version", packageManager.getPackageInfo(str, 0).versionName);
                } catch (Exception unused) {
                }
                jSONArray.put(jSONObject);
            }
        }
        JSONObject jSONObject2 = new JSONObject();
        jSONObject2.put("browsers", jSONArray);
        jSONObject2.put("default_handler", resolveActivity == null ? null : resolveActivity.activityInfo.packageName);
        return jSONObject2;
    }
}
