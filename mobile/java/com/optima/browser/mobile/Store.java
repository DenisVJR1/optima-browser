package com.optima.browser.mobile;

import android.content.Context;
import android.content.SharedPreferences;

import org.json.JSONArray;
import org.json.JSONObject;

import java.util.ArrayList;
import java.util.List;

public final class Store {

    public static class Item {
        public final String title;
        public final String url;
        public final long time;

        public Item(String title, String url, long time) {
            this.title = title;
            this.url = url;
            this.time = time;
        }
    }

    private static final String PREFS = "optima_mobile";
    private static final int MAX_ITEMS = 200;

    private static SharedPreferences prefs(Context c) {
        return c.getSharedPreferences(PREFS, Context.MODE_PRIVATE);
    }

    public static boolean getBool(Context c, String key, boolean def) {
        return prefs(c).getBoolean(key, def);
    }

    public static void putBool(Context c, String key, boolean value) {
        prefs(c).edit().putBoolean(key, value).apply();
    }

    public static String getStr(Context c, String key, String def) {
        return prefs(c).getString(key, def);
    }

    public static void putStr(Context c, String key, String value) {
        prefs(c).edit().putString(key, value).apply();
    }

    public static List<Item> loadList(Context c, String key) {
        List<Item> out = new ArrayList<>();
        try {
            JSONArray arr = new JSONArray(prefs(c).getString(key, "[]"));
            for (int i = 0; i < arr.length(); i++) {
                JSONObject o = arr.getJSONObject(i);
                out.add(new Item(o.optString("t"), o.optString("u"), o.optLong("ts")));
            }
        } catch (Exception ignored) {
        }
        return out;
    }

    public static void saveList(Context c, String key, List<Item> items) {
        try {
            JSONArray arr = new JSONArray();
            int n = Math.min(items.size(), MAX_ITEMS);
            for (int i = 0; i < n; i++) {
                Item it = items.get(i);
                JSONObject o = new JSONObject();
                o.put("t", it.title);
                o.put("u", it.url);
                o.put("ts", it.time);
                arr.put(o);
            }
            prefs(c).edit().putString(key, arr.toString()).apply();
        } catch (Exception ignored) {
        }
    }

    public static void addItem(Context c, String key, Item item) {
        List<Item> list = loadList(c, key);
        for (int i = 0; i < list.size(); i++) {
            if (item.url.equals(list.get(i).url)) {
                list.remove(i);
                break;
            }
        }
        list.add(0, item);
        saveList(c, key, list);
    }

    public static void clear(Context c, String key) {
        prefs(c).edit().remove(key).apply();
    }

    public static void resetBlockCounter(Context c) {
        prefs(c).edit().putLong("blocked", 0L).apply();
    }

    public static long getBlockedTotal(Context c) {
        return prefs(c).getLong("blocked", 0L);
    }

    public static void bumpBlockedTotal(Context c, long delta) {
        prefs(c).edit().putLong("blocked", getBlockedTotal(c) + delta).apply();
    }
}
