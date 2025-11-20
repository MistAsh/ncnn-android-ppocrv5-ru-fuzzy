package com.tencent.ppocrv5ncnn;

import android.content.Context;
import android.graphics.Canvas;
import android.graphics.Color;
import android.graphics.Paint;
import android.graphics.Rect;
import android.util.AttributeSet;
import android.view.View;

public class ScannerOverlay extends View {
    private Paint paint;
    private Paint dimPaint;
    private Rect frame;

    public ScannerOverlay(Context context, AttributeSet attrs) {
        super(context, attrs);
        paint = new Paint();
        paint.setColor(Color.GREEN);
        paint.setStyle(Paint.Style.STROKE);
        paint.setStrokeWidth(8);

        dimPaint = new Paint();
        dimPaint.setColor(Color.parseColor("#80000000")); // Semi-transparent black
    }

    @Override
    protected void onDraw(Canvas canvas) {
        super.onDraw(canvas);

        int width = getWidth();
        int height = getHeight();

        int frameWidth = (int) (width * 0.9);
        int frameHeight = (int) (height * 0.5);

        int left = (width - frameWidth) / 2;
        int top = (height - frameHeight) / 2;
        int right = left + frameWidth;
        int bottom = top + frameHeight;

        frame = new Rect(left, top, right, bottom);

        // Dim the area outside the frame
        canvas.drawRect(0, 0, width, top, dimPaint);
        canvas.drawRect(0, top, left, bottom, dimPaint);
        canvas.drawRect(right, top, width, bottom, dimPaint);
        canvas.drawRect(0, bottom, width, height, dimPaint);

        canvas.drawRect(frame, paint);
    }
}
