// Added for ReMarkor
package net.gsantner.markor.frontend;

import android.app.Activity;
import android.graphics.Typeface;
import android.text.InputType;
import android.util.DisplayMetrics;
import android.view.View;
import android.view.WindowManager;
import android.widget.Button;
import android.widget.CheckBox;
import android.widget.EditText;
import android.widget.LinearLayout;
import android.widget.ScrollView;
import android.widget.SeekBar;
import android.widget.TextView;
import android.widget.Toast;

import androidx.annotation.StringRes;
import androidx.appcompat.app.AlertDialog;
import androidx.fragment.app.FragmentManager;

import net.gsantner.markor.R;
import net.gsantner.markor.frontend.filebrowser.MarkorFileBrowserFactory;
import net.gsantner.markor.model.AppSettings;
import net.gsantner.markor.util.ReMarkorBackgroundRules;
import net.gsantner.markor.util.ReMarkorBackgrounds;
import net.gsantner.opoc.frontend.filebrowser.GsFileBrowserOptions;

import java.io.File;
import java.util.ArrayList;
import java.util.List;
import java.util.Locale;

/** Making background sets, and picking one for all files or for one file. */
public final class ReMarkorBackgroundDialogs {
    private static final int DIALOG_STYLE = R.style.Theme_AppCompat_DayNight_Dialog_Rounded;

    private ReMarkorBackgroundDialogs() {
    }

    /** The list of sets: tap one to change it, or add one */
    public static void showSets(final Activity activity, final FragmentManager fragments, final Runnable changed) {
        final List<ReMarkorBackgrounds.Set> sets = ReMarkorBackgrounds.load(AppSettings.get(activity));
        final CharSequence[] names = new CharSequence[sets.size()];
        for (int i = 0; i < names.length; i++) {
            names[i] = label(activity, sets.get(i));
        }
        final AlertDialog.Builder builder = new AlertDialog.Builder(activity, DIALOG_STYLE)
                .setTitle(R.string.remarkor_background_sets)
                .setNeutralButton(R.string.remarkor_background_add, (d, w) -> edit(activity, fragments, null, changed))
                .setNegativeButton(android.R.string.cancel, null);
        if (names.length == 0) {
            builder.setMessage(R.string.remarkor_background_no_sets);
        } else {
            builder.setItems(names, (d, which) -> edit(activity, fragments, sets.get(which), changed));
        }
        builder.show();
    }

    public static void showDefault(final Activity activity, final Runnable changed) {
        final AppSettings settings = AppSettings.get(activity);
        final List<ReMarkorBackgrounds.Set> sets = ReMarkorBackgrounds.load(settings);
        final List<String> ids = new ArrayList<>();
        final List<CharSequence> names = new ArrayList<>();
        ids.add(ReMarkorBackgrounds.NONE);
        names.add(activity.getString(R.string.remarkor_background_none));
        for (final ReMarkorBackgrounds.Set set : sets) {
            ids.add(set.id);
            names.add(label(activity, set));
        }
        pick(activity, R.string.remarkor_background_default, ids, names, settings.getDefaultBackground(), id -> {
            settings.setDefaultBackground(id);
            changed.run();
        });
    }

    /** From the file settings menu */
    public static void showForFile(final Activity activity, final String path, final Runnable changed) {
        final AppSettings settings = AppSettings.get(activity);
        final List<ReMarkorBackgrounds.Set> sets = ReMarkorBackgrounds.load(settings);
        if (sets.isEmpty()) {
            Toast.makeText(activity, R.string.remarkor_background_make_first, Toast.LENGTH_LONG).show();
            return;
        }
        final ReMarkorBackgrounds.Set standard = ReMarkorBackgrounds.byId(sets, settings.getDefaultBackground());
        final List<String> ids = new ArrayList<>();
        final List<CharSequence> names = new ArrayList<>();
        ids.add(ReMarkorBackgrounds.DEFAULT);
        names.add(activity.getString(R.string.remarkor_background_use_default,
                standard == null ? activity.getString(R.string.remarkor_background_none) : standard.name));
        ids.add(ReMarkorBackgrounds.NONE);
        names.add(activity.getString(R.string.remarkor_background_none));
        for (final ReMarkorBackgrounds.Set set : sets) {
            ids.add(set.id);
            names.add(label(activity, set));
        }
        pick(activity, R.string.remarkor_background, ids, names, settings.getDocumentBackground(path), id -> {
            settings.setDocumentBackground(path, id);
            changed.run();
        });
    }

    private interface Picked {
        void id(String id);
    }

    private static void pick(final Activity activity, final @StringRes int title, final List<String> ids,
                             final List<CharSequence> names, final String current, final Picked picked) {
        new AlertDialog.Builder(activity, DIALOG_STYLE)
                .setTitle(title)
                .setSingleChoiceItems(names.toArray(new CharSequence[0]), Math.max(0, ids.indexOf(current)), (d, which) -> {
                    d.dismiss();
                    picked.id(ids.get(which));
                })
                .setNegativeButton(android.R.string.cancel, null)
                .show();
    }

    private static String label(final Activity activity, final ReMarkorBackgrounds.Set set) {
        return set.isImageMissing() ? activity.getString(R.string.remarkor_background_missing, set.name) : set.name;
    }

    // One set: its name, four pictures with their brightness, and turning. Nothing is stored before "OK"
    private static void edit(final Activity activity, final FragmentManager fragments,
                             final ReMarkorBackgrounds.Set existing, final Runnable changed) {
        final AppSettings settings = AppSettings.get(activity);
        final ReMarkorBackgrounds.Set set = existing != null ? existing : new ReMarkorBackgrounds.Set();
        final int pad = (int) (16 * activity.getResources().getDisplayMetrics().density);

        final LinearLayout root = new LinearLayout(activity);
        root.setOrientation(LinearLayout.VERTICAL);
        root.setPadding(pad, pad / 2, pad, 0);

        final EditText name = new EditText(activity);
        name.setInputType(InputType.TYPE_CLASS_TEXT | InputType.TYPE_TEXT_FLAG_CAP_SENTENCES);
        name.setHint(R.string.remarkor_background_name);
        name.setText(set.name);
        root.addView(name);

        final int[] titles = {R.string.remarkor_background_dark_portrait, R.string.remarkor_background_light_portrait,
                R.string.remarkor_background_dark_landscape, R.string.remarkor_background_light_landscape};
        final SeekBar[] dims = new SeekBar[titles.length];
        // Listed by theme: both dark ones, then both light ones
        for (final int slot : new int[]{ReMarkorBackgroundRules.DARK_PORTRAIT, ReMarkorBackgroundRules.DARK_LANDSCAPE,
                ReMarkorBackgroundRules.LIGHT_PORTRAIT, ReMarkorBackgroundRules.LIGHT_LANDSCAPE}) {
            final TextView title = picture(activity, fragments, root, titles[slot], set.images[slot], path -> set.images[slot] = path);
            dims[slot] = dimSlider(activity, root, title, set.dims[slot]);
        }

        final SeekBar barsDark = barsSlider(activity, root, R.string.remarkor_background_bars_dark, set.barsDark);
        final SeekBar barsLight = barsSlider(activity, root, R.string.remarkor_background_bars_light, set.barsLight);

        final CheckBox turn = new CheckBox(activity);
        turn.setText(R.string.remarkor_background_turn);
        turn.setChecked(set.turn);
        root.addView(turn);

        final ScrollView scroll = new ScrollView(activity);
        scroll.addView(root);
        final AlertDialog.Builder builder = new AlertDialog.Builder(activity, DIALOG_STYLE)
                .setTitle(existing != null ? R.string.remarkor_background_edit : R.string.remarkor_background_add)
                .setView(scroll)
                .setNegativeButton(android.R.string.cancel, null)
                .setPositiveButton(android.R.string.ok, null);
        if (existing != null) {
            builder.setNeutralButton(R.string.delete, (d, w) -> new AlertDialog.Builder(activity, DIALOG_STYLE)
                    .setTitle(R.string.confirm_delete)
                    .setMessage(set.name)
                    .setNegativeButton(android.R.string.cancel, null)
                    .setPositiveButton(R.string.delete, (d2, w2) -> {
                        final List<ReMarkorBackgrounds.Set> sets = ReMarkorBackgrounds.load(settings);
                        sets.remove(ReMarkorBackgrounds.byId(sets, set.id));
                        ReMarkorBackgrounds.save(settings, sets);
                        changed.run();
                    })
                    .show());
        }
        final AlertDialog dialog = builder.show();
        if (dialog.getWindow() != null) {
            final DisplayMetrics metrics = activity.getResources().getDisplayMetrics();
            dialog.getWindow().setLayout(Math.min((int) (metrics.widthPixels * 0.96f), (int) (600 * metrics.density)),
                    WindowManager.LayoutParams.WRAP_CONTENT);
        }
        // Set afterwards, so the dialog stays open while there is no picture
        dialog.getButton(AlertDialog.BUTTON_POSITIVE).setOnClickListener(v -> {
            if (set.firstImage().isEmpty()) {
                Toast.makeText(activity, R.string.remarkor_background_need_image, Toast.LENGTH_SHORT).show();
                return;
            }
            final List<ReMarkorBackgrounds.Set> sets = ReMarkorBackgrounds.load(settings);
            set.name = name.getText().toString().trim();
            if (set.name.isEmpty()) {
                set.name = new File(set.firstImage()).getName();
            }
            for (int i = 0; i < dims.length; i++) {
                set.dims[i] = dims[i].getProgress() - ReMarkorBackgroundRules.MAX_DIM;
            }
            set.turn = turn.isChecked();
            set.barsDark = barsDark.getProgress() - ReMarkorBackgroundRules.MAX_DIM;
            set.barsLight = barsLight.getProgress() - ReMarkorBackgroundRules.MAX_DIM;
            final ReMarkorBackgrounds.Set old = ReMarkorBackgrounds.byId(sets, set.id);
            if (old != null) {
                sets.set(sets.indexOf(old), set);
            } else {
                sets.add(set);
                // The first set becomes the default, or nothing would show
                if (sets.size() == 1) {
                    settings.setDefaultBackground(set.id);
                }
            }
            ReMarkorBackgrounds.save(settings, sets);
            changed.run();
            dialog.dismiss();
        });
    }

    private interface Chosen {
        void path(String path);
    }

    // What the picture is for, its file name, "Select" and "Clear"
    private static TextView picture(final Activity activity, final FragmentManager fragments, final LinearLayout root,
                                final @StringRes int title, final String current, final Chosen chosen) {
        final TextView text = new TextView(activity);
        final Chosen show = path -> {
            final File file = new File(path);
            final String shown = path.isEmpty() ? "–" : file.isFile() ? file.getName()
                    : activity.getString(R.string.remarkor_background_file_missing, file.getName());
            text.setText(activity.getString(title) + ": " + shown);
        };
        show.path(current);
        text.setPadding(0, root.getPaddingLeft(), 0, 0);
        text.setTypeface(text.getTypeface(), Typeface.BOLD);
        root.addView(text);

        final LinearLayout buttons = new LinearLayout(activity);
        final Button select = button(activity, R.string.select);
        select.setOnClickListener(v -> MarkorFileBrowserFactory.showFileDialog(new GsFileBrowserOptions.SelectionListenerAdapter() {
                    @Override
                    public void onFsViewerSelected(String request, File file, final Integer lineNumber) {
                        chosen.path(file.getAbsolutePath());
                        show.path(file.getAbsolutePath());
                    }

                    @Override
                    public void onFsViewerConfig(GsFileBrowserOptions.Options dopt) {
                        dopt.titleText = R.string.select;
                    }
                }, fragments, activity,
                (context, file) -> file != null && (file.isDirectory() || isPicture(file.getName()))));
        buttons.addView(select);
        final Button clear = button(activity, R.string.remarkor_background_clear);
        clear.setOnClickListener(v -> {
            chosen.path("");
            show.path("");
        });
        buttons.addView(clear);
        root.addView(buttons);
        return text;
    }

    private static SeekBar barsSlider(final Activity activity, final LinearLayout root,
                                      final @StringRes int title, final int current) {
        final TextView text = new TextView(activity);
        text.setText(title);
        text.setPadding(0, root.getPaddingLeft(), 0, 0);
        text.setTypeface(text.getTypeface(), Typeface.BOLD);
        root.addView(text);
        return dimSlider(activity, root, text, current);
    }

    // The brightness of one picture, from darker to lighter
    // Holding the title above it, or the value text, puts it back to 0
    private static SeekBar dimSlider(final Activity activity, final LinearLayout root, final TextView title, final int current) {
        final TextView label = new TextView(activity);
        final SeekBar dim = new SeekBar(activity);
        dim.setMax(2 * ReMarkorBackgroundRules.MAX_DIM);
        dim.setProgress(current + ReMarkorBackgroundRules.MAX_DIM);
        final Runnable show = () -> {
            final int value = dim.getProgress() - ReMarkorBackgroundRules.MAX_DIM;
            label.setText(value == 0 ? activity.getString(R.string.remarkor_background_dim_off)
                    : activity.getString(value < 0 ? R.string.remarkor_background_darker : R.string.remarkor_background_lighter, Math.abs(value)));
        };
        show.run();
        final View.OnLongClickListener reset = v -> {
            dim.setProgress(ReMarkorBackgroundRules.MAX_DIM);
            return true;
        };
        title.setOnLongClickListener(reset);
        label.setOnLongClickListener(reset);
        dim.setOnSeekBarChangeListener(new SeekBar.OnSeekBarChangeListener() {
            @Override
            public void onProgressChanged(final SeekBar bar, final int progress, final boolean fromUser) {
                show.run();
            }

            @Override
            public void onStartTrackingTouch(final SeekBar bar) {
            }

            @Override
            public void onStopTrackingTouch(final SeekBar bar) {
            }
        });
        root.addView(label);
        root.addView(dim);
        return dim;
    }

    private static Button button(final Activity activity, final @StringRes int text) {
        final Button button = new Button(activity, null, android.R.attr.borderlessButtonStyle);
        button.setText(text);
        button.setAllCaps(false);
        return button;
    }

    private static boolean isPicture(final String name) {
        return name.toLowerCase(Locale.ROOT).matches(".*\\.(jpe?g|png|webp|gif|bmp|heic)");
    }
}
