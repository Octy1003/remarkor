// Added for ReMarkor
package net.gsantner.markor.util;

import static org.junit.Assert.assertEquals;
import static org.junit.Assert.assertFalse;
import static org.junit.Assert.assertTrue;

import org.junit.Test;

import java.io.File;
import java.io.IOException;

public class ReMarkorTrashNamesTest {

    @Test
    public void recognisesTrashedNames() {
        assertTrue(ReMarkorTrashNames.isTrashed(".trashbin-notes.md"));
        assertTrue(ReMarkorTrashNames.isTrashed(".trashbin~2-notes.md"));
        assertTrue(ReMarkorTrashNames.isTrashed(".trashbin-.nomedia"));
        assertFalse(ReMarkorTrashNames.isTrashed("trashbin-notes.md"));
        assertFalse(ReMarkorTrashNames.isTrashed(".trashbin-"));
        assertEquals("notes.md", ReMarkorTrashNames.originalName(".trashbin~12-notes.md"));
        assertEquals("2-notes.md", ReMarkorTrashNames.originalName(".trashbin-2-notes.md"));
        assertEquals("notes.md", ReMarkorTrashNames.originalName("notes.md"));
    }

    @Test
    public void numbersTakenNames() throws IOException {
        final File dir = File.createTempFile("trash", "");
        assertTrue(dir.delete() && dir.mkdir());
        final File note = new File(dir, "a.md");
        assertEquals(".trashbin-a.md", ReMarkorTrashNames.trashTarget(note).getName());
        assertTrue(new File(dir, ".trashbin-a.md").createNewFile());
        assertEquals(".trashbin~2-a.md", ReMarkorTrashNames.trashTarget(note).getName());
    }

    @Test
    public void restoresBesideTakenNames() throws IOException {
        final File dir = File.createTempFile("trash", "");
        assertTrue(dir.delete() && dir.mkdir());
        assertEquals("a.md", ReMarkorTrashNames.restoreTarget(dir, "a.md", false).getName());
        for (final String name : new String[]{"a.md", ".nomedia", "v1.2"}) {
            assertTrue(new File(dir, name).createNewFile());
        }
        assertEquals("a (2).md", ReMarkorTrashNames.restoreTarget(dir, "a.md", false).getName());
        assertEquals(".nomedia (2)", ReMarkorTrashNames.restoreTarget(dir, ".nomedia", false).getName());
        assertEquals("v1.2 (2)", ReMarkorTrashNames.restoreTarget(dir, "v1.2", true).getName());
    }

    @Test
    public void seesTrashedFolders() {
        assertTrue(ReMarkorTrashNames.hasTrashedParent(new File("/n/.trashbin-f/a.md")));
        assertFalse(ReMarkorTrashNames.hasTrashedParent(new File("/n/f/.trashbin-a.md")));
        assertTrue(ReMarkorTrashNames.isInTrash(new File("/n/f/.trashbin-a.md")));
        assertFalse(ReMarkorTrashNames.isInTrash(new File("/n/f/a.md")));
    }
}
