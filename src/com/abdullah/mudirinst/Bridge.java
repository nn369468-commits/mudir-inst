package com.abdullah.mudirinst;

/** القواعد وكود الجسر، بيتنسخوا من شاشة إعدادات الباكند بدل ما يبقوا جوه الرسالة. */
final class Bridge {
    static final String RULES =
                "{\n"
                + "  \"rules\": {\n"
                + "    \"cmd\": {\n"
                + "      \"$devUid\": {\n"
                + "        \".read\": \"auth != null && auth.uid === $devUid\",\n"
                + "        \"$cmdId\": {\n"
                + "          \".write\": \"newData.child('tokenHash').val() != null && newData.child('tokenHash').val() === root.child('pub').child($devUid).child('tokenHash').val()\"\n"
                + "        }\n"
                + "      }\n"
                + "    },\n"
                + "    \"pub\": {\n"
                + "      \"$devUid\": {\n"
                + "        \".read\": true,\n"
                + "        \".write\": \"auth != null && auth.uid === $devUid\"\n"
                + "      }\n"
                + "    },\n"
                + "    \"res\": {\n"
                + "      \"$devUid\": {\n"
                + "        \".read\": \"auth != null && (auth.uid === $devUid || auth.uid === '__OWNER_UID__')\",\n"
                + "        \"$cmdId\": {\n"
                + "          \".write\": \"auth != null && auth.uid === $devUid\"\n"
                + "        }\n"
                + "      }\n"
                + "    },\n"
                + "    \"pair\": {\n"
                + "      \"$code\": {\n"
                + "        \".read\": true,\n"
                + "        \".write\": \"auth != null && (newData.child('devUid').val() === auth.uid || data.child('devUid').val() === auth.uid)\"\n"
                + "      }\n"
                + "    },\n"
                + "    \"link\": {\n"
                + "      \"$devUid\": {\n"
                + "        \".read\": \"auth != null && auth.uid === $devUid\",\n"
                + "        \".write\": \"auth != null && auth.uid === $devUid\"\n"
                + "      }\n"
                + "    },\n"
                + "    \"owners\": {\n"
                + "      \"$fp\": {\n"
                + "        \"devices\": {\n"
                + "          \"$devUid\": {\n"
                + "            \".read\": \"auth != null && auth.uid === $devUid\",\n"
                + "            \".write\": \"auth != null && auth.uid === $devUid\"\n"
                + "          }\n"
                + "        }\n"
                + "      }\n"
                + "    }\n"
                + "  }\n"
                + "}\n";
    static final String SCRIPT =
                "var DB='رابط القاعدة';\n"
                + "function doGet(e){try{\n"
                + "var p=e.parameter||{},d=p.d||'',t=(p.t||'').toLowerCase(),c=(p.k||p.c||''),v=p.v||'{}',x;\n"
                + "if(!/^[A-Za-z0-9]{20,40}$/.test(d))return o('معرّف الجهاز غلط');\n"
                + "if(!/^[0-9a-f]{64}$/.test(t))return o('الرمز غلط');\n"
                + "if(!/^[a-z_]{3,20}$/.test(c))return o('نوع الأمر غلط');\n"
                + "try{x=JSON.parse(v)}catch(z){return o('القيمة مش JSON')}\n"
                + "var h='',b=Utilities.computeDigest(Utilities.DigestAlgorithm.SHA_256,t);\n"
                + "for(var i=0;i<b.length;i++){var k=(b[i]<0?b[i]+256:b[i]).toString(16);h+=(k.length<2?'0':'')+k}\n"
                + "var L=JSON.parse(UrlFetchApp.fetch(DB+'/pub/'+d+'.json').getContentText()||'null');\n"
                + "if(!L||L.tokenHash!==h)return o('الرمز مش مطابق للجهاز');\n"
                + "var id='-cmd'+Utilities.getUuid().replace(/-/g,'').slice(0,16),n=Date.now();\n"
                + "var r=UrlFetchApp.fetch(DB+'/cmd/'+d+'/'+id+'.json',{method:'put',contentType:'application/json',payload:JSON.stringify({type:c,pj:JSON.stringify(x),tokenHash:h,createdAt:n,expiresAt:n+600000}),muteHttpExceptions:true});\n"
                + "if(r.getResponseCode()!==200)return o('القاعدة رفضت: '+r.getResponseCode());\n"
                + "return o('تم. الأمر مستني موافقة صاحب الجهاز.')\n"
                + "}catch(err){return o('خطأ: '+err)}}\n"
                + "function o(s){return ContentService.createTextOutput(s).setMimeType(ContentService.MimeType.TEXT)}\n";

    /** القواعد بعد ما uid حساب المالك يتحط جواها. من غير uid، شرط المالك بيتشال. */
    static String rules(String ownerUid) {
        String uid = ownerUid == null ? "" : ownerUid.trim().replaceAll("[^A-Za-z0-9_-]", "");
        if (uid.isEmpty()) {
            return RULES.replace(" || auth.uid === '__OWNER_UID__'", "");
        }
        return RULES.replace("__OWNER_UID__", uid);
    }

    private Bridge() {
    }
}
