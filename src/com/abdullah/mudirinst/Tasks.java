package com.abdullah.mudirinst;

import android.content.Context;
import org.json.JSONObject;

/** حالة الأوامر: القراءة من القناة الموقّعة، والكتابة في مساحة نتايج الجهاز. */
final class Tasks {
    private Tasks() {
    }

    /** الأمر الجاي من المالك مالوش حالة؛ الفاضي معناه لسه بانتظار القرار. */
    static boolean pending(org.json.JSONObject o) {
        if (o == null) {
            return false;
        }
        String s = o.optString("status");
        return s.isEmpty() || "pending".equals(s);
    }

    static boolean enabled(Context context) {
        return context.getSharedPreferences("p", 0).getBoolean("enabled", true);
    }

    static void setEnabled(Context context, boolean on) {
        if (!on) {
            Sess.end("أوقف الاستماع");
            UiSess.end("أوقف الاستماع");
        }
        context.getSharedPreferences("p", 0).edit().putBoolean("enabled", on).apply();
    }

    /** النتيجة بتتخزن مشفّرة بمفتاح إنست العام، ونوع الأمر بيتكتب جنبها. */
    static void setEnc(String id, String type, JSONObject payload) throws Exception {
        Context context = Api.ctx();
        String t = JSONObject.quote(type == null ? "" : type);
        if (Pair.keyMode(context)) {
            JSONObject env = Crypto.seal(Pair.ownerPub(context), payload.toString());
            env.put("m", "key");
            Net.patch(context, "/res/" + Auth.uid(context) + "/" + id,
                    "{\"enc\":" + env.toString() + ",\"tokenHash\":" + JSONObject.quote(Pair.tokenHash(context)) + ",\"type\":" + t + "}");
        } else {
            String body = "{\"result\":" + payload.toString()
                    + ",\"tokenHash\":" + JSONObject.quote(Pair.tokenHash(context)) + ",\"type\":" + t + "}";
            Net.patch(context, "/res/" + Auth.uid(context) + "/" + id, body);
        }
    }

    /** نوع الأمر بيتكتب جنب النتيجة في مسارات الجلسات اللي بتكتب النتيجة لوحدها. */
    static void setType(String id, String type) {
        try {
            set(id, "type", JSONObject.quote(type == null ? "" : type));
        } catch (Exception ignored) {
        }
    }

    static void set(String id, String field, String jsonValue) throws Exception {
        Context context = Api.ctx();
        Net.patch(context, "/res/" + Auth.uid(context) + "/" + id, "{\"" + field + "\":" + jsonValue + "}");
    }

    static String decide(Context context, String id, boolean approve) {
        String cmdType = "";
        try {
            JSONObject task = Api.task(context, id);
            if (task == null) {
                return "الأمر غير موجود أو غير موقّع";
            }
            if (!pending(task)) {
                return "الأمر لم يعد بانتظار القرار";
            }
            if (System.currentTimeMillis() > task.optLong("expiresAt", 0L)) {
                set(id, "status", "\"expired\"");
                return "انتهت المهلة";
            }
            if (!approve) {
                Cmd.markExecuted(context, id);
                set(id, "decidedAt", String.valueOf(System.currentTimeMillis()));
                set(id, "status", "\"rejected\"");
                SessLog.add(context, "رفضت أمر " + task.optString("type"));
                return "تم الرفض";
            }
            String type = task.optString("type");
            cmdType = type;
            JSONObject params = task.optJSONObject("params") == null ? new JSONObject() : task.optJSONObject("params");
            Cmd.markExecuted(context, id);
            set(id, "decidedAt", String.valueOf(System.currentTimeMillis()));
            set(id, "status", "\"approved\"");
            JSONObject result;
            if ("batch".equals(type)) {
                result = Batch.run(context, Batch.steps(params), null);
            } else if ("ui_plan".equals(type)) {
                result = UiPlan.run(context, params);
            } else if (Mutation.isMutation(type)) {
                result = Mutation.run(context, type, params);
            } else {
                result = Collector.run(context, type, params);
            }
            SessLog.add(context, type + " نجح");
            setEnc(id, cmdType, result);
            set(id, "status", "\"done\"");
            return "تم التنفيذ";
        } catch (Exception e) {
            try {
                JSONObject err = new JSONObject();
                err.put("error", String.valueOf(e.getMessage() == null ? e : e.getMessage()));
                setEnc(id, cmdType, err);
                set(id, "status", "\"error\"");
            } catch (Exception ignored) {
            }
            return "فشل: " + e.getMessage();
        }
    }
}
