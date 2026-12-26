// Added for ReMarkor
package net.gsantner.markor.util;

import static org.junit.Assert.assertEquals;
import static org.junit.Assert.assertFalse;
import static org.junit.Assert.assertTrue;

import org.junit.Test;

public class ReMarkorBackgroundRulesTest {

    @Test
    public void choosesThePicture() {
        assertEquals("a", ReMarkorBackgroundRules.picture("a", "", "", true, true));
        assertEquals("d", ReMarkorBackgroundRules.picture("a", "d", "", true, false));
        assertEquals("a", ReMarkorBackgroundRules.picture("a", "d", "", false, false));
        assertEquals("w", ReMarkorBackgroundRules.picture("a", "d", "w", true, true));
        assertEquals("d", ReMarkorBackgroundRules.picture("a", "d", "w", true, false));
    }

    @Test
    public void turnsOnlyWhenSidewaysWithoutAHorizontalPicture() {
        assertTrue(ReMarkorBackgroundRules.turned("", true, true));
        assertFalse(ReMarkorBackgroundRules.turned("", true, false));
        assertFalse(ReMarkorBackgroundRules.turned("", false, true));
        assertFalse(ReMarkorBackgroundRules.turned("w", true, true));
    }

    @Test
    public void dims() {
        assertEquals(0, ReMarkorBackgroundRules.dimColor(0));
        assertEquals(0x7F000000, ReMarkorBackgroundRules.dimColor(-50));
        assertEquals(0x7FFFFFFF, ReMarkorBackgroundRules.dimColor(50));
        assertEquals(ReMarkorBackgroundRules.dimColor(80), ReMarkorBackgroundRules.dimColor(100));
    }

    @Test
    public void shrinksBigPictures() {
        assertEquals(1, ReMarkorBackgroundRules.sampleSize(1000, 2000, 2400));
        assertEquals(2, ReMarkorBackgroundRules.sampleSize(6000, 4000, 2400));
        assertEquals(1, ReMarkorBackgroundRules.sampleSize(4000, 3000, 2400));
        assertEquals(4, ReMarkorBackgroundRules.sampleSize(12000, 9000, 3120));
    }
}
