// SPDX-License-Identifier: GPL-3.0-or-later
// HTFU - https://htfu.app/
//
// Copyright (C) 2026 PurpleCrow846
//
// HTFU is free software: you can redistribute it and/or modify it under the terms of the GNU General Public License as published by the Free Software Foundation, either version 3 of the License, or (at your option) any later version.
//
// HTFU is distributed in the hope that it will be useful, but WITHOUT ANY WARRANTY; without even the implied warranty of MERCHANTABILITY or FITNESS FOR A PARTICULAR PURPOSE. See the GNU General Public License for more details.
//
// You should have received a copy of the GNU General Public License along with HTFU. If not, see the LICENSE file.
package app.htfu;

import android.app.PendingIntent;
import android.appwidget.AppWidgetManager;
import android.appwidget.AppWidgetProvider;
import android.content.ComponentName;
import android.content.Context;
import android.content.SharedPreferences;
import android.graphics.Bitmap;
import android.graphics.Canvas;
import android.graphics.Paint;
import android.graphics.RectF;
import android.text.SpannableStringBuilder;
import android.text.Spanned;
import android.text.style.ForegroundColorSpan;
import android.widget.RemoteViews;
import java.util.Calendar;
import java.util.Locale;
import org.json.JSONObject;

/**
 * 1.17: "HTFU Nutrition" home-screen widget. Today's calories and the same macro pie as the Nutrition tab (protein, fat, carbs, in the
 * app's colours, split by protein x4, fat x9, carbs x4 kcal per gram), with Add food and Scan barcode buttons. The pie is a Bitmap drawn
 * with Canvas (no WebView). It reads the "nut" part of the summary the page already sends, follows the same theme colours as the
 * workouts widget, and tapping it opens the Nutrition tab. Add food and Scan barcode use the existing deep links (ACTION_ADD / ACTION_SCAN),
 * so the barcode is still read from a photo taken by the camera app: HTFU has no camera permission.
 */
public class NutritionWidget extends AppWidgetProvider {
    static final String ACTION_NUTRITION = "app.htfu.OPEN_NUTRITION";
    static final int REQ_NUTRITION = 14;
    static final int REQ_ADD = TodayWidget.REQ_ADD;
    static final int REQ_SCAN = TodayWidget.REQ_SCAN;
    static final int BITMAP_PX = 288;

    @Override
    public void onUpdate(Context context, AppWidgetManager manager, int[] ids) {
        for (int id : ids) update(context, manager, id);
    }

    @Override
    public void onAppWidgetOptionsChanged(Context context, AppWidgetManager manager, int widgetId, android.os.Bundle newOptions) {
        update(context, manager, widgetId);
    }

    @Override
    public void onEnabled(Context context) {
        TodayWidget.scheduleMidnight(context);
    }

    static void updateAll(Context context) {
        AppWidgetManager m = AppWidgetManager.getInstance(context);
        for (int id : m.getAppWidgetIds(new ComponentName(context, NutritionWidget.class))) update(context, m, id);
    }

    /** What the widget shows, taken from the summary JSON. Food of another day counts as nothing logged. */
    static final class Model {
        double kcal, goal, p, f, c;
        int colP = 0xFF5BC0EB, colF = 0xFFF4A261, colC = 0xFF7DCE82, colLine = 0xFF3A342A;
    }

    static Model model(JSONObject o, String today) {
        Model m = new Model();
        JSONObject n = o == null ? null : o.optJSONObject("nut");
        if (n == null) return m;
        m.goal = Math.max(0, n.optDouble("goal", 0));
        m.colP = TodayWidget.color(n, "colP", m.colP);
        m.colF = TodayWidget.color(n, "colF", m.colF);
        m.colC = TodayWidget.color(n, "colC", m.colC);
        m.colLine = TodayWidget.color(n, "line", m.colLine);
        if (today.equals(n.optString("day", ""))) {
            m.kcal = Math.max(0, n.optDouble("kcal", 0));
            m.p = Math.max(0, n.optDouble("p", 0));
            m.f = Math.max(0, n.optDouble("f", 0));
            m.c = Math.max(0, n.optDouble("c", 0));
        }
        return m;
    }

    static String num(double v) {
        return String.format(Locale.US, "%,d", Math.round(v));
    }

    /** The pie as a transparent Bitmap: the page's 120 x 120 geometry (ring radius 44, stroke 22) scaled to px. */
    static Bitmap pie(Model m, int px) {
        Bitmap bmp = Bitmap.createBitmap(px, px, Bitmap.Config.ARGB_8888);
        Canvas cv = new Canvas(bmp);
        float k = px / PieMath.VIEW, c = px / 2f, r = PieMath.RADIUS * k;
        Paint paint = new Paint(Paint.ANTI_ALIAS_FLAG);
        paint.setStyle(Paint.Style.STROKE);
        paint.setStrokeWidth(PieMath.STROKE * k);
        RectF oval = new RectF(c - r, c - r, c + r, c + r);
        if (PieMath.empty(m.p, m.f, m.c)) {
            paint.setColor(m.colLine);
            cv.drawArc(oval, 0, 360, false, paint);
            return bmp;
        }
        float[][] arcs = PieMath.arcs(m.p, m.f, m.c);
        int[] cols = { m.colP, m.colF, m.colC };
        for (int i = 0; i < 3; i++) {
            if (arcs[i][1] <= 0) continue;
            paint.setColor(cols[i]);
            if (arcs[i][1] >= 360) cv.drawOval(oval, paint); // one macro alone: a full ring, no seam
            else cv.drawArc(oval, arcs[i][0], arcs[i][1], false, paint);
        }
        return bmp;
    }

    static CharSequence legend(int dot, int ink, String name, double pct, double grams) {
        SpannableStringBuilder s = new SpannableStringBuilder("\u25CF ");
        s.setSpan(new ForegroundColorSpan(dot), 0, 1, Spanned.SPAN_EXCLUSIVE_EXCLUSIVE);
        int from = s.length();
        s.append(name).append(' ').append(String.valueOf(PieMath.labelPercent(pct))).append("% \u00B7 ").append(num(grams)).append(" g");
        s.setSpan(new ForegroundColorSpan(ink), from, s.length(), Spanned.SPAN_EXCLUSIVE_EXCLUSIVE);
        return s;
    }

    static void update(Context context, AppWidgetManager manager, int widgetId) {
        SharedPreferences prefs = context.getSharedPreferences(TodayWidget.PREFS, 0);
        String raw = prefs.getString(TodayWidget.KEY, "");
        JSONObject o = null;
        boolean dark = true;
        try {
            if (raw != null && raw.length() > 2) {
                o = new JSONObject(raw);
                dark = o.optBoolean("dark", true);
            }
        } catch (Exception e) {
            o = null;
        }
        int bg = TodayWidget.color(o, "bg", dark ? 0xFF14120E : 0xFFF6F1E8);
        int ink = TodayWidget.color(o, "ink", dark ? 0xFFF4EFE6 : 0xFF1C1915);
        int sub = TodayWidget.color(o, "sub", dark ? 0xFFD7D0C4 : 0xFF3A342C);
        int accent = TodayWidget.color(o, "accent", 0xFFE85D04);
        int onAccent = TodayWidget.color(o, "onAccent", 0xFF1A0E05);
        int accentText = TodayWidget.color(o, dark ? "accentTextDark" : "accentTextLight", dark ? 0xFFE07A3D : 0xFFB45309);
        Model m = model(o, TodayWidget.ymd(Calendar.getInstance()));

        boolean compact = TodayWidget.isCompact(manager, widgetId);
        RemoteViews v = new RemoteViews(context.getPackageName(), compact ? R.layout.widget_nutrition_compact : R.layout.widget_nutrition);
        double[] pct = PieMath.percent(m.p, m.f, m.c);
        boolean none = PieMath.empty(m.p, m.f, m.c);
        v.setInt(R.id.widget_nut_root, "setBackgroundColor", bg);
        v.setTextViewText(R.id.widget_nut_title, "Nutrition \u00B7 Today");
        v.setTextColor(R.id.widget_nut_title, ink);
        v.setImageViewBitmap(R.id.widget_nut_pie, pie(m, BITMAP_PX));
        v.setContentDescription(R.id.widget_nut_pie, none ? "No food logged today"
                : "Calories from protein " + PieMath.labelPercent(pct[0]) + "%, fat " + PieMath.labelPercent(pct[1]) + "%, carbs " + PieMath.labelPercent(pct[2]) + "%");
        v.setTextViewText(R.id.widget_nut_kcal, num(m.kcal));
        v.setTextColor(R.id.widget_nut_kcal, ink);
        v.setTextColor(R.id.widget_nut_unit, sub);
        String goalLine;
        if (m.goal > 0) {
            double left = m.goal - m.kcal;
            goalLine = left >= 0 ? num(left) + " kcal left of " + num(m.goal) : num(-left) + " kcal over " + num(m.goal);
        } else {
            goalLine = none ? "No food logged yet" : "kcal eaten today";
        }
        v.setTextViewText(R.id.widget_nut_goal, goalLine);
        v.setTextColor(R.id.widget_nut_goal, accentText);
        v.setTextViewText(R.id.widget_nut_p, legend(m.colP, ink, "Protein", pct[0], m.p));
        v.setTextViewText(R.id.widget_nut_f, legend(m.colF, ink, "Fat", pct[1], m.f));
        v.setTextViewText(R.id.widget_nut_c, legend(m.colC, ink, "Carbs", pct[2], m.c));
        v.setInt(R.id.widget_nut_add, "setBackgroundColor", accent);
        v.setTextColor(R.id.widget_nut_add, onAccent);
        int muted = TodayWidget.mix(bg, ink, dark ? 0.14f : 0.10f);
        v.setInt(R.id.widget_nut_scan, "setBackgroundColor", muted);
        v.setTextColor(R.id.widget_nut_scan, ink);

        PendingIntent open = TodayWidget.openApp(context, ACTION_NUTRITION, "nutrition", REQ_NUTRITION);
        v.setOnClickPendingIntent(R.id.widget_nut_root, open);
        v.setOnClickPendingIntent(R.id.widget_nut_pie, open);
        v.setOnClickPendingIntent(R.id.widget_nut_add, TodayWidget.openApp(context, TodayWidget.ACTION_ADD, "add", REQ_ADD));
        v.setOnClickPendingIntent(R.id.widget_nut_scan, TodayWidget.openApp(context, TodayWidget.ACTION_SCAN, "scan", REQ_SCAN));
        manager.updateAppWidget(widgetId, v);
    }
}
