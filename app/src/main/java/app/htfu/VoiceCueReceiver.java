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

import android.content.BroadcastReceiver;
import android.content.Context;
import android.content.Intent;
import android.os.Handler;
import android.os.Looper;

/** HTFU 2.15: speaks one scheduled voice cue (alarm set by VoiceCues.schedule). */
public final class VoiceCueReceiver extends BroadcastReceiver {
    @Override
    public void onReceive(Context ctx, Intent intent) {
        if (intent == null || !VoiceCues.ACTION.equals(intent.getAction())) return;
        String text = intent.getStringExtra("text");
        if (text == null || text.isEmpty()) return;
        final PendingResult pr = goAsync();
        final boolean[] finished = {false};
        final Runnable end = () -> { if (!finished[0]) { finished[0] = true; try { pr.finish(); } catch (Exception ignored) {} } };
        // keep the receiver (and so the process) alive until the phrase is spoken, at most 9 s
        new Handler(Looper.getMainLooper()).postDelayed(end, 9000);
        VoiceCues.speak(ctx, text, end);
    }
}
