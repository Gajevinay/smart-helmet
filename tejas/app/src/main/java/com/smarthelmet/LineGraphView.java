package com.smarthelmet;

import android.content.Context;
import android.graphics.Canvas;
import android.graphics.Color;
import android.graphics.Paint;
import android.graphics.Path;
import android.util.AttributeSet;
import android.view.View;

import java.util.ArrayList;
import java.util.List;

public class LineGraphView extends View {
    private Paint linePaint;
    private Paint areaPaint;
    private List<Float> dataPoints = new ArrayList<>();
    private int maxDataPoints = 100;
    private float maxValue = 32768f; // Standard MPU6050 range
    private Path linePath = new Path();
    private Path areaPath = new Path();

    public LineGraphView(Context context, AttributeSet attrs) {
        super(context, attrs);
        init();
    }

    private void init() {
        linePaint = new Paint();
        linePaint.setColor(Color.parseColor("#00E5FF"));
        linePaint.setStyle(Paint.Style.STROKE);
        linePaint.setStrokeWidth(5f);
        linePaint.setAntiAlias(true);

        areaPaint = new Paint();
        areaPaint.setColor(Color.parseColor("#3300E5FF"));
        areaPaint.setStyle(Paint.Style.FILL);
        areaPaint.setAntiAlias(true);
    }

    public void addDataPoint(float value) {
        dataPoints.add(value);
        if (dataPoints.size() > maxDataPoints) {
            dataPoints.remove(0);
        }
        invalidate();
    }

    @Override
    protected void onDraw(Canvas canvas) {
        super.onDraw(canvas);
        if (dataPoints.size() < 2) return;

        float width = getWidth();
        float height = getHeight();
        float xStep = width / (maxDataPoints - 1);

        linePath.reset();
        areaPath.reset();

        float firstY = height - (Math.abs(dataPoints.get(0)) / maxValue * height);
        linePath.moveTo(0, firstY);
        areaPath.moveTo(0, height);
        areaPath.lineTo(0, firstY);

        for (int i = 1; i < dataPoints.size(); i++) {
            float x = i * xStep;
            float y = height - (Math.abs(dataPoints.get(i)) / maxValue * height);
            linePath.lineTo(x, y);
            areaPath.lineTo(x, y);
        }

        areaPath.lineTo((dataPoints.size() - 1) * xStep, height);
        areaPath.close();

        canvas.drawPath(areaPath, areaPaint);
        canvas.drawPath(linePath, linePaint);
    }
}
