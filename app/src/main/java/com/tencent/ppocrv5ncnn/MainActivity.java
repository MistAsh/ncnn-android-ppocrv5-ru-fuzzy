package com.tencent.ppocrv5ncnn;

import android.Manifest;
import android.app.Activity;
import android.app.AlertDialog;
import android.content.Intent;
import android.content.pm.PackageManager;
import android.graphics.Bitmap;
import android.graphics.PixelFormat;
import android.graphics.Rect;
import android.os.Bundle;
import android.os.Handler;
import android.os.Looper;
import android.view.PixelCopy;
import android.util.Log;
import android.view.SurfaceHolder;
import android.view.SurfaceView;
import android.view.View;
import android.view.WindowManager;
import android.widget.Button;
import android.support.v4.app.ActivityCompat;
import android.support.v4.content.ContextCompat;

import com.tencent.ppocrv5ncnn.db.DatabaseHelper;
import com.tencent.ppocrv5ncnn.db.DbManager;
import com.tencent.ppocrv5ncnn.db.Department;

import java.io.IOException;
import java.util.List;

public class MainActivity extends Activity implements SurfaceHolder.Callback {
    public static final int REQUEST_CAMERA = 100;
    private static final String TAG = "MainActivity";

    private PPOCRv5Ncnn ppocrv5ncnn = new PPOCRv5Ncnn();
    private int facing = 1; // Start with the rear camera

    private SurfaceView cameraView;
    private ScannerOverlay scannerOverlay;
    private DbManager dbManager;

    @Override
    public void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.main);

        getWindow().addFlags(WindowManager.LayoutParams.FLAG_KEEP_SCREEN_ON);

        cameraView = (SurfaceView) findViewById(R.id.cameraview);
        scannerOverlay = (ScannerOverlay) findViewById(R.id.scanner_overlay);

        cameraView.getHolder().setFormat(PixelFormat.RGBA_8888);
        cameraView.getHolder().addCallback(this);

        DatabaseHelper dbHelper = new DatabaseHelper(this);
        try {
            dbHelper.createDataBase();
        } catch (IOException ioe) {
            throw new Error("Unable to create database");
        }
        dbManager = new DbManager(this);

        Button buttonRecognize = (Button) findViewById(R.id.buttonRecognize);
        buttonRecognize.setOnClickListener(new View.OnClickListener() {
            @Override
            public void onClick(View v) {
                recognize();
            }
        });

        reload();
    }

    private void reload() {
        boolean ret_init = ppocrv5ncnn.loadModel(getAssets(), 0, 0, 0);
        if (!ret_init) {
            Log.e(TAG, "ppocrv5ncnn loadModel failed");
        }
    }

    private void recognize() {
        Bitmap bitmap = Bitmap.createBitmap(cameraView.getWidth(), cameraView.getHeight(), Bitmap.Config.ARGB_8888);
        Rect frame = new Rect(
                (int) (cameraView.getWidth() * 0.05),
                (int) (cameraView.getHeight() * 0.25),
                (int) (cameraView.getWidth() * 0.95),
                (int) (cameraView.getHeight() * 0.75)
        );

        PixelCopy.request(cameraView, bitmap, new PixelCopy.OnPixelCopyFinishedListener() {
            @Override
            public void onPixelCopyFinished(int copyResult) {
                if (copyResult == PixelCopy.SUCCESS) {
                    Bitmap croppedBitmap = Bitmap.createBitmap(bitmap, frame.left, frame.top, frame.width(), frame.height());
                    OcrResult[] results = ppocrv5ncnn.detect(croppedBitmap);

                    if (results != null) {
                        StringBuilder recognizedTextBuilder = new StringBuilder();
                        for (OcrResult result : results) {
                            recognizedTextBuilder.append(result.text).append(" ");
                        }
                        String recognizedText = recognizedTextBuilder.toString().trim();
                        Log.d(TAG, "OCR Result: " + recognizedText);

                        Department bestMatch = RecognitionMatcher.findBestMatch(recognizedText, dbManager);

                        runOnUiThread(new Runnable() {
                            @Override
                            public void run() {
                                if (bestMatch != null) {
                                    Intent intent = new Intent(MainActivity.this, DepartmentActivity.class);
                                    intent.putExtra("departmentId", bestMatch.getId());
                                    startActivity(intent);
                                } else {
                                    new AlertDialog.Builder(MainActivity.this)
                                            .setTitle("Recognized Text")
                                            .setMessage(recognizedText)
                                            .setPositiveButton(android.R.string.ok, null)
                                            .show();
                                }
                            }
                        });
                    } else {
                        Log.d(TAG, "OCR Result: null");
                    }
                }
            }
        }, new Handler(Looper.getMainLooper()));
    }

    @Override
    public void surfaceChanged(SurfaceHolder holder, int format, int width, int height) {
        ppocrv5ncnn.setOutputWindow(holder.getSurface());
    }

    @Override
    public void surfaceCreated(SurfaceHolder holder) {
    }

    @Override
    public void surfaceDestroyed(SurfaceHolder holder) {
    }

    @Override
    public void onResume() {
        super.onResume();

        if (ContextCompat.checkSelfPermission(getApplicationContext(), Manifest.permission.CAMERA) == PackageManager.PERMISSION_DENIED) {
            ActivityCompat.requestPermissions(this, new String[]{Manifest.permission.CAMERA}, REQUEST_CAMERA);
        }

        ppocrv5ncnn.openCamera(facing);
    }

    @Override
    public void onPause() {
        super.onPause();

        ppocrv5ncnn.closeCamera();
    }
}
