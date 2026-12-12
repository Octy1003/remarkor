/*#######################################################
 *
 *   Maintained 2018-2025 by Gregor Santner <gsantner AT mailbox DOT org>
 *   License of this file: Apache 2.0
 *     https://www.apache.org/licenses/LICENSE-2.0
 *
#########################################################*/
package net.gsantner.markor.format.todotxt;

import android.text.InputFilter;
import android.text.Spanned;

import net.gsantner.markor.model.AppSettings; // ReMarkor
import net.gsantner.opoc.format.GsTextUtils;

import java.util.Date;

public class TodoTxtAutoTextFormatter implements InputFilter {

    private final AppSettings _appSettings; // ReMarkor

    public TodoTxtAutoTextFormatter(final AppSettings appSettings) {
        _appSettings = appSettings;
    }

    @Override
    public CharSequence filter(CharSequence source, int start, int end, Spanned dest, int dstart, int dend) {
        try {
            // ReMarkor: the date on new lines can be turned off
            if (_appSettings.isTodoAutoDateNewTasks() && start < source.length() && dstart <= dest.length() && GsTextUtils.isNewLine(source, start, end)) {
                return autoIndent(source);
            }
        } catch (IndexOutOfBoundsException | NullPointerException e) {
            e.printStackTrace();
        }
        return source;
    }

    private CharSequence autoIndent(CharSequence source) {
        return source + TodoTxtTask.DATEF_YYYY_MM_DD.format(new Date()) + " ";
    }
}
