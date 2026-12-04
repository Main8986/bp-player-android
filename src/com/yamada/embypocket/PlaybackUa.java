package com.yamada.embypocket;

import android.content.Context;

/**
 * 本应用向 Emby 服务器声明的客户端身份。
 *
 * 开源版只保留一个固定身份：不提供「伪装成其他播放器」的选项。
 * 需要接入按客户端白名单放行的站点时，请自行在编译期改这里的常量。
 */
public final class PlaybackUa {

    /** HTTP User-Agent。 */
    private static final String UA = "BaiPiaoPlayer/1.0.0 (Android)";
    /** X-Emby-Authorization 与 DeviceProfile 里的 Client 名。 */
    private static final String CLIENT = "BaiPiaoPlayer";
    private static final String DEVICE = "Android";
    private static final String VERSION = "1.0.0";

    private PlaybackUa() {}

    /** 兼容旧调用点：始终返回同一份 UA。 */
    public static String current() {
        return UA;
    }

    /** 兼容旧调用点：忽略 context 参数。 */
    public static String value(Context c) {
        return UA;
    }

    static String client() {
        return CLIENT;
    }

    static String device() {
        return DEVICE;
    }

    static String version() {
        return VERSION;
    }
}
