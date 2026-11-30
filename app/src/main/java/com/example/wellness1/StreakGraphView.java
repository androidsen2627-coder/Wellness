package com.example.wellness1;

import android.content.Context;
import android.graphics.Canvas;
import android.graphics.LinearGradient;
import android.graphics.Paint;
import android.graphics.Path;
import android.graphics.Shader;
import android.util.AttributeSet;
import android.view.View;

import androidx.annotation.NonNull;
import androidx.annotation.Nullable;
import androidx.core.content.ContextCompat;

public class StreakGraphView extends View {

    private long totalDays = 1;
    private Paint linePaint;
    private Paint fillPaint;
    private Paint pointPaint;
    private Path path;
    private Path fillPath;
    private float[] cachedValues = new float[0];

    public StreakGraphView(Context context) {
        super(context);
        init();
    }

    public StreakGraphView(Context context, @Nullable AttributeSet attrs) {
        super(context, attrs);
        init();
    }

    public StreakGraphView(Context context, @Nullable AttributeSet attrs, int defStyleAttr) {
        super(context, attrs, defStyleAttr);
        init();
    }

    private void init() {
        linePaint = new Paint(Paint.ANTI_ALIAS_FLAG);
        linePaint.setColor(ContextCompat.getColor(getContext(), R.color.colorPrimaryDark));
        linePaint.setStrokeWidth(3f);
        linePaint.setStyle(Paint.Style.STROKE);
        linePaint.setStrokeCap(Paint.Cap.ROUND);
        linePaint.setStrokeJoin(Paint.Join.ROUND);

        fillPaint = new Paint(Paint.ANTI_ALIAS_FLAG);
        fillPaint.setStyle(Paint.Style.FILL);

        pointPaint = new Paint(Paint.ANTI_ALIAS_FLAG);
        pointPaint.setColor(ContextCompat.getColor(getContext(), R.color.colorPrimaryDark));
        pointPaint.setStyle(Paint.Style.FILL);

        path = new Path();
        fillPath = new Path();
    }

    public void setDays(long days) {
        this.totalDays = Math.max(1, days);
        int n = (int) this.totalDays;
        if (cachedValues.length != n) {
            cachedValues = new float[n];
        }
        for (int i = 0; i < n; i++) {
            float progress = 50f + 50f * ((float) (i + 1) / n);
            progress += (float) (Math.sin(i * 0.8) * 10f);
            if (progress > 100f) progress = 100f;
            if (progress < 10f) progress = 10f;
            cachedValues[i] = progress;
        }
        invalidate();
    }

    @Override
    protected void onSizeChanged(int w, int h, int oldw, int oldh) {
        super.onSizeChanged(w, h, oldw, oldh);
        if (w > 0 && h > 0) {
            int colorStart = ContextCompat.getColor(getContext(), R.color.colorPrimary);
            LinearGradient shader = new LinearGradient(0, 0, 0, h,
                    colorStart & 0x66FFFFFF, 0x00FFFFFF, Shader.TileMode.CLAMP);
            fillPaint.setShader(shader);
        }
    }

    @Override
    protected void onDraw(@NonNull Canvas canvas) {
        super.onDraw(canvas);

        int width = getWidth();
        int height = getHeight();
        if (width <= 0 || height <= 0) return;

        int n = (int) totalDays;
        if (cachedValues.length != n) {
            setDays(n);
        }

        float padding = 8f;
        float usableWidth = width - (padding * 2);
        float usableHeight = height - (padding * 2);

        path.reset();
        fillPath.reset();

        float dx = n > 1 ? usableWidth / (n - 1) : usableWidth;

        for (int i = 0; i < n; i++) {
            float x = padding + (i * dx);
            float normalizedVal = cachedValues[i] / 100f;
            float y = height - padding - (normalizedVal * usableHeight);

            if (i == 0) {
                path.moveTo(x, y);
                fillPath.moveTo(x, height - padding);
                fillPath.lineTo(x, y);
            } else {
                path.lineTo(x, y);
                fillPath.lineTo(x, y);
            }
        }

        if (n > 0) {
            float lastX = padding + ((n - 1) * dx);
            fillPath.lineTo(lastX, height - padding);
            fillPath.close();
        }

        canvas.drawPath(fillPath, fillPaint);
        canvas.drawPath(path, linePaint);

        if (n <= 31) {
            for (int i = 0; i < n; i++) {
                float x = padding + (i * dx);
                float normalizedVal = cachedValues[i] / 100f;
                float y = height - padding - (normalizedVal * usableHeight);
                canvas.drawCircle(x, y, 2.5f, pointPaint);
            }
        }
    }
}
