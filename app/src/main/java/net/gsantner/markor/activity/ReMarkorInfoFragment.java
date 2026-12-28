// Added for ReMarkor
package net.gsantner.markor.activity;

import android.content.Context;
import android.content.Intent;
import android.os.Bundle;
import android.widget.Toast;

import androidx.preference.Preference;

import net.gsantner.markor.ApplicationObject;
import net.gsantner.markor.R;
import net.gsantner.markor.util.ReMarkorCrashReporter;
import net.gsantner.opoc.format.GsSimpleMarkdownParser;

/**
 * The Others tab and its sub pages. Entries which also exist upstream use the upstream keys,
 * so {@link MoreInfoFragment} fills them in and handles their clicks.
 */
public class ReMarkorInfoFragment extends MoreInfoFragment {
    private static final String ARG_PAGE = "page";

    public enum Page {
        MAIN(R.xml.remarkor_more, R.string.more),
        BUILD(R.xml.remarkor_build, R.string.app_name),
        LICENSES(R.xml.remarkor_licenses, R.string.licenses),
        ABOUT_MARKOR(R.xml.remarkor_about_markor, R.string.remarkor_about_markor),
        ABOUT_REMARKOR(R.xml.remarkor_about_remarkor, R.string.remarkor_about_remarkor),
        BASE_BUILD(R.xml.remarkor_base_build, R.string.remarkor_base_build);

        final int xml;
        final int title;

        Page(final int xml, final int title) {
            this.xml = xml;
            this.title = title;
        }
    }

    public static ReMarkorInfoFragment newInstance(final Page page) {
        final ReMarkorInfoFragment fragment = new ReMarkorInfoFragment();
        final Bundle args = new Bundle();
        args.putString(ARG_PAGE, page.name());
        fragment.setArguments(args);
        return fragment;
    }

    private Page getPage() {
        final Bundle args = getArguments();
        return args == null ? Page.MAIN : Page.valueOf(args.getString(ARG_PAGE, Page.MAIN.name()));
    }

    @Override
    public int getPreferenceResourceForInflation() {
        return getPage().xml;
    }

    @Override
    public Boolean onPreferenceClicked(Preference preference, String key, int keyResId) {
        final Context context = getContext();
        if (context == null || !preference.hasKey()) {
            return super.onPreferenceClicked(preference, key, keyResId);
        }

        if (eq(key, R.string.pref_key__more_info__app)) {
            open(Page.BUILD);
        } else if (eq(key, R.string.pref_key__remarkor_licenses)) {
            open(Page.LICENSES);
        } else if (eq(key, R.string.pref_key__remarkor_about_markor)) {
            open(Page.ABOUT_MARKOR);
        } else if (eq(key, R.string.pref_key__remarkor_about_remarkor)) {
            open(Page.ABOUT_REMARKOR);
        } else if (eq(key, R.string.pref_key__remarkor_base_build)) {
            open(Page.BASE_BUILD);
        } else if (eq(key, R.string.pref_key__remarkor_statistics)) {
            startActivity(new Intent(context, ReMarkorStatsActivity.class));
        } else if (eq(key, R.string.pref_key__remarkor_tour)) {
            startActivity(new Intent(context, ReMarkorTourActivity.class));
        } else if (eq(key, R.string.pref_key__remarkor_markor_github)) {
            _cu.openWebpageInExternalBrowser(context, getString(R.string.app_source_code_url));
        } else if (eq(key, R.string.pref_key__remarkor_license)) {
            _cu.showDialogWithHtmlTextView(getActivity(), R.string.remarkor_remarkor_license, getString(R.string.remarkor_license_text));
        } else if (eq(key, R.string.pref_key__remarkor_copy_build)) {
            final Preference info = findPreference(R.string.pref_key__more_info__copy_build_information);
            if (info != null) {
                _cu.setClipboard(context, info.getSummary());
                Toast.makeText(context, R.string.remarkor_build_copied, Toast.LENGTH_SHORT).show();
            }
        } else if (eq(key, R.string.pref_key__remarkor_crash_report)) {
            ReMarkorCrashReporter.showLastReport(getActivity());
        } else if (eq(key, R.string.pref_key__remarkor_changelog)) {
            showChangelog(R.string.remarkor_changelog, R.raw.remarkor_changelog);
        } else if (eq(key, R.string.pref_key__remarkor_markor_changelog)) {
            showChangelog(R.string.remarkor_markor_changelog, R.raw.changelog);
        } else {
            return super.onPreferenceClicked(preference, key, keyResId);
        }
        return true;
    }

    @Override
    public synchronized void doUpdatePreferences() {
        super.doUpdatePreferences();
        final Preference statistics = findPreference(R.string.pref_key__remarkor_statistics);
        if (statistics != null) {
            // Not AppSettings.get(context): while the screen is rebuilt, the activity has none yet
            statistics.setVisible(ApplicationObject.settings().isStatisticsEnabled());
        }
        if (getContext() != null && findPreference(R.string.pref_key__remarkor_base_info) != null) {
            updateSummary(R.string.pref_key__remarkor_base_info, String.format("Version: v%s (%s)\nCommit: %s\nCommit date: %s",
                    getString(R.string.remarkor_base_version), getString(R.string.remarkor_base_version_code),
                    getString(R.string.remarkor_base_commit), getString(R.string.remarkor_base_date)));
        }
    }

    private void open(final Page page) {
        startActivity(new Intent(getContext(), ReMarkorInfoActivity.class)
                .putExtra(ReMarkorInfoActivity.EXTRA_PAGE, page.name()));
    }

    private void showChangelog(final int title, final int rawRes) {
        try {
            _cu.showDialogWithHtmlTextView(getActivity(), title, new GsSimpleMarkdownParser().parse(
                    getResources().openRawResource(rawRes), "", GsSimpleMarkdownParser.FILTER_ANDROID_TEXTVIEW).getHtml());
        } catch (Exception e) {
            e.printStackTrace();
        }
    }
}
