package com.abdullah.mudirinst;

import android.content.Context;
import org.json.JSONArray;
import org.json.JSONObject;

/** عدة عمليات في طلب واحد: المستخدم يوافق على الكل أو يختار خطوات، والتنفيذ بالترتيب. */
final class Batch {
    static final int MAX = 12;

    private Batch() {
    }

    /** بيتحقق من شكل الخطوات، وأي خطوة غلط بترفض الطلب كله قبل أي تنفيذ. */
    static JSONArray steps(JSONObject params) throws Exception {
        JSONArray a = params == null ? null : params.optJSONArray("steps");
        if (a == null || a.length() == 0) {
            throw new IllegalArgumentException("مفيش خطوات في الطلب");
        }
        if (a.length() > MAX) {
            throw new IllegalArgumentException("أقصى عدد خطوات " + MAX);
        }
        for (int i = 0; i < a.length(); i++) {
            JSONObject s = a.optJSONObject(i);
            if (s == null) {
                throw new IllegalArgumentException("الخطوة " + (i + 1) + " مش صحيحة");
            }
            String t = s.optString("type", "").trim();
            if (t.isEmpty() || !Collector.allowed(t) || "batch".equals(t)) {
                throw new IllegalArgumentException("نوع غير مدعوم في الخطوة " + (i + 1) + ": " + t);
            }
        }
        return a;
    }

    /** نص الشاشة: عنوان لو موجود، وبعده الخطوات مرقّمة بنوعها وملخص بياناتها. */
    static String describe(Context context, JSONObject params) throws Exception {
        JSONArray a = steps(params);
        StringBuilder sb = new StringBuilder();
        String title = params.optString("title", "");
        if (!title.isEmpty()) {
            sb.append(title).append("\n\n");
        }
        for (int i = 0; i < a.length(); i++) {
            JSONObject s = a.getJSONObject(i);
            String t = s.optString("type");
            sb.append(i + 1).append(") ").append(Collector.label(t)).append("  (").append(t).append(")\n");
            JSONObject p = s.optJSONObject("params");
            if (p != null && p.length() > 0) {
                String q = p.toString();
                if (q.length() > 140) {
                    q = q.substring(0, 140) + "…";
                }
                sb.append("    ").append(q).append("\n");
            }
        }
        sb.append("\nبتتنفذ بالترتيب. لو خطوة فشلت، الباقي بيكمل وبيتسجل الخطأ.");
        return sb.toString();
    }

    /** بينفّذ الخطوات المختارة بس، وبيرجّع نتيجة كل خطوة لوحدها. */
    static JSONObject run(Context context, JSONArray a, boolean[] pick) {
        JSONArray out = new JSONArray();
        int done = 0;
        int failed = 0;
        int skipped = 0;
        for (int i = 0; i < a.length(); i++) {
            JSONObject s = a.optJSONObject(i);
            if (s == null) {
                continue;
            }
            String t = s.optString("type");
            JSONObject p = s.optJSONObject("params") == null ? new JSONObject() : s.optJSONObject("params");
            boolean selected = pick == null || (i < pick.length && pick[i]);
            JSONObject row = new JSONObject();
            try {
                row.put("n", i + 1);
                row.put("type", t);
                if (!selected) {
                    row.put("skipped", true);
                    skipped++;
                    out.put(row);
                    continue;
                }
                JSONObject r;
                if ("ui_plan".equals(t)) {
                    r = UiPlan.run(context, p);
                } else if (Mutation.isMutation(t)) {
                    r = Mutation.run(context, t, p);
                } else {
                    r = Collector.run(context, t, p);
                }
                row.put("ok", true);
                row.put("result", r);
                done++;
            } catch (Exception e) {
                try {
                    row.put("ok", false);
                    row.put("error", String.valueOf(e.getMessage() == null ? e : e.getMessage()));
                } catch (Exception ignored) {
                }
                failed++;
            }
            out.put(row);
        }
        JSONObject o = new JSONObject();
        try {
            o.put("steps", out);
            o.put("done", done);
            o.put("failed", failed);
            o.put("skipped", skipped);
        } catch (Exception ignored) {
        }
        return o;
    }
}
