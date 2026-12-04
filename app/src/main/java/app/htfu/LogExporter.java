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

import android.content.Intent;
import android.net.Uri;
import android.util.Log;
import android.widget.Toast;
import java.io.ByteArrayOutputStream;
import java.io.File;
import java.io.FileOutputStream;
import java.util.zip.ZipEntry;
import java.util.zip.ZipOutputStream;
import org.json.JSONArray;
import org.json.JSONObject;

/* loaded from: classes.dex */
public class LogExporter {
    private static final String TAG = "HTFU";

    static String safeName(String str) {
        if (str == null || str.isEmpty()) {
            return "share.json";
        }
        return str.replaceAll("[\\\\/:*?\"<>|]", "-");
    }

    public static void shareJson(MainActivity mainActivity, String str, String str2, String str3, String str4) {
        try {
            File file = new File(mainActivity.getCacheDir(), "exports");
            if (!file.exists()) {
                file.mkdirs();
            }
            File file2 = new File(file, safeName(str2));
            FileOutputStream fileOutputStream = new FileOutputStream(file2);
            fileOutputStream.write(str.getBytes("UTF-8"));
            fileOutputStream.close();
            Uri parse = Uri.parse("content://app.htfu.export/" + file2.getName());
            Intent intent = new Intent("android.intent.action.SEND");
            intent.setType(file2.getName().endsWith(".csv") ? "text/csv" : "application/json");
            intent.putExtra("android.intent.extra.STREAM", parse);
            if (str4 == null || str4.isEmpty()) {
                str4 = str3;
            }
            if (str4 != null && !str4.isEmpty()) {
                intent.putExtra("android.intent.extra.TEXT", str4);
                intent.putExtra("android.intent.extra.SUBJECT", str4);
            }
            intent.addFlags(1);
            if (str3 == null) {
                str3 = "Share";
            }
            mainActivity.startActivity(Intent.createChooser(intent, str3));
        } catch (Exception e) {
            Log.e(TAG, "shareJson failed", e);
            Toast.makeText(mainActivity, "Could not share.", 0).show();
        }
    }

    /* 1.13: share a picture of a log. The page draws a PNG on a canvas and passes it as base64 (with or
       without a "data:image/png;base64," prefix). The decoded bytes go to cache/exports, the same folder
       ExportProvider already serves, and are shared as image/png with the caption as text. */
    static String pngName(String str) {
        String n = (str == null || str.isEmpty()) ? "htfu.png" : safeName(str);
        if (!n.toLowerCase(java.util.Locale.ROOT).endsWith(".png")) {
            int dot = n.lastIndexOf('.');
            n = (dot > 0 ? n.substring(0, dot) : n) + ".png";
        }
        return n;
    }

    static String stripDataUrl(String str) {
        if (str == null) return "";
        int comma = str.startsWith("data:") ? str.indexOf(',') : -1;
        return comma >= 0 ? str.substring(comma + 1) : str;
    }

    static boolean isPng(byte[] b) {
        return b != null && b.length > 8 && (b[0] & 0xff) == 0x89 && b[1] == 'P' && b[2] == 'N' && b[3] == 'G'
                && b[4] == 0x0d && b[5] == 0x0a && b[6] == 0x1a && b[7] == 0x0a;
    }

    /** Pure-Java part of sharePng (tested off-device): writes PNG bytes as a direct child of dir. */
    static File writePng(File dir, String name, byte[] data) throws java.io.IOException {
        if (!isPng(data)) throw new java.io.IOException("not a PNG");
        if (!dir.exists()) dir.mkdirs();
        File f = new File(dir, pngName(name));
        FileOutputStream out = new FileOutputStream(f);
        try {
            out.write(data);
        } finally {
            out.close();
        }
        return f;
    }

    public static void sharePng(MainActivity mainActivity, String base64Png, String name, String title, String caption) {
        try {
            byte[] data = android.util.Base64.decode(stripDataUrl(base64Png), android.util.Base64.DEFAULT);
            File f = writePng(new File(mainActivity.getCacheDir(), "exports"), name, data);
            Uri uri = Uri.parse("content://app.htfu.export/" + f.getName());
            Intent intent = new Intent("android.intent.action.SEND");
            intent.setType("image/png");
            intent.putExtra("android.intent.extra.STREAM", uri);
            if (caption != null && !caption.isEmpty()) {
                intent.putExtra("android.intent.extra.TEXT", caption);
                intent.putExtra("android.intent.extra.SUBJECT", caption);
            }
            intent.addFlags(1);
            mainActivity.startActivity(Intent.createChooser(intent, (title == null || title.isEmpty()) ? "Share" : title));
        } catch (Exception e) {
            Log.e(TAG, "sharePng failed", e);
            Toast.makeText(mainActivity, "Could not share the picture.", 0).show();
        }
    }

    public static void share(MainActivity mainActivity, String str) {
        try {
            if (str == null) {
                str = "[]";
            }
            JSONArray jSONArray = new JSONArray(str);
            File file = new File(mainActivity.getCacheDir(), "exports");
            if (!file.exists()) {
                file.mkdirs();
            }
            File file2 = new File(file, "htfu-log.xlsx");
            FileOutputStream fileOutputStream = new FileOutputStream(file2);
            fileOutputStream.write(xlsx(jSONArray));
            fileOutputStream.close();
            Uri parse = Uri.parse("content://app.htfu.export/" + file2.getName());
            Intent intent = new Intent("android.intent.action.SEND");
            intent.setType("application/vnd.openxmlformats-officedocument.spreadsheetml.sheet");
            intent.putExtra("android.intent.extra.STREAM", parse);
            intent.putExtra("android.intent.extra.SUBJECT", "HTFU log");
            intent.addFlags(1);
            mainActivity.startActivity(Intent.createChooser(intent, "Export log"));
        } catch (Exception e) {
            Log.e(TAG, "export failed", e);
            Toast.makeText(mainActivity, "Could not export the log.", 0).show();
        }
    }

    public static void backup(final MainActivity mainActivity, String str, String str2) {
        if (str2 == null) {
            str2 = "htfu-backup.json";
        }
        try {
            String safeName = safeName(str2);
            if (str == null) {
                str = "{}";
            }
            mainActivity.pendingBackupJson = str;
            final MainActivity ma0 = mainActivity; final String s0 = str;
            new Thread(new Runnable() {
                @Override
                public final void run() {
                    LogExporter.lambda$backup$0(ma0, s0);
                }
            }).start();
            Intent intent = new Intent("android.intent.action.CREATE_DOCUMENT");
            intent.addCategory("android.intent.category.OPENABLE");
            intent.setType("application/json");
            intent.putExtra("android.intent.extra.TITLE", safeName);
            mainActivity.startActivityForResult(intent, 45);
        } catch (Exception e) {
            Log.e(TAG, "backup failed", e);
            Toast.makeText(mainActivity, "Could not create backup.", 0).show();
        }
    }

    public static /* synthetic */ void lambda$backup$0(MainActivity mainActivity, String str) {
        try {
            FileOutputStream fileOutputStream = new FileOutputStream(new File(mainActivity.getCacheDir(), "pending-backup.json"));
            fileOutputStream.write(str.getBytes("UTF-8"));
            fileOutputStream.close();
        } catch (Exception e) {
            Log.e(TAG, "cache backup failed", e);
        }
    }

    static byte[] xlsx(JSONArray jSONArray) throws Exception {
        ByteArrayOutputStream byteArrayOutputStream = new ByteArrayOutputStream();
        ZipOutputStream zipOutputStream = new ZipOutputStream(byteArrayOutputStream);
        put(zipOutputStream, "[Content_Types].xml", contentTypes());
        put(zipOutputStream, "_rels/.rels", rootRels());
        put(zipOutputStream, "xl/workbook.xml", workbook());
        put(zipOutputStream, "xl/_rels/workbook.xml.rels", workbookRels());
        put(zipOutputStream, "xl/worksheets/sheet1.xml", sheet(jSONArray));
        zipOutputStream.close();
        return byteArrayOutputStream.toByteArray();
    }

    static void put(ZipOutputStream zipOutputStream, String str, String str2) throws Exception {
        zipOutputStream.putNextEntry(new ZipEntry(str));
        zipOutputStream.write(str2.getBytes("UTF-8"));
        zipOutputStream.closeEntry();
    }

    static String contentTypes() {
        return "<?xml version=\"1.0\" encoding=\"UTF-8\"?><Types xmlns=\"http://schemas.openxmlformats.org/package/2006/content-types\"><Default Extension=\"rels\" ContentType=\"application/vnd.openxmlformats-package.relationships+xml\"/><Default Extension=\"xml\" ContentType=\"application/xml\"/><Override PartName=\"/xl/workbook.xml\" ContentType=\"application/vnd.openxmlformats-officedocument.spreadsheetml.sheet.main+xml\"/><Override PartName=\"/xl/worksheets/sheet1.xml\" ContentType=\"application/vnd.openxmlformats-officedocument.spreadsheetml.worksheet+xml\"/></Types>";
    }

    static String rootRels() {
        return "<?xml version=\"1.0\" encoding=\"UTF-8\"?><Relationships xmlns=\"http://schemas.openxmlformats.org/package/2006/relationships\"><Relationship Id=\"rId1\" Type=\"http://schemas.openxmlformats.org/officeDocument/2006/relationships/officeDocument\" Target=\"xl/workbook.xml\"/></Relationships>";
    }

    static String workbook() {
        return "<?xml version=\"1.0\" encoding=\"UTF-8\"?><workbook xmlns=\"http://schemas.openxmlformats.org/spreadsheetml/2006/main\" xmlns:r=\"http://schemas.openxmlformats.org/officeDocument/2006/relationships\"><sheets><sheet name=\"Log\" sheetId=\"1\" r:id=\"rId1\"/></sheets></workbook>";
    }

    static String workbookRels() {
        return "<?xml version=\"1.0\" encoding=\"UTF-8\"?><Relationships xmlns=\"http://schemas.openxmlformats.org/package/2006/relationships\"><Relationship Id=\"rId1\" Type=\"http://schemas.openxmlformats.org/officeDocument/2006/relationships/worksheet\" Target=\"worksheets/sheet1.xml\"/></Relationships>";
    }

    static String sheet(JSONArray jSONArray) throws Exception {
        StringBuilder sb = new StringBuilder();
        sb.append("<?xml version=\"1.0\" encoding=\"UTF-8\"?>");
        sb.append("<worksheet xmlns=\"http://schemas.openxmlformats.org/spreadsheetml/2006/main\"><sheetData>");
        int i = 7;
        sb.append(row(1, new String[]{"Date", "Plan", "Session", "Detail", "Total", "Score", "Kind"}, null));
        int i2 = 0;
        while (i2 < jSONArray.length()) {
            JSONObject jSONObject = jSONArray.getJSONObject(i2);
            String[] strArr = new String[i];
            strArr[0] = jSONObject.optString("date");
            strArr[1] = jSONObject.optString("plan");
            strArr[2] = jSONObject.optString("session");
            strArr[3] = jSONObject.optString("detail");
            strArr[4] = null;
            strArr[5] = jSONObject.optString("score");
            strArr[6] = jSONObject.optString("kind");
            Integer[] numArr = new Integer[i];
            numArr[0] = null;
            numArr[1] = null;
            numArr[2] = null;
            numArr[3] = null;
            numArr[4] = Integer.valueOf(jSONObject.optInt("total"));
            numArr[5] = null;
            numArr[6] = null;
            sb.append(row(i2 + 2, strArr, numArr));
            i2++;
            i = 7;
        }
        sb.append("</sheetData></worksheet>");
        return sb.toString();
    }

    static String row(int i, String[] strArr, Integer[] numArr) {
        StringBuilder sb = new StringBuilder();
        sb.append("<row r=\"").append(i).append("\">");
        String[] strArr2 = {"A", "B", "C", "D", "E", "F", "G"};
        for (int i2 = 0; i2 < 7; i2++) {
            sb.append("<c r=\"").append(strArr2[i2]).append(i).append("\"");
            if (numArr == null || numArr[i2] == null) {
                sb.append(" t=\"inlineStr\"><is><t>").append(esc(strArr == null ? "" : strArr[i2])).append("</t></is></c>");
            } else {
                sb.append("><v>").append(numArr[i2]).append("</v></c>");
            }
        }
        sb.append("</row>");
        return sb.toString();
    }

    static String esc(String str) {
        return str == null ? "" : str.replace("&", "&amp;").replace("<", "&lt;").replace(">", "&gt;").replace("\"", "&quot;");
    }
}
