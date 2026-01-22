package com.speedelevator.payment.utils;

import android.content.Context;
import android.content.Intent;
import android.net.Uri;

import java.io.File;
import java.io.FileWriter;
import java.io.IOException;

public class ExportUtils {

    public static void shareFile(Context context, File file) {

        Intent intent = new Intent(Intent.ACTION_SEND);
        intent.setType("text/csv");
        intent.putExtra(Intent.EXTRA_STREAM, Uri.fromFile(file));
        intent.addFlags(Intent.FLAG_GRANT_READ_URI_PERMISSION);

        context.startActivity(
                Intent.createChooser(intent, "Share via")
        );
    }

    public static File createExportFile(Context context, String fileName)
            throws IOException {

        File dir = new File(context.getExternalFilesDir(null), "exports");
        if (!dir.exists()) dir.mkdirs();

        File file = new File(dir, fileName);
        if (!file.exists()) file.createNewFile();

        return file;
    }
}
