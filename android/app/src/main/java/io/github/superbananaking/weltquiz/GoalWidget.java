package io.github.superbananaking.weltquiz;

import android.app.AlarmManager;
import android.app.PendingIntent;
import android.appwidget.AppWidgetManager;
import android.appwidget.AppWidgetProvider;
import android.content.ComponentName;
import android.content.Context;
import android.content.Intent;
import android.net.Uri;
import android.widget.RemoteViews;

import org.json.JSONObject;

import java.util.Calendar;
import java.util.Locale;

/**
 * Widget "Tagesziel": dreimal am Tag dasselbe Quiz. Antippen öffnet die App direkt in diesem Quiz.
 * Die Runden zählt das Quiz selbst und meldet sie über {@link #save} (window.WQ.sync in der Seite).
 * Um Mitternacht zeichnet sich das Widget neu, damit der neue Tag bei 0 beginnt.
 */
public class GoalWidget extends AppWidgetProvider {
    static final String PREFS = "weltquiz";
    static final String KEY = "goal";
    static final String REFRESH = "io.github.superbananaking.weltquiz.REFRESH";
    private static final int TARGET = 3;
    private static final int[] TILES = {R.id.w_t1, R.id.w_t2, R.id.w_t3};
    private static final String SITE = "https://superbananaking.github.io/weltkarten-quiz/";

    @Override
    public void onUpdate(Context c, AppWidgetManager m, int[] ids) {
        render(c, m, ids);
    }

    @Override
    public void onReceive(Context c, Intent i) {
        super.onReceive(c, i);
        String a = i.getAction();
        if (REFRESH.equals(a) || Intent.ACTION_TIME_CHANGED.equals(a) || Intent.ACTION_TIMEZONE_CHANGED.equals(a)) {
            updateAll(c);
        }
    }

    @Override
    public void onDisabled(Context c) {
        AlarmManager am = (AlarmManager) c.getSystemService(Context.ALARM_SERVICE);
        if (am != null) am.cancel(refreshIntent(c));
    }

    /** Stand vom Quiz übernehmen und alle Widgets neu zeichnen. */
    static void save(Context c, String json) {
        if (json == null || json.length() > 20000) return;
        c.getSharedPreferences(PREFS, Context.MODE_PRIVATE).edit().putString(KEY, json).apply();
        updateAll(c);
    }

    static void updateAll(Context c) {
        AppWidgetManager m = AppWidgetManager.getInstance(c);
        if (m == null) return;
        int[] ids = m.getAppWidgetIds(new ComponentName(c, GoalWidget.class));
        if (ids != null && ids.length > 0) render(c, m, ids);
    }

    private static void render(Context c, AppWidgetManager m, int[] ids) {
        JSONObject g = null;
        try {
            String json = c.getSharedPreferences(PREFS, Context.MODE_PRIVATE).getString(KEY, null);
            if (json != null) g = new JSONObject(json);
        } catch (Exception ignored) {
        }
        boolean de = g != null ? !"en".equals(g.optString("lang")) : "de".equals(Locale.getDefault().getLanguage());
        String mode = g == null ? "" : g.optString("m");
        String reg = g == null ? "" : g.optString("r");
        boolean ok = mode.matches("[A-Za-z]{2,12}") && reg.matches("[a-z]{2,6}");

        RemoteViews v = new RemoteViews(c.getPackageName(), R.layout.widget);
        int n = 0, streak = 0;
        String title, region, status;
        if (ok) {
            JSONObject days = g.optJSONObject("days");
            if (days == null) days = new JSONObject();
            Calendar day = Calendar.getInstance();
            n = days.optInt(key(day), 0);
            streak = streak(days, day);
            title = g.optString("mode", mode);
            region = g.optString("reg", reg);
            int left = TARGET - n;
            if (left > 0) {
                status = de ? "Noch " + left + (left == 1 ? " Runde" : " Runden") + " heute"
                        : left + (left == 1 ? " round" : " rounds") + " to go today";
            } else if (n > TARGET) {
                status = de ? "Heute geschafft · " + n + " Runden" : "Done for today · " + n + " rounds";
            } else {
                status = de ? "Heute geschafft" : "Done for today";
            }
        } else {
            title = "Weltquiz";
            region = de ? "Tagesziel in der App wählen" : "Pick a daily goal in the app";
            status = "";
        }
        String label = de ? "Tagesziel" : "Daily goal";
        if (streak >= 2) label += de ? " · " + streak + " Tage in Folge" : " · " + streak + "-day streak";

        v.setTextViewText(R.id.w_label, label);
        v.setTextViewText(R.id.w_mode, title);
        v.setTextViewText(R.id.w_reg, region);
        v.setTextViewText(R.id.w_status, status);
        for (int k = 0; k < TILES.length; k++) {
            v.setImageViewResource(TILES[k], k < n ? R.drawable.tile_on : R.drawable.tile_off);
        }
        v.setContentDescription(android.R.id.background, label + ", " + title + ", " + region + (status.isEmpty() ? "" : ", " + status));

        Intent open = new Intent(c, MainActivity.class)
                .setAction(Intent.ACTION_VIEW)
                .setData(Uri.parse(SITE + (ok ? "#q-" + mode + "-" + reg : "")))
                .addFlags(Intent.FLAG_ACTIVITY_NEW_TASK);
        v.setOnClickPendingIntent(android.R.id.background,
                PendingIntent.getActivity(c, 0, open, PendingIntent.FLAG_UPDATE_CURRENT | PendingIntent.FLAG_IMMUTABLE));

        for (int id : ids) m.updateAppWidget(id, v);
        scheduleMidnight(c);
    }

    /** Tage in Folge mit erreichtem Ziel, bis heute (oder bis gestern, solange heute noch offen ist). */
    private static int streak(JSONObject days, Calendar today) {
        Calendar d = (Calendar) today.clone();
        if (days.optInt(key(d), 0) < TARGET) d.add(Calendar.DAY_OF_MONTH, -1);
        int s = 0;
        while (s < 1000 && days.optInt(key(d), 0) >= TARGET) {
            s++;
            d.add(Calendar.DAY_OF_MONTH, -1);
        }
        return s;
    }

    /** Gleiches Format wie dayKey() in der Seite: 2026-12-26, nach Ortszeit. */
    private static String key(Calendar d) {
        return String.format(Locale.ROOT, "%04d-%02d-%02d",
                d.get(Calendar.YEAR), d.get(Calendar.MONTH) + 1, d.get(Calendar.DAY_OF_MONTH));
    }

    private static PendingIntent refreshIntent(Context c) {
        Intent i = new Intent(c, GoalWidget.class).setAction(REFRESH);
        return PendingIntent.getBroadcast(c, 1, i, PendingIntent.FLAG_UPDATE_CURRENT | PendingIntent.FLAG_IMMUTABLE);
    }

    /** Kurz nach Mitternacht neu zeichnen. Weckt das Handy nicht: kommt beim nächsten Einschalten des Bildschirms. */
    private static void scheduleMidnight(Context c) {
        AlarmManager am = (AlarmManager) c.getSystemService(Context.ALARM_SERVICE);
        if (am == null) return;
        Calendar t = Calendar.getInstance();
        t.add(Calendar.DAY_OF_MONTH, 1);
        t.set(Calendar.HOUR_OF_DAY, 0);
        t.set(Calendar.MINUTE, 0);
        t.set(Calendar.SECOND, 20);
        t.set(Calendar.MILLISECOND, 0);
        try {
            am.set(AlarmManager.RTC, t.getTimeInMillis(), refreshIntent(c));
        } catch (Exception ignored) {
        }
    }
}
