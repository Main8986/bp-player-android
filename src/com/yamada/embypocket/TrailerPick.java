package com.yamada.embypocket;

import android.content.Context;

import org.json.JSONArray;
import org.json.JSONObject;

import java.util.Locale;

/**
 * One place that decides which trailer belongs to an item: a direct file from the server first,
 * then the server's YouTube link, then a YouTube search, then Douban.
 *
 * Shared by the home carousel and the detail page so both surface the same clip for the same
 * show instead of drifting apart.
 */
final class TrailerPick {

    private TrailerPick() {}

    /** Blocking: call from a worker thread. Returns "" when nothing was found. */
    static String resolve(Server server, String itemId, String title) {
        String direct = "";
        String youtube = "";
        if (server != null && itemId != null && !itemId.isEmpty()) {
            try {
                JSONObject result = EmbyApi.itemDetail(server, itemId);
                JSONObject json = result == null ? null : result.optJSONObject("json");
                JSONArray list = json == null ? null : json.optJSONArray("RemoteTrailers");
                for (int i = 0; list != null && i < list.length(); i++) {
                    JSONObject row = list.optJSONObject(i);
                    String candidate = row == null || row.isNull("Url") ? "" : row.optString("Url", "");
                    String lower = candidate.toLowerCase(Locale.ROOT);
                    if (lower.contains(".mp4") || lower.contains(".m3u8") || lower.contains(".m4v")
                            || lower.contains(".webm") || lower.contains(".mkv") || lower.contains(".mov")
                            || lower.contains("/videos/") || lower.contains("format=mp4")
                            || lower.contains("/trailer") || lower.contains("/trailers/")) {
                        direct = candidate;
                        break;
                    }
                    if (youtube.isEmpty()
                            && (lower.contains("youtube.com") || lower.contains("youtu.be"))) {
                        youtube = candidate;
                    }
                }
            } catch (Throwable ignored) {
                // fall through to the network lookups below
            }
        }
        if (!direct.isEmpty()) return direct;
        if (!youtube.isEmpty()) return youtube;

        Context context = PocketApp.ctx();
        if (context == null) return "";
        String name = title == null ? "" : title;
        if (!name.isEmpty()) {
            String found = YouTubeTrailer.find(context, name);
            if (!found.isEmpty()) return found;
        }
        if (!name.isEmpty()) {
            String found = DoubanTrailer.find(context, name);
            if (!found.isEmpty()) return found;
        }
        return "";
    }
}
