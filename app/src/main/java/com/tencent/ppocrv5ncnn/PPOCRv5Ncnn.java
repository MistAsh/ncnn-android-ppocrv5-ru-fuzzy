package com.tencent.ppocrv5ncnn;

import android.content.res.AssetManager;
import android.graphics.Bitmap;
import android.view.Surface;
import java.util.Arrays;
import java.util.Comparator;

public class PPOCRv5Ncnn
{
    public native boolean loadModel(AssetManager mgr, int modelid, int sizeid, int cpugpu);
    public native OcrResult[] detectNative(Bitmap bitmap);
    public native boolean openCamera(int facing);
    public native boolean closeCamera();
    public native boolean setOutputWindow(Surface surface);

    public OcrResult[] detect(Bitmap bitmap) {
        OcrResult[] results = detectNative(bitmap);
        if (results == null) {
            return null;
        }
        Arrays.sort(results, new Comparator<OcrResult>() {
            @Override
            public int compare(OcrResult o1, OcrResult o2) {
                if (o1.box1y < o2.box1y) {
                    return -1;
                }
                if (o1.box1y > o2.box1y) {
                    return 1;
                }
                return Integer.compare(o1.box1x, o2.box1x);
            }
        });
        return results;
    }

    static {
        System.loadLibrary("ppocrv5ncnn");
    }
}