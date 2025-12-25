package com.fastscan.qrcode.ui.home;

import android.content.Context;
import android.animation.ValueAnimator;
import android.graphics.Canvas;
import android.graphics.Paint;
import android.graphics.Path;
import android.graphics.RectF;
import android.util.AttributeSet;
import android.view.View;

import com.fastscan.qrcode.R;
import android.graphics.PorterDuff;
import android.graphics.PorterDuffXfermode;

public class ScannerOverlay extends View {
    private Paint borderPaint;
    private Paint transparentPaint;
    private Paint cornerPaint;
    private Paint scanLinePaint;
    private float scanLineY = 0f;
    private ValueAnimator scanAnimator;
    
    public ScannerOverlay(Context context) {
        super(context);
        init();
    }

    public ScannerOverlay(Context context, AttributeSet attrs) {
        super(context, attrs);
        init();
    }


    private void setupScanAnimation() {
        scanAnimator = ValueAnimator.ofFloat(0f, 1f);
        scanAnimator.setDuration(3000);
        scanAnimator.setRepeatCount(ValueAnimator.INFINITE);
        scanAnimator.setRepeatMode(ValueAnimator.RESTART);
        scanAnimator.addUpdateListener(animation -> {
            scanLineY = animation.getAnimatedFraction() * getHeight();
            invalidate();
        });
        scanAnimator.start();
    }
   
    private void init() {

        transparentPaint = new Paint();
        transparentPaint.setColor(getResources().getColor(R.color.overlay_background, null));
        transparentPaint.setStyle(Paint.Style.FILL);

        cornerPaint = new Paint();
        cornerPaint.setColor(getResources().getColor(R.color.scanner_green, null));
        cornerPaint.setStyle(Paint.Style.STROKE);
        cornerPaint.setStrokeWidth(8f); // độ dày các cạnh
        cornerPaint.setAntiAlias(true);

        scanLinePaint = new Paint();
        scanLinePaint.setColor(getResources().getColor(R.color.scanner_green, null));
        scanLinePaint.setAlpha(100);

        setupScanAnimation();
    }


    @Override
    protected void onDraw(Canvas canvas) {
        super.onDraw(canvas);
    
        int width = getWidth();
        int height = getHeight();
        
        transparentPaint.setXfermode(new PorterDuffXfermode(PorterDuff.Mode.CLEAR));
        canvas.drawRect(0, 0, width, height, transparentPaint);
        transparentPaint.setXfermode(null);
        
        // Vẽ các góc
        int cornerLength = width /9;
        
        // Góc trên trái
        canvas.drawLine(0, cornerLength, 0, 0, cornerPaint);
        canvas.drawLine(0, 0, cornerLength, 0, cornerPaint);
        
        // Góc trên phải
        canvas.drawLine(width-cornerLength, 0, width, 0, cornerPaint);
        canvas.drawLine(width, 0, width, cornerLength, cornerPaint);
        
        // Góc dưới trái
        canvas.drawLine(0, height-cornerLength, 0, height, cornerPaint);
        canvas.drawLine(0, height, cornerLength, height, cornerPaint);
        
        // Góc dưới phải
        canvas.drawLine(width-cornerLength, height, width, height, cornerPaint);
        canvas.drawLine(width, height-cornerLength, width, height, cornerPaint);
        
        // Vẽ scan line
        canvas.drawRect(2, scanLineY, width-2, scanLineY + 4, scanLinePaint);
    }

    @Override
    protected void onDetachedFromWindow() {
        super.onDetachedFromWindow();
        if (scanAnimator != null) {
            scanAnimator.cancel();
        }
    }
}