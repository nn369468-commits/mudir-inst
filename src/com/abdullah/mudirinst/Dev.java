package com.abdullah.mudirinst;

import android.content.Context;
import android.content.SharedPreferences;
import android.security.keystore.KeyGenParameterSpec;
import android.security.keystore.KeyProperties;
import android.util.Base64;
import java.nio.charset.StandardCharsets;
import java.security.KeyPairGenerator;
import java.security.KeyStore;
import java.security.PrivateKey;
import java.security.PublicKey;
import java.security.SecureRandom;
import java.security.Signature;
import java.security.spec.ECGenParameterSpec;
import javax.crypto.Cipher;
import javax.crypto.KeyGenerator;
import javax.crypto.SecretKey;
import javax.crypto.spec.GCMParameterSpec;

/** هوية الجهاز: مفتاح خاص جوه Keystore + device_id عشوائي. */
final class Dev {
    private static final String KS = "AndroidKeyStore";
    private static final String SIGN_ALIAS = "mudir_device_sign";
    private static final String AES_ALIAS = "mudir_device_store";
    static final String PREFS = "dev";

    private Dev() {
    }

    static synchronized void ensure(Context context) {
        try {
            SharedPreferences p = context.getSharedPreferences(PREFS, 0);
            if (!p.contains("id")) {
                p.edit().putString("id", hex(16)).commit();
            }
            if (!p.contains("pw")) {
                p.edit().putString("pw", seal(hex(24))).commit();
            }
            keyPair();
        } catch (Exception e) {
            SessLog.add(context, "هوية الجهاز: " + e.getMessage());
        }
    }

    /** هوية جديدة للجهاز (إيميل وباسورد جداد) لما الحساب القديم يبقى مش متاح. */
    static synchronized void renew(Context context) {
        try {
            SharedPreferences p = context.getSharedPreferences(PREFS, 0);
            p.edit().putString("id", hex(16)).putString("pw", seal(hex(24))).putString("rt", "").commit();
            Auth.forget();
        } catch (Exception e) {
            SessLog.add(context, "تجديد هوية الجهاز: " + e.getMessage());
        }
    }

    static String id(Context context) {
        return context.getSharedPreferences(PREFS, 0).getString("id", "");
    }

    static String email(Context context) {
        return "d-" + id(context) + "@" + Cfg.DOMAIN;
    }

    static String password(Context context) throws Exception {
        return open(context.getSharedPreferences(PREFS, 0).getString("pw", ""));
    }

    static String pub() throws Exception {
        KeyStore ks = KeyStore.getInstance(KS);
        ks.load(null);
        PublicKey key = ks.getCertificate(SIGN_ALIAS).getPublicKey();
        return Base64.encodeToString(key.getEncoded(), Base64.NO_WRAP);
    }

    static String sign(String data) throws Exception {
        KeyStore ks = KeyStore.getInstance(KS);
        ks.load(null);
        PrivateKey key = (PrivateKey) ks.getKey(SIGN_ALIAS, null);
        Signature s = Signature.getInstance("SHA256withECDSA");
        s.initSign(key);
        s.update(data.getBytes(StandardCharsets.UTF_8));
        return Base64.encodeToString(s.sign(), Base64.NO_WRAP);
    }

    private static void keyPair() throws Exception {
        KeyStore ks = KeyStore.getInstance(KS);
        ks.load(null);
        if (ks.containsAlias(SIGN_ALIAS)) {
            return;
        }
        KeyPairGenerator kpg = KeyPairGenerator.getInstance(KeyProperties.KEY_ALGORITHM_EC, KS);
        kpg.initialize(new KeyGenParameterSpec.Builder(SIGN_ALIAS, KeyProperties.PURPOSE_SIGN | KeyProperties.PURPOSE_VERIFY)
                .setAlgorithmParameterSpec(new ECGenParameterSpec("secp256r1"))
                .setDigests(KeyProperties.DIGEST_SHA256)
                .build());
        kpg.generateKeyPair();
    }

    private static SecretKey aes() throws Exception {
        KeyStore ks = KeyStore.getInstance(KS);
        ks.load(null);
        if (ks.containsAlias(AES_ALIAS)) {
            return (SecretKey) ks.getKey(AES_ALIAS, null);
        }
        KeyGenerator kg = KeyGenerator.getInstance(KeyProperties.KEY_ALGORITHM_AES, KS);
        kg.init(new KeyGenParameterSpec.Builder(AES_ALIAS, KeyProperties.PURPOSE_ENCRYPT | KeyProperties.PURPOSE_DECRYPT)
                .setBlockModes(KeyProperties.BLOCK_MODE_GCM)
                .setEncryptionPaddings(KeyProperties.ENCRYPTION_PADDING_NONE)
                .build());
        return kg.generateKey();
    }

    static String seal(String plain) throws Exception {
        Cipher c = Cipher.getInstance("AES/GCM/NoPadding");
        c.init(Cipher.ENCRYPT_MODE, aes());
        byte[] iv = c.getIV();
        byte[] enc = c.doFinal(plain.getBytes(StandardCharsets.UTF_8));
        byte[] all = new byte[iv.length + enc.length];
        System.arraycopy(iv, 0, all, 0, iv.length);
        System.arraycopy(enc, 0, all, iv.length, enc.length);
        return Base64.encodeToString(all, Base64.NO_WRAP);
    }

    static String open(String sealed) throws Exception {
        byte[] all = Base64.decode(sealed, Base64.NO_WRAP);
        byte[] iv = new byte[12];
        byte[] enc = new byte[all.length - 12];
        System.arraycopy(all, 0, iv, 0, 12);
        System.arraycopy(all, 12, enc, 0, enc.length);
        Cipher c = Cipher.getInstance("AES/GCM/NoPadding");
        c.init(Cipher.DECRYPT_MODE, aes(), new GCMParameterSpec(128, iv));
        return new String(c.doFinal(enc), StandardCharsets.UTF_8);
    }

    private static String hex(int bytes) {
        byte[] r = new byte[bytes];
        new SecureRandom().nextBytes(r);
        StringBuilder sb = new StringBuilder();
        for (byte b : r) {
            sb.append(String.format("%02x", b & 255));
        }
        return sb.toString();
    }
}
