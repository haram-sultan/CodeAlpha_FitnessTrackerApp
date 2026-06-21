package com.example.fitnesstracker;

import android.content.Context;
import android.graphics.Canvas;
import android.graphics.Color;
import android.graphics.Paint;
import android.util.AttributeSet;
import android.view.View;

import java.util.ArrayList;
import java.util.List;

public class BarChartView extends View {

    private List<Integer> values = new ArrayList<>();
    private List<String> labels = new ArrayList<>();
    private final Paint barPaint = new Paint();
    private final Paint textPaint = new Paint();

    public BarChartView(Context context) {
        super(context);
        init();
    }

    public BarChartView(Context context, AttributeSet attrs) {
        super(context, attrs);
        init();
    }

    private void init() {
        barPaint.setColor(Color.parseColor("#6200EE"));
        barPaint.setAntiAlias(true);

        textPaint.setColor(Color.parseColor("#1A1A1A"));
        textPaint.setTextSize(26f);
        textPaint.setAntiAlias(true);
        textPaint.setTextAlign(Paint.Align.CENTER);
    }

    public void setData(List<Integer> values, List<String> labels) {
        this.values = values;
        this.labels = labels;
        invalidate();
    }

    @Override
    protected void onDraw(Canvas canvas) {
        super.onDraw(canvas);

        if (values == null || values.isEmpty()) return;

        int width = getWidth();
        int height = getHeight();
        int labelSpace = 50;
        int topPadding = 10;

        int maxValue = 1;
        for (int v : values) {
            if (v > maxValue) maxValue = v;
        }

        int barCount = values.size();
        int spacing = 10;
        int totalSpacing = spacing * (barCount + 1);
        int barWidth = (width - totalSpacing) / barCount;
        int chartHeight = height - labelSpace - topPadding;

        for (int i = 0; i < barCount; i++) {
            int value = values.get(i);
            float barHeight = ((float) value / maxValue) * chartHeight;

            float left = spacing + i * (barWidth + spacing);
            float top = topPadding + (chartHeight - barHeight);
            float right = left + barWidth;
            float bottom = topPadding + chartHeight;

            canvas.drawRoundRect(left, top, right, bottom, 8f, 8f, barPaint);

            if (i < labels.size()) {
                canvas.drawText(labels.get(i), left + barWidth / 2f, height - 12, textPaint);
            }
        }
    }
}