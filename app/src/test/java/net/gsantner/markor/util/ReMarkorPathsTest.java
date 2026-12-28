// Added for ReMarkor
package net.gsantner.markor.util;

import static org.junit.Assert.assertEquals;
import static org.junit.Assert.assertFalse;
import static org.junit.Assert.assertNull;
import static org.junit.Assert.assertTrue;

import org.junit.Test;

import java.util.Arrays;
import java.util.Map;

public class ReMarkorPathsTest {

    @Test
    public void knowsWhatIsInside() {
        assertTrue(ReMarkorPaths.isWithin("/n/a/x.md", "/n/a"));
        assertTrue(ReMarkorPaths.isWithin("/n/a", "/n/a"));
        assertFalse(ReMarkorPaths.isWithin("/n/ab.md", "/n/a"));
    }

    @Test
    public void followsMoves() {
        assertEquals("/n/b/x.md", ReMarkorPaths.moved("/n/a/x.md", "/n/a", "/n/b"));
        assertEquals("/n/y.md", ReMarkorPaths.moved("/n/x.md", "/n/x.md", "/n/y.md"));
        assertNull(ReMarkorPaths.moved("/n/c.md", "/n/a", "/n/b"));
    }

    @Test
    public void guessesTheRestOfAFolder() {
        final Map<String, String> guesses = ReMarkorPaths.alongside("/n/a/x.md", "/n/b/x.md",
                Arrays.asList("/n/a/x.md", "/n/a/y.md", "/n/c/z.md"));
        assertEquals(1, guesses.size());
        assertEquals("/n/b/y.md", guesses.get("/n/a/y.md"));
        assertTrue(ReMarkorPaths.alongside("/n/a/x.md", "/n/a/w.md", Arrays.asList("/n/a/y.md")).isEmpty());
    }
}
