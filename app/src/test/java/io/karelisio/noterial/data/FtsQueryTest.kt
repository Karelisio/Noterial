package io.karelisio.noterial.data

import org.junit.Assert.assertEquals
import org.junit.Assert.assertNull
import org.junit.Test

class FtsQueryTest {
    @Test
    fun prefixPerWordAndStripsFtsSyntax() {
        assertEquals("j* ai* été*", ftsQuery("  j'ai \"été\"* "))
        assertEquals("rime* NEAR* x*", ftsQuery("rime -NEAR(x)"))
        assertNull(ftsQuery(" :*- "))
    }
}
