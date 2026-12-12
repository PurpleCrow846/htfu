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

/**
 * The macro pie of the Nutrition tab, as pure maths (no Android classes), so the widget and a desktop test use the same numbers.
 * Same rules as the page's nutPieSvg110: calories are split from grams as protein x4, fat x9, carbs x4; the order is
 * Protein, Fat, Carbs; the ring starts at 12 o'clock and runs clockwise; a segment with no calories is skipped; one macro
 * alone is a full ring. The page draws it in a 120 x 120 box: ring radius 44, stroke 22 (so the hole is radius 33).
 */
final class PieMath {
    static final float VIEW = 120f, RADIUS = 44f, STROKE = 22f;

    private PieMath() {}

    static double[] kcal(double protein, double fat, double carbs) {
        return new double[] { protein * 4, fat * 9, carbs * 4 };
    }

    /** Share of each macro in percent (unrounded), all 0 when nothing is logged. */
    static double[] percent(double protein, double fat, double carbs) {
        double[] kc = kcal(protein, fat, carbs);
        double tot = kc[0] + kc[1] + kc[2];
        if (!(tot > 0)) return new double[] { 0, 0, 0 };
        return new double[] { kc[0] / tot * 100, kc[1] / tot * 100, kc[2] / tot * 100 };
    }

    /** The label percent the app shows: Math.round, like JavaScript's Math.round for these non-negative values. */
    static int labelPercent(double pct) {
        return (int) Math.floor(pct + 0.5);
    }

    /**
     * Arc per macro as {startDegrees, sweepDegrees}, 0 degrees at 3 o'clock and clockwise positive (the Canvas.drawArc and
     * java.awt convention for a clockwise sweep). The ring starts at -90 (12 o'clock). Sweep is 0 for a macro without calories.
     */
    static float[][] arcs(double protein, double fat, double carbs) {
        double[] kc = kcal(protein, fat, carbs);
        double tot = kc[0] + kc[1] + kc[2];
        float[][] out = new float[3][2];
        if (!(tot > 0)) return out;
        double a0 = -90;
        for (int i = 0; i < 3; i++) {
            if (kc[i] <= 0) continue;
            double sweep = kc[i] >= tot - 1e-9 ? 360 : kc[i] / tot * 360;
            out[i][0] = (float) a0;
            out[i][1] = (float) sweep;
            a0 += sweep;
        }
        return out;
    }

    static boolean empty(double protein, double fat, double carbs) {
        double[] kc = kcal(protein, fat, carbs);
        return !(kc[0] + kc[1] + kc[2] > 0);
    }
}
