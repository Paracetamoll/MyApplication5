package com.example.myapplication5;

import android.content.Context;
import android.content.SharedPreferences;

import com.google.gson.Gson;
import com.google.gson.reflect.TypeToken;

import java.lang.reflect.Type;
import java.util.ArrayList;
import java.util.List;

public class NewsCache {

    private static final String PREFS_NAME = "news_cache_prefs";
    private static final String KEY_NEWS_JSON = "cached_news_json";

    private final SharedPreferences prefs;
    private final Gson gson = new Gson();

    public NewsCache(Context context) {
        prefs = context.getApplicationContext()
                .getSharedPreferences(PREFS_NAME, Context.MODE_PRIVATE);
    }

    public void save(List<NewsItem> items) {
        String json = gson.toJson(items);
        prefs.edit().putString(KEY_NEWS_JSON, json).apply();
    }

    public List<NewsItem> load() {
        String json = prefs.getString(KEY_NEWS_JSON, null);
        if (json == null || json.isEmpty()) {
            return new ArrayList<>();
        }
        Type type = new TypeToken<List<NewsItem>>() {}.getType();
        List<NewsItem> list = gson.fromJson(json, type);
        return list != null ? list : new ArrayList<>();
    }
}