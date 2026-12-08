// Added for ReMarkor
package net.gsantner.markor.activity;

import android.os.Bundle;
import android.view.View;
import android.widget.ImageView;
import android.widget.LinearLayout;
import android.widget.TextView;

import androidx.appcompat.widget.Toolbar;

import net.gsantner.markor.R;
import net.gsantner.markor.util.ReMarkorColors;

/**
 * The ReMarkor tour: one scrolling page, a part for each feature. Opened from the last
 * step of the first start and from the About ReMarkor page.
 */
public class ReMarkorTourActivity extends MarkorBaseActivity {
    // Title, text and picture of each part, in the order they are shown. A picture of 0 means none
    private static final int[][] PARTS = {
            {R.string.remarkor_tour_browser_title, R.string.remarkor_tour_browser, R.drawable.remarkor_tour_folder},
            {R.string.remarkor_tour_quick_title, R.string.remarkor_tour_quick, R.drawable.remarkor_tour_quick},
            {R.string.remarkor_tour_search_title, R.string.remarkor_tour_search, R.drawable.remarkor_tour_search},
            {R.string.remarkor_tour_zen_title, R.string.remarkor_tour_zen, R.drawable.remarkor_tour_zen},
            {R.string.remarkor_tour_colors_title, R.string.remarkor_tour_colors, R.drawable.remarkor_tour_colors},
            {R.string.remarkor_tour_toolbar_title, R.string.remarkor_tour_toolbar, R.drawable.remarkor_tour_toolbar},
            {R.string.remarkor_tour_readonly_title, R.string.remarkor_tour_readonly, R.drawable.remarkor_tour_readonly},
            {R.string.remarkor_tour_widget_title, R.string.remarkor_tour_widget, R.drawable.remarkor_tour_widget},
            {R.string.remarkor_tour_more_title, R.string.remarkor_tour_more, 0},
    };

    @Override
    protected void onCreate(final Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.remarkor_tour_activity);

        final Toolbar toolbar = findViewById(R.id.toolbar);
        toolbar.setTitle(R.string.remarkor_tour);
        setSupportActionBar(toolbar);
        toolbar.setNavigationIcon(R.drawable.ic_arrow_back_white_24dp);
        toolbar.setNavigationOnClickListener(view -> onBackPressed());

        final LinearLayout content = findViewById(R.id.tour__content);
        final int titleColor = ReMarkorColors.highlightColor(_appSettings);
        for (final int[] part : PARTS) {
            final View view = getLayoutInflater().inflate(R.layout.remarkor_tour_section, content, false);
            final TextView title = view.findViewById(R.id.tour__section_title);
            title.setText(part[0]);
            title.setTextColor(titleColor);
            ((TextView) view.findViewById(R.id.tour__section_text)).setText(part[1]);
            final ImageView image = view.findViewById(R.id.tour__section_image);
            if (part[2] == 0) {
                image.setVisibility(View.GONE);
            } else {
                image.setImageResource(part[2]);
            }
            content.addView(view);
        }
    }
}
