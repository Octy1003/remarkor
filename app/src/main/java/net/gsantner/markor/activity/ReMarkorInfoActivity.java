// Added for ReMarkor
package net.gsantner.markor.activity;

import android.os.Bundle;

import androidx.appcompat.widget.Toolbar;

import net.gsantner.markor.R;

/**
 * Shows one sub page of the Others tab
 */
public class ReMarkorInfoActivity extends MarkorBaseActivity {
    public static final String EXTRA_PAGE = "page";

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.settings__activity);

        final String name = getIntent().getStringExtra(EXTRA_PAGE);
        final ReMarkorInfoFragment.Page page = ReMarkorInfoFragment.Page.valueOf(
                name == null ? ReMarkorInfoFragment.Page.ABOUT_REMARKOR.name() : name);

        final Toolbar toolbar = findViewById(R.id.toolbar);
        toolbar.setTitle(page.title);
        setSupportActionBar(toolbar);
        toolbar.setNavigationIcon(R.drawable.ic_arrow_back_white_24dp);
        toolbar.setNavigationOnClickListener(view -> onBackPressed());

        if (savedInstanceState == null) {
            getSupportFragmentManager().beginTransaction()
                    .replace(R.id.settings__activity__fragment_placeholder, ReMarkorInfoFragment.newInstance(page), ReMarkorInfoFragment.TAG)
                    .commit();
        }
    }
}
