// Added for ReMarkor
package net.gsantner.markor.util;

import android.content.Context;

import net.gsantner.markor.BuildConfig;
import net.gsantner.markor.R;
import net.gsantner.markor.model.AppSettings;

import java.io.File;
import java.util.ArrayList;
import java.util.List;
import java.util.Locale;

/**
 * Achievements are kept with the statistics (the day each was unlocked), and only while statistics
 * are counted. So far there are only two to try the screen with, in the test app only.
 */
public final class ReMarkorAchievements {
    public static final class Achievement {
        public final String id; // Saved, never change it
        public final String emoji;
        public final int title;
        public final int how;

        private Achievement(final String id, final String emoji, final int title, final int how) {
            this.id = id;
            this.emoji = emoji;
            this.title = title;
            this.how = how;
        }
    }

    private static final Achievement TEST_TYPING = new Achievement("test_typing", "\uD83D\uDD27",
            R.string.remarkor_achievement_test_typing, R.string.remarkor_achievement_test_typing_how);
    private static final Achievement TEST_FILE = new Achievement("test_file", "\uD83E\uDDEA",
            R.string.remarkor_achievement_test_file, R.string.remarkor_achievement_test_file_how);
    private static final int TEST_TYPING_CHARACTERS = 50;

    private ReMarkorAchievements() {
    }

    /** The ones this build has; with none, there is no entry for them */
    public static List<Achievement> all() {
        final List<Achievement> all = new ArrayList<>();
        if (BuildConfig.IS_TEST_BUILD) {
            all.add(TEST_TYPING);
            all.add(TEST_FILE);
        }
        return all;
    }

    /** Unlocks what the numbers have reached by now */
    public static void check(final Context context) {
        final ReMarkorStats stats = ReMarkorStats.get(context);
        if (all().contains(TEST_TYPING) && stats.typedCharacters() >= TEST_TYPING_CHARACTERS) {
            stats.unlock(TEST_TYPING.id);
        }
    }

    /** A file was made with the new file dialog */
    public static void fileCreated(final Context context, final File file) {
        if (all().contains(TEST_FILE) && AppSettings.get(context).isStatisticsEnabled()
                && file.getName().toLowerCase(Locale.ROOT).contains("test")) {
            ReMarkorStats.get(context).unlock(TEST_FILE.id);
        }
    }
}
