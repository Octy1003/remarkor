// Added for ReMarkor
package net.gsantner.markor.model;

import android.content.Context;

import java.io.File;

/** Reads a text file the way the editor does, so encrypted files work too. */
public final class ReMarkorDocumentReader {
    private ReMarkorDocumentReader() {
    }

    public static String read(final Context context, final File file) {
        return new Document(file).loadContent(context);
    }
}
