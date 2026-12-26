// Added for ReMarkor
package net.gsantner.markor.frontend;

import android.app.Activity;
import android.widget.Button;
import android.widget.EditText;
import android.widget.LinearLayout;
import android.widget.RadioButton;
import android.widget.ScrollView;
import android.widget.Toast;

import androidx.appcompat.app.AlertDialog;

import net.gsantner.markor.R;
import net.gsantner.markor.model.AppSettings;
import net.gsantner.markor.util.ReMarkorMarkers;

import java.util.ArrayList;
import java.util.Arrays;
import java.util.List;

/** Picking the marker format in settings: the built-in ones and any number of own ones. */
public final class ReMarkorMarkerFormats {
    private static final int DIALOG_STYLE = R.style.Theme_AppCompat_DayNight_Dialog_Rounded;

    private ReMarkorMarkerFormats() {
    }

    /** @param changed runs after another format has been picked */
    public static void show(final Activity activity, final Runnable changed) {
        final AppSettings settings = AppSettings.get(activity);
        final List<String> own = settings.getOwnMarkerFormats();
        final List<String> formats = new ArrayList<>(Arrays.asList(ReMarkorMarkers.BUILT_IN_FORMATS));
        formats.addAll(own);

        final LinearLayout list = new LinearLayout(activity);
        list.setOrientation(LinearLayout.VERTICAL);
        final int pad = (int) (16 * activity.getResources().getDisplayMetrics().density);
        list.setPadding(pad, pad / 2, pad, 0);
        final ScrollView scroll = new ScrollView(activity);
        scroll.addView(list);

        final AlertDialog dialog = new AlertDialog.Builder(activity, DIALOG_STYLE)
                .setTitle(R.string.remarkor_marker_format)
                .setView(scroll)
                .setNeutralButton(R.string.remarkor_marker_format_add, (d, w) -> add(activity, changed))
                .setNegativeButton(android.R.string.cancel, null)
                .create();

        for (final String format : formats) {
            final LinearLayout row = new LinearLayout(activity);
            final RadioButton radio = new RadioButton(activity);
            radio.setText(format);
            radio.setChecked(format.equals(settings.getMarkerFormat()));
            radio.setOnClickListener(v -> {
                settings.setMarkerFormat(format);
                changed.run();
                dialog.dismiss();
            });
            row.addView(radio, new LinearLayout.LayoutParams(0, LinearLayout.LayoutParams.WRAP_CONTENT, 1));
            if (own.contains(format)) {
                final Button remove = new Button(activity, null, android.R.attr.borderlessButtonStyle);
                remove.setText(R.string.delete);
                remove.setAllCaps(false);
                remove.setOnClickListener(v -> {
                    own.remove(format);
                    settings.setOwnMarkerFormats(own);
                    if (format.equals(settings.getMarkerFormat())) {
                        settings.setMarkerFormat(ReMarkorMarkers.DEFAULT_FORMAT);
                        changed.run();
                    }
                    dialog.dismiss();
                    show(activity, changed);
                });
                row.addView(remove);
            }
            list.addView(row);
        }
        dialog.show();
    }

    private static void add(final Activity activity, final Runnable changed) {
        final AppSettings settings = AppSettings.get(activity);
        final EditText input = new EditText(activity);
        input.setSingleLine(true);
        input.setHint(ReMarkorMarkers.DEFAULT_FORMAT);
        final AlertDialog dialog = new AlertDialog.Builder(activity, DIALOG_STYLE)
                .setTitle(R.string.remarkor_marker_format_add)
                .setMessage(R.string.remarkor_marker_format_help)
                .setView(input)
                .setNegativeButton(android.R.string.cancel, null)
                .setPositiveButton(android.R.string.ok, null)
                .show();
        // Set afterwards, so a refused format leaves the dialog open
        dialog.getButton(AlertDialog.BUTTON_POSITIVE).setOnClickListener(v -> {
            final String format = input.getText().toString();
            if (!ReMarkorMarkers.isValidFormat(format)) {
                Toast.makeText(activity, R.string.remarkor_marker_format_invalid, Toast.LENGTH_LONG).show();
                return;
            }
            final List<String> own = settings.getOwnMarkerFormats();
            if (!own.contains(format) && !Arrays.asList(ReMarkorMarkers.BUILT_IN_FORMATS).contains(format)) {
                own.add(format);
                settings.setOwnMarkerFormats(own);
            }
            settings.setMarkerFormat(format);
            changed.run();
            dialog.dismiss();
        });
        input.requestFocus();
    }
}
