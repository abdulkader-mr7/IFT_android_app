package com.tamilquran.ift.view.widget;

import android.content.Context;
import android.graphics.Canvas;
import android.graphics.Paint;
import android.graphics.Path;
import android.graphics.PathMeasure;
import android.graphics.RectF;
import android.util.AttributeSet;
import android.util.TypedValue;
import android.widget.FrameLayout;

import androidx.annotation.NonNull;
import androidx.annotation.Nullable;
import androidx.core.content.ContextCompat;

import com.tamilquran.ift.R;
import com.tamilquran.ift.utils.ColorUtils;
import com.tamilquran.ift.utils.ThemeHelper;

public class ProgressChipView extends FrameLayout {

    private final Paint fillPaint = new Paint(Paint.ANTI_ALIAS_FLAG);
    private final Paint trackPaint = new Paint(Paint.ANTI_ALIAS_FLAG);
    private final Paint progressPaint = new Paint(Paint.ANTI_ALIAS_FLAG);
    private final RectF bounds = new RectF();
    private final Path borderPath = new Path();
    private final Path progressSegment = new Path();
    private final PathMeasure pathMeasure = new PathMeasure();

    private float cornerRadiusPx;
    private float strokeWidthPx;
    private float progress;
    private boolean primary;

    public ProgressChipView(@NonNull Context context) {
        super(context);
        init(context);
    }

    public ProgressChipView(@NonNull Context context, @Nullable AttributeSet attrs) {
        super(context, attrs);
        init(context);
    }

    public ProgressChipView(@NonNull Context context, @Nullable AttributeSet attrs, int defStyleAttr) {
        super(context, attrs, defStyleAttr);
        init(context);
    }

    private void init(Context context) {
        setWillNotDraw(false);
        setClipToPadding(false);
        cornerRadiusPx = TypedValue.applyDimension(
                TypedValue.COMPLEX_UNIT_DIP, 20f, context.getResources().getDisplayMetrics());
        strokeWidthPx = TypedValue.applyDimension(
                TypedValue.COMPLEX_UNIT_DIP, 2f, context.getResources().getDisplayMetrics());

        fillPaint.setStyle(Paint.Style.FILL);
        fillPaint.setColor(ContextCompat.getColor(context, R.color.ift_chip_bg));

        trackPaint.setStyle(Paint.Style.STROKE);
        trackPaint.setStrokeWidth(strokeWidthPx);
        trackPaint.setColor(ContextCompat.getColor(context, R.color.ift_chip_border));

        progressPaint.setStyle(Paint.Style.STROKE);
        progressPaint.setStrokeWidth(strokeWidthPx);
        progressPaint.setStrokeCap(Paint.Cap.ROUND);
        progressPaint.setColor(resolveProgressColor(false));
    }

    public void setProgress(float fraction) {
        float clamped = Math.max(0f, Math.min(1f, fraction));
        if (this.progress != clamped) {
            this.progress = clamped;
            invalidate();
        }
    }

    public void setPrimary(boolean primary) {
        if (this.primary != primary) {
            this.primary = primary;
            progressPaint.setColor(resolveProgressColor(primary));
            strokeWidthPx = TypedValue.applyDimension(
                    TypedValue.COMPLEX_UNIT_DIP,
                    primary ? 2.5f : 2f,
                    getResources().getDisplayMetrics());
            trackPaint.setStrokeWidth(strokeWidthPx);
            progressPaint.setStrokeWidth(strokeWidthPx);
            invalidate();
        }
    }

    private int resolveProgressColor(boolean primaryChip) {
        int primary = ThemeHelper.primary(getContext());
        if (primaryChip) {
            return primary;
        }
        return ColorUtils.blend(primary, ThemeHelper.onSurface(getContext()), 0.45f);
    }

    @Override
    protected void onDraw(@NonNull Canvas canvas) {
        float halfStroke = strokeWidthPx / 2f;
        bounds.set(halfStroke, halfStroke, getWidth() - halfStroke, getHeight() - halfStroke);

        canvas.drawRoundRect(bounds, cornerRadiusPx, cornerRadiusPx, fillPaint);

        borderPath.reset();
        borderPath.addRoundRect(bounds, cornerRadiusPx, cornerRadiusPx, Path.Direction.CW);
        canvas.drawPath(borderPath, trackPaint);

        if (progress > 0f) {
            pathMeasure.setPath(borderPath, false);
            float length = pathMeasure.getLength();
            progressSegment.reset();
            pathMeasure.getSegment(0f, length * progress, progressSegment, true);
            canvas.drawPath(progressSegment, progressPaint);
        }

        super.onDraw(canvas);
    }
}
