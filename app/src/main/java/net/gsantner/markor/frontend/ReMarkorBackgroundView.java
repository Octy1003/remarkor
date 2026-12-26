// Added for ReMarkor
package net.gsantner.markor.frontend;

import android.content.Context;
import android.content.res.Configuration;
import android.graphics.Bitmap;
import android.graphics.BitmapFactory;
import android.graphics.Canvas;
import android.graphics.Matrix;
import android.graphics.Paint;
import android.media.ExifInterface;
import android.os.Handler;
import android.os.Looper;
import android.util.DisplayMetrics;
import android.view.View;

import net.gsantner.markor.util.ReMarkorBackgroundRules;
import net.gsantner.markor.util.ReMarkorBackgrounds;
import net.gsantner.opoc.util.GsContextUtils;

import java.io.File;

/** Draws the background picture behind the editor text. */
public class ReMarkorBackgroundView extends View {
    private final Paint _paint = new Paint(Paint.FILTER_BITMAP_FLAG);
    private final Matrix _matrix = new Matrix();
    private Bitmap _bitmap;
    private ReMarkorBackgrounds.Set _set;
    private String _loaded = ""; // What _bitmap is, or is being loaded
    private int _color;
    private int _dimColor;
    private int _width, _height; // The biggest the view has been at this width

    public ReMarkorBackgroundView(final Context context) {
        super(context);
    }

    /** @param color shown until the picture is there, and if it cannot be read */
    public void show(final ReMarkorBackgrounds.Set set, final int color) {
        _set = set;
        final boolean landscape = getResources().getConfiguration().orientation == Configuration.ORIENTATION_LANDSCAPE;
        final boolean dark = GsContextUtils.instance.isDarkModeEnabled(getContext());
        final int chosen = ReMarkorBackgroundRules.choose(set.images, dark, landscape);
        final String path = chosen < 0 ? "" : set.images[chosen];
        final boolean turned = ReMarkorBackgroundRules.turned(chosen, set.turn, landscape);
        _color = color;
        _dimColor = ReMarkorBackgroundRules.dimColor(chosen < 0 ? 0 : set.dims[chosen]);
        setVisibility(VISIBLE);
        invalidate();

        final File file = new File(path);
        final String wanted = path + "|" + file.lastModified() + "|" + turned;
        if (wanted.equals(_loaded)) {
            return;
        }
        _loaded = wanted;
        _bitmap = null;
        final DisplayMetrics metrics = getResources().getDisplayMetrics();
        final int longSide = Math.max(metrics.widthPixels, metrics.heightPixels);
        new Thread(() -> {
            final Bitmap bitmap = read(path, longSide, turned);
            // Not View.post: before Android 7 that is lost while the view is not on screen yet
            new Handler(Looper.getMainLooper()).post(() -> {
                if (wanted.equals(_loaded)) {
                    _bitmap = bitmap;
                    invalidate();
                }
            });
        }).start();
    }

    // The main screen is not remade when the phone is rotated
    @Override
    protected void onConfigurationChanged(final Configuration newConfig) {
        super.onConfigurationChanged(newConfig);
        if (_set != null && getVisibility() == VISIBLE) {
            show(_set, _color);
        }
    }

    private static Bitmap read(final String path, final int longSide, final boolean turned) {
        try {
            final BitmapFactory.Options options = new BitmapFactory.Options();
            options.inJustDecodeBounds = true;
            BitmapFactory.decodeFile(path, options);
            options.inSampleSize = ReMarkorBackgroundRules.sampleSize(options.outWidth, options.outHeight, longSide);
            options.inJustDecodeBounds = false;
            final Bitmap bitmap = BitmapFactory.decodeFile(path, options);
            // Photos often say in their details which way is up
            int degrees = turned ? 90 : 0;
            try {
                switch (new ExifInterface(path).getAttributeInt(ExifInterface.TAG_ORIENTATION, ExifInterface.ORIENTATION_NORMAL)) {
                    case ExifInterface.ORIENTATION_ROTATE_90:
                        degrees += 90;
                        break;
                    case ExifInterface.ORIENTATION_ROTATE_180:
                        degrees += 180;
                        break;
                    case ExifInterface.ORIENTATION_ROTATE_270:
                        degrees += 270;
                        break;
                    default:
                        break;
                }
            } catch (Exception ignored) {
                // No details in this kind of picture
            }
            if (bitmap == null || degrees % 360 == 0) {
                return bitmap;
            }
            final Matrix turn = new Matrix();
            turn.postRotate(degrees % 360);
            return Bitmap.createBitmap(bitmap, 0, 0, bitmap.getWidth(), bitmap.getHeight(), turn, true);
        } catch (Exception | OutOfMemoryError e) {
            return null;
        }
    }

    // The keyboard makes the view lower. The picture keeps its size then, the lower part is just covered
    @Override
    protected void onSizeChanged(final int w, final int h, final int oldw, final int oldh) {
        super.onSizeChanged(w, h, oldw, oldh);
        _height = w == _width ? Math.max(_height, h) : h;
        _width = w;
    }

    @Override
    protected void onDraw(final Canvas canvas) {
        canvas.drawColor(_color);
        if (_bitmap == null || _width == 0) {
            return;
        }
        // Fill the whole area, cutting off what sticks out on the sides or at top and bottom
        final float scale = Math.max((float) _width / _bitmap.getWidth(), (float) _height / _bitmap.getHeight());
        _matrix.setScale(scale, scale);
        _matrix.postTranslate((_width - _bitmap.getWidth() * scale) / 2, (_height - _bitmap.getHeight() * scale) / 2);
        canvas.drawBitmap(_bitmap, _matrix, _paint);
        if (_dimColor != 0) {
            canvas.drawColor(_dimColor);
        }
    }
}
