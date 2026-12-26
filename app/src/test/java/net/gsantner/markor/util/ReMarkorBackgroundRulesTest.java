// Added for ReMarkor
package net.gsantner.markor.util;

import static org.junit.Assert.assertEquals;
import static org.junit.Assert.assertFalse;
import static org.junit.Assert.assertTrue;

import org.junit.Test;

public class ReMarkorBackgroundRulesTest {

    @Test
    public void choosesThePicture() {
        final String[] all = {"dp", "lp", "dl", "ll"};
        assertEquals(0, ReMarkorBackgroundRules.choose(all, true, false));
        assertEquals(1, ReMarkorBackgroundRules.choose(all, false, false));
        assertEquals(2, ReMarkorBackgroundRules.choose(all, true, true));
        assertEquals(3, ReMarkorBackgroundRules.choose(all, false, true));
        // Same theme comes before same orientation
        assertEquals(0, ReMarkorBackgroundRules.choose(new String[]{"dp", "", "", "ll"}, true, true));
        assertEquals(3, ReMarkorBackgroundRules.choose(new String[]{"", "", "", "ll"}, true, false));
        assertEquals(1, ReMarkorBackgroundRules.choose(new String[]{"", "lp", "", ""}, true, true));
        assertEquals(-1, ReMarkorBackgroundRules.choose(new String[]{"", "", "", ""}, true, true));
    }

    @Test
    public void turnsOnlyPortraitPicturesSideways() {
        assertTrue(ReMarkorBackgroundRules.turned(0, true, true));
        assertTrue(ReMarkorBackgroundRules.turned(1, true, true));
        assertFalse(ReMarkorBackgroundRules.turned(2, true, true));
        assertFalse(ReMarkorBackgroundRules.turned(0, true, false));
        assertFalse(ReMarkorBackgroundRules.turned(0, false, true));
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
