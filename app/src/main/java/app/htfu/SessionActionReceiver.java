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

/** HTFU 2.17: Set done / Skip rest buttons on the workout notification. Not exported. */
public class SessionActionReceiver extends BroadcastReceiver {
    @Override
    public void onReceive(Context context, Intent intent) {
        if (intent == null || !SessionNotify.ACTION.equals(intent.getAction())) return;
        SessionNotify.onAction(context, intent.getStringExtra("act"), intent.getStringExtra("token"));
    }
}
