package com.optima.browser.mobile;

import android.util.Log;

import java.util.Arrays;
import java.util.HashSet;
import java.util.Locale;
import java.util.Set;

public final class AdBlocker {

    private static final Set<String> BLOCKED = new HashSet<>(Arrays.asList(
            "doubleclick.net", "googlesyndication.com", "googleadservices.com",
            "googletagservices.com", "google-analytics.com", "googletagmanager.com",
            "adservice.google.com", "pagead2.googlesyndication.com", "2mdn.net",
            "admob.com", "moatads.com", "ads.yahoo.com",
            "adnxs.com", "adx1.com", "tidaltv.com", "appnexus.net",
            "taboola.com", "outbrain.com", "revcontent.com", "mgid.com",
            "zergnet.com", "content-ad.net", "adblade.com",
            "criteo.com", "criteo.net", "scorecardresearch.com", "quantserve.com",
            "comscore.com", "hotjar.com", "hotjar.io", "mouseflow.com",
            "crazyegg.com", "luckyorange.com", "fullstory.com", "inspectlet.com",
            "pubmatic.com", "rubiconproject.com", "openx.net", "indexww.com",
            "casalemedia.com", "smartadserver.com", "adform.net", "yieldmo.com",
            "sharethrough.com", "sovrn.com", "lijit.com", "teads.tv",
            "amazon-adsystem.com", "adcolony.com", "applovin.com", "applovin.net",
            "chartboost.com", "inmobi.com", "mopub.com", "unityads.unity3d.com",
            "vungle.com", "ironsrc.com", "tapjoy.com", "tapjoyads.com",
            "adswizz.com", "adsrvr.org", "bidswitch.net", "dotomi.com",
            "zedo.com", "advertising.com", "adtech.de", "advertising.microsoft.com",
            "atdmt.com", "abmr.net", "mathtag.com", "rlcdn.com",
            "bluekai.com", "bkrtx.com", "exelator.com", "crwdcntrl.net",
            "agkn.com", "tapad.com", "turn.com", "amung.us",
            "popads.net", "popcash.net", "propellerads.com", "propellerclick.com",
            "adcash.com", "onclickads.net", "onclasrv.com", "pu_plug.com",
            "histats.com", "statcounter.com", "chartbeat.com", "parsely.com",
            "permutive.com", "segment.com", "segment.io", "mixpanel.com",
            "amplitude.com", "kissmetrics.com", "kissmetrics.io", "clarity.ms",
            "bat.bing.com", "ads-twitter.com", "analytics.twitter.com",
            "connect.facebook.net", "facebook.net", "ads.facebook.com",
            "ads.linkedin.com", "snap.licdn.com", "cdn.onesignal.com",
            "onesignal.com", "pushwoosh.com", "adzerk.net", "cpx.to",
            "a-ads.com", "coinzilla.com", "adsterra.com", "adsterratech.com",
            "monetag.com", "hilltopads.net", "exoclick.com", "juicyads.com"
    ));

    private static long blockedCount = 0;

    private AdBlocker() {
    }

    public static boolean isBlocked(String url) {
        if (url == null) return false;
        String host = hostOf(url);
        if (host == null) return false;
        host = host.toLowerCase(Locale.US);
        for (String domain : BLOCKED) {
            if (host.equals(domain) || host.endsWith("." + domain)) {
                blockedCount++;
                return true;
            }
        }
        return false;
    }

    public static long getBlockedCount() {
        return blockedCount;
    }

    public static void addBlockedCount(long delta) {
        blockedCount += delta;
    }

    private static String hostOf(String url) {
        try {
            return new java.net.URI(url).getHost();
        } catch (Exception e) {
            Log.d("AdBlocker", "bad url " + url);
            return null;
        }
    }
}
