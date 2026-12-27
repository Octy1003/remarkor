// Added for ReMarkor
package net.gsantner.markor.activity;

import android.os.Bundle;
import android.view.ViewGroup;
import android.widget.ScrollView;
import android.widget.TextView;

import androidx.appcompat.widget.Toolbar;

import net.gsantner.markor.R;
import net.gsantner.markor.util.ReMarkorStats;
import net.gsantner.markor.util.ReMarkorStatsData;

import java.io.File;
import java.util.ArrayList;
import java.util.Collections;
import java.util.List;
import java.util.Map;

/** Today's numbers as plain text. A first page to check the counting with; the diagram comes later. */
public class ReMarkorStatsActivity extends MarkorBaseActivity {
    private TextView _text;

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.settings__activity);

        final Toolbar toolbar = findViewById(R.id.toolbar);
        toolbar.setTitle(R.string.remarkor_statistics);
        setSupportActionBar(toolbar);
        toolbar.setNavigationIcon(R.drawable.ic_arrow_back_white_24dp);
        toolbar.setNavigationOnClickListener(view -> onBackPressed());

        _text = new TextView(this);
        _text.setTextSize(16);
        _text.setTextIsSelectable(true);
        final int pad = (int) (16 * getResources().getDisplayMetrics().density);
        _text.setPadding(pad, pad, pad, pad);
        final ScrollView scroll = new ScrollView(this);
        scroll.addView(_text);
        ((ViewGroup) findViewById(R.id.settings__activity__fragment_placeholder)).addView(scroll);
    }

    @Override
    protected void onResume() {
        super.onResume();
        final Map<String, long[]> today = ReMarkorStats.get(this).todaysNumbers();
        if (today.isEmpty()) {
            _text.setText(R.string.remarkor_statistics_empty);
            return;
        }
        final List<String> paths = new ArrayList<>(today.keySet());
        Collections.sort(paths, (a, b) -> Long.compare(time(today.get(b)), time(today.get(a))));
        final StringBuilder text = new StringBuilder(getString(R.string.remarkor_statistics_today)).append("\n\n");
        for (final String path : paths) {
            final long[] n = today.get(path);
            text.append(new File(path).getName()).append('\n')
                    .append(getString(R.string.remarkor_statistics_times,
                            duration(n[ReMarkorStatsData.EDIT_MS]), duration(n[ReMarkorStatsData.VIEW_MS]))).append('\n')
                    .append(getString(R.string.remarkor_statistics_counts, n[ReMarkorStatsData.TYPED], n[ReMarkorStatsData.PASTED],
                            n[ReMarkorStatsData.REMOVED], n[ReMarkorStatsData.REMOVED_BULK])).append("\n\n");
        }
        _text.setText(text);
    }

    private static long time(final long[] numbers) {
        return numbers[ReMarkorStatsData.EDIT_MS] + numbers[ReMarkorStatsData.VIEW_MS];
    }

    // Seconds are shown, so that the counting can be checked
    private static String duration(final long ms) {
        final long seconds = ms / 1000;
        if (seconds >= 3600) {
            return seconds / 3600 + " h " + seconds / 60 % 60 + " min";
        }
        return seconds >= 60 ? seconds / 60 + " min " + seconds % 60 + " s" : seconds + " s";
    }
}
