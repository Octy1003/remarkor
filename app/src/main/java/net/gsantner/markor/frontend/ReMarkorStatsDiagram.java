// Added for ReMarkor
package net.gsantner.markor.frontend;

import android.annotation.SuppressLint;
import android.content.Context;
import android.graphics.Canvas;
import android.graphics.DashPathEffect;
import android.graphics.Paint;
import android.graphics.Path;
import android.view.MotionEvent;
import android.view.View;

import net.gsantner.opoc.wrapper.GsCallback;

import java.util.ArrayList;
import java.util.List;

/** Seven stacked bars with labelled axes. */
@SuppressLint("ViewConstructor")
public class ReMarkorStatsDiagram extends View {

    public static final class Bar {
        public String label = "";
        public final List<long[]> parts = new ArrayList<>(); // value, color
    }

    private final Paint _paint = new Paint(Paint.ANTI_ALIAS_FLAG);
    private final float _dp;
    private final float _sp;
    private final int _textColor;
    private final GsCallback.a1<Integer> _onTap;

    private List<Bar> _bars = new ArrayList<>();
    private String[] _axisLabels = new String[5];
    private String _valueTitle = "";
    private String _dayTitle = "";
    private long _top = 1;
    private int _selected;
    private long _average;
    private String _averageLabel = "";
    private final Path _line = new Path();

    public ReMarkorStatsDiagram(final Context context, final int textColor, final GsCallback.a1<Integer> onTap) {
        super(context);
        _textColor = textColor;
        _onTap = onTap;
        _dp = getResources().getDisplayMetrics().density;
        _sp = getResources().getDisplayMetrics().scaledDensity;
    }

    /** @param axisLabels for the bottom of the axis up to the top, five of them */
    public void show(final List<Bar> bars, final long top, final String[] axisLabels,
                     final String valueTitle, final String dayTitle, final int selected,
                     final long average, final String averageLabel) {
        _bars = bars;
        _top = top;
        _axisLabels = axisLabels;
        _valueTitle = valueTitle;
        _dayTitle = dayTitle;
        _selected = selected;
        _average = average;
        _averageLabel = averageLabel;
        invalidate();
    }

    private float left() {
        _paint.setTextSize(11 * _sp);
        float widest = 0;
        for (final String label : _axisLabels) {
            widest = Math.max(widest, label == null ? 0 : _paint.measureText(label));
        }
        return widest + 10 * _dp;
    }

    @Override
    protected void onDraw(final Canvas canvas) {
        final float left = left();
        final float top = 24 * _dp;
        final float bottom = getHeight() - 38 * _sp;
        final float width = getWidth() - left;
        if (_bars.isEmpty() || width <= 0) {
            return;
        }

        _paint.setTextSize(11 * _sp);
        _paint.setTextAlign(Paint.Align.RIGHT);
        _paint.setStrokeWidth(_dp);
        for (int i = 0; i < _axisLabels.length; i++) {
            final float y = bottom - (bottom - top) * i / (_axisLabels.length - 1);
            _paint.setColor(_textColor);
            _paint.setAlpha(i == 0 ? 160 : 40);
            canvas.drawLine(left, y, getWidth(), y, _paint);
            _paint.setAlpha(180);
            canvas.drawText(_axisLabels[i], left - 6 * _dp, y + 4 * _sp, _paint);
        }
        _paint.setAlpha(160);
        canvas.drawLine(left, top, left, bottom, _paint);

        final float slot = width / _bars.size();
        _paint.setTextAlign(Paint.Align.CENTER);
        for (int i = 0; i < _bars.size(); i++) {
            final float middle = left + slot * (i + 0.5f);
            if (i == _selected) {
                _paint.setColor(_textColor);
                _paint.setAlpha(28);
                canvas.drawRect(left + slot * i + _dp, top, left + slot * (i + 1), bottom, _paint);
            }
            float y = bottom;
            for (final long[] part : _bars.get(i).parts) {
                final float height = (bottom - top) * Math.min(part[0], _top) / _top;
                _paint.setColor((int) part[1]);
                canvas.drawRect(middle - slot * 0.3f, Math.max(top, y - height), middle + slot * 0.3f, y, _paint);
                y -= height;
            }
            _paint.setColor(_textColor);
            _paint.setAlpha(i == _selected ? 255 : 170);
            _paint.setFakeBoldText(i == _selected);
            canvas.drawText(_bars.get(i).label, middle, bottom + 15 * _sp, _paint);
            _paint.setFakeBoldText(false);
        }

        if (_average > 0) {
            final float y = bottom - (bottom - top) * Math.min(_average, _top) / _top;
            _paint.setColor(_textColor);
            _paint.setStyle(Paint.Style.STROKE);
            _paint.setStrokeWidth(1.5f * _dp);
            _paint.setPathEffect(new DashPathEffect(new float[]{6 * _dp, 4 * _dp}, 0));
            _line.reset();
            _line.moveTo(left, y);
            _line.lineTo(getWidth(), y);
            canvas.drawPath(_line, _paint);
            _paint.setPathEffect(null);
            _paint.setStyle(Paint.Style.FILL);
            // Its value above the diagram, where no bar can hide it
            _paint.setTextAlign(Paint.Align.RIGHT);
            canvas.drawText(_averageLabel, getWidth(), 13 * _sp, _paint);
            _paint.setTextAlign(Paint.Align.CENTER);
        }

        _paint.setColor(_textColor);
        _paint.setAlpha(180);
        canvas.drawText(_dayTitle, left + width / 2, bottom + 33 * _sp, _paint);
        _paint.setTextAlign(Paint.Align.LEFT);
        canvas.drawText(_valueTitle, 0, 13 * _sp, _paint);
    }

    @SuppressLint("ClickableViewAccessibility")
    @Override
    public boolean onTouchEvent(final MotionEvent event) {
        if (event.getAction() == MotionEvent.ACTION_UP && !_bars.isEmpty()) {
            final float left = left();
            final int bar = (int) ((event.getX() - left) / ((getWidth() - left) / _bars.size()));
            if (event.getX() >= left && bar < _bars.size()) {
                _onTap.callback(bar);
            }
        }
        return true;
    }
}
