package com.updream.assistant;

import android.content.Context;
import android.webkit.WebStorage;

public class WebStorageUtils {
    public static void clearAll(Context context) {
        WebStorage.getInstance().deleteAllData();
    }
}
