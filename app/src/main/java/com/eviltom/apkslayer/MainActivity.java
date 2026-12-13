package com.eviltom.apkslayer;

import android.Manifest;
import android.content.Intent;
import android.content.pm.PackageManager;
import android.net.Uri;
import android.os.Bundle;
import android.os.Environment;
import android.util.Log;
import android.widget.Button;
import android.widget.Toast;
import androidx.activity.result.ActivityResultLauncher;
import androidx.activity.result.contract.ActivityResultContracts;
import androidx.appcompat.app.AppCompatActivity;

import java.io.File;

public class MainActivity extends AppCompatActivity {

    private static final String TAG = "APK-Slayer";
    private ActivityResultLauncher<Intent> filePicker;

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_main);

        Button pickBtn = findViewById(R.id.pick_apk);
        Button decompileBtn = findViewById(R.id.decompile_apk);

        requestPermissions();

        filePicker = registerForActivityResult(
                new ActivityResultContracts.StartActivityForResult(),
                result -> {
                    if (result.getResultCode() == RESULT_OK) {
                        Uri selectedFile = result.getData().getData();
                        handleApk(selectedFile);
                    }
                }
        );

        pickBtn.setOnClickListener(v -> {
            Intent intent = new Intent(Intent.ACTION_GET_CONTENT);
            intent.setType("application/vnd.android.package-archive");
            filePicker.launch(intent);
        });

        decompileBtn.setOnClickListener(v -> startDecompilation());
    }

    private void requestPermissions() {
        String[] perms = {Manifest.permission.READ_EXTERNAL_STORAGE, Manifest.permission.WRITE_EXTERNAL_STORAGE};
        if (checkSelfPermission(perms[0]) != PackageManager.PERMISSION_GRANTED) {
            requestPermissions(perms, 1001);
        }
    }

    private void handleApk(Uri uri) {
        String path = getPathFromUri(uri);
        Toast.makeText(this, "APK Loaded: " + path, Toast.LENGTH_LONG).show();
        Log.d(TAG, "Selected: " + path);
    }

    private void startDecompilation() {
        new Thread(() -> {
            try {
                String inputApk = Environment.getExternalStorageDirectory() + "/Download/sample.apk";
                String outputDir = getFilesDir() + "/unpacked";
                new File(output aggressivedeob(inputApk, outputDir);
                runOnUiThread(() -> Toast.makeText(MainActivity.this, "Decompiled! Check internal storage.", Toast.LENGTH_LONG).show());
            } catch (Exception e) {
                Log.e(TAG, "Decompile failed", e);
                runOnUiThread(() -> Toast.makeText(MainActivity.this, "Error: " + e.getMessage(), Toast.LENGTH_SHORT).show());
            }
        }).start();
    }

    private String getPathFromUri(Uri uri) {
        return new File(getFilesDir(), "temp.apk").getAbsolutePath(); // simplified
    }

    // === Native Decompiler Entry (JNI bridge) ===
    static {
        System.loadLibrary("decompiler");
    }

    private native void aggressivedeob(String apkPath, String outputPath);
}
