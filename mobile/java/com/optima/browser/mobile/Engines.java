package com.optima.browser.mobile;

import java.util.LinkedHashMap;
import java.util.Map;

public final class Engines {

    public static class Engine {
        public final String name;
        public final String queryUrl;
        public final String homeUrl;
        public final String prefix;

        public Engine(String name, String prefix, String queryUrl, String homeUrl) {
            this.name = name;
            this.prefix = prefix;
            this.queryUrl = queryUrl;
            this.homeUrl = homeUrl;
        }
    }

    public static final Map<String, Engine> ALL = new LinkedHashMap<>();

    static {
        add("Bing", "b", "https://www.bing.com/search?q=", "https://www.bing.com");
        add("Google", "g", "https://www.google.com/search?q=", "https://www.google.com");
        add("DuckDuckGo", "ddg", "https://duckduckgo.com/?q=", "https://duckduckgo.com");
        add("Ecosia", "e", "https://www.ecosia.org/search?q=", "https://www.ecosia.org");
        add("Brave Search", "br", "https://search.brave.com/search?q=", "https://search.brave.com");
        add("Qwant", "qw", "https://www.qwant.com/?q=", "https://www.qwant.com");
        add("Startpage", "sp", "https://www.startpage.com/sp/search?query=", "https://www.startpage.com");
        add("Yahoo", "yh", "https://search.yahoo.com/search?p=", "https://search.yahoo.com");
        add("Mojeek", "mj", "https://www.mojeek.com/search?q=", "https://www.mojeek.com");
        add("Wikipedia (UA)", "w", "https://uk.wikipedia.org/w/index.php?search=", "https://uk.wikipedia.org");
        add("YouTube", "y", "https://www.youtube.com/results?search_query=", "https://www.youtube.com");
        add("GitHub", "gh", "https://github.com/search?q=", "https://github.com");
    }

    private static void add(String name, String prefix, String query, String home) {
        ALL.put(name, new Engine(name, prefix, query, home));
    }

    public static Engine byName(String name) {
        Engine e = ALL.get(name);
        return e != null ? e : ALL.get("Bing");
    }

    public static Engine byPrefix(String prefix) {
        for (Engine e : ALL.values()) {
            if (e.prefix.equals(prefix)) return e;
        }
        return null;
    }
}
