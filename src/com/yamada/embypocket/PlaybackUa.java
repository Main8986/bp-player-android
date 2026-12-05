package com.yamada.embypocket;

import android.content.Context;
import android.content.SharedPreferences;

/**
 * 对外声明的客户端身份（User-Agent + X-Emby-Authorization 里的 Client/Device/Version）。
 *
 * 有些私服只放行白名单里的播放器，所以这里允许在设置里直接切一个预设，
 * 或者填一串自定义 UA。改完对登录、取流、上报三处同时生效。
 */
public final class PlaybackUa {

    static final String[] NAMES = {"默认 BP", "Hills", "SenPlayer", "CapyPlayer", "自定义"};
    static final String[] VALUES = {
            "BaiPiaoPlayer/1.0.0 (Android; Emby)",
            "Hills/1.11.0 (android; 15)",
            "SenPlayer/1.0.0 (Android)",
            "CapyPlayer/1.1.8 (Android)",
            ""                      // 自定义：用存下来的字符串
    };
    static final String[] CLIENTS = {"BaiPiaoPlayer", "Hills", "SenPlayer", "CapyPlayer", "BaiPiaoPlayer"};
    static final String[] DEVICES = {"Android", "Android", "Android", "Android", "Android"};
    static final String[] VERSIONS = {"1.0.0", "1.11.0", "1.0.0", "1.1.8", "1.0.0"};

    private static final String PREFS = "playback_ua";
    private static final String KEY_CHOICE = "choice";
    private static final String KEY_CUSTOM = "custom";

    private PlaybackUa() {}

    private static SharedPreferences prefs(Context c) {
        Context ctx = c == null ? PocketApp.ctx() : c;
        if (ctx == null) return null;
        return ctx.getSharedPreferences(PREFS, Context.MODE_PRIVATE);
    }

    public static int selected(Context c) {
        SharedPreferences p = prefs(c);
        int v = p == null ? 0 : p.getInt(KEY_CHOICE, 0);
        return Math.max(0, Math.min(NAMES.length - 1, v));
    }

    /** 自定义 UA 的原文（只在选择「自定义」时生效）。 */
    public static String custom(Context c) {
        SharedPreferences p = prefs(c);
        return p == null ? "" : p.getString(KEY_CUSTOM, "");
    }

    /** 当前真正发给服务器的 UA。 */
    public static String value(Context c) {
        int i = selected(c);
        if (i == NAMES.length - 1) {
            String custom = custom(c).trim();
            return custom.isEmpty() ? VALUES[0] : custom;
        }
        return VALUES[i];
    }

    /** 兼容旧调用点。 */
    public static String current() {
        Context c = PocketApp.ctx();
        return c == null ? VALUES[0] : value(c);
    }

    /** Client 名：自定义时取 UA 的第一段（`Hills/1.11.0 (...)` → `Hills`）。 */
    static String client() { return clientFor(PocketApp.ctx()); }

    static String clientFor(Context c) {
        int i = selected(c);
        if (i != NAMES.length - 1) return CLIENTS[i];
        String v = value(c);
        int cut = v.length();
        for (int k = 0; k < v.length(); k++) {
            char ch = v.charAt(k);
            if (ch == '/' || ch == ' ' || ch == '(') { cut = k; break; }
        }
        String token = v.substring(0, cut).trim();
        return token.isEmpty() ? "BaiPiaoPlayer" : token;
    }

    static String device() { return DEVICES[selected(PocketApp.ctx())]; }

    static String version() {
        int i = selected(PocketApp.ctx());
        if (i != NAMES.length - 1) return VERSIONS[i];
        // 自定义时尽力从 `Name/1.2.3` 里取版本号
        Context c = PocketApp.ctx();
        String v = value(c);
        int slash = v.indexOf('/');
        if (slash < 0) return "1.0.0";
        int end = slash + 1;
        while (end < v.length() && (Character.isDigit(v.charAt(end)) || v.charAt(end) == '.')) end++;
        String ver = v.substring(slash + 1, end);
        return ver.isEmpty() ? "1.0.0" : ver;
    }

    public static void set(Context c, int index) {
        SharedPreferences p = prefs(c);
        if (p == null) return;
        p.edit().putInt(KEY_CHOICE, Math.max(0, Math.min(NAMES.length - 1, index))).apply();
    }

    /** 选择「自定义」并写入 UA 原文。 */
    public static void setCustom(Context c, String ua) {
        SharedPreferences p = prefs(c);
        if (p == null) return;
        p.edit().putInt(KEY_CHOICE, NAMES.length - 1)
                .putString(KEY_CUSTOM, ua == null ? "" : ua.trim()).apply();
    }

    /** 设置页显示用：当前身份的可读描述。 */
    static String label(Context c) {
        int i = selected(c);
        if (i == NAMES.length - 1) {
            String custom = custom(c).trim();
            return custom.isEmpty() ? "自定义（未填）" : custom;
        }
        return NAMES[i];
    }
}
