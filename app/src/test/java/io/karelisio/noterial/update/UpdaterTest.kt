package io.karelisio.noterial.update

import org.json.JSONObject
import org.junit.Assert.assertEquals
import org.junit.Assert.assertFalse
import org.junit.Assert.assertNull
import org.junit.Assert.assertTrue
import org.junit.Test

class UpdaterTest {
    @Test fun versionsCompareNumerically() {
        assertTrue(compareVersions("0.2.0", "0.10.0") < 0)
        assertTrue(compareVersions("0.10.0", "0.9.9") > 0)
        assertEquals(0, compareVersions("1.0.0", "1.0.0"))
        assertEquals(0, compareVersions("v1.2.3", "1.2.3"))
        assertTrue(compareVersions("v1.0.1", "v1.0.0") > 0)
        assertEquals(0, compareVersions("1.0", "1.0.0"))
        assertEquals(0, compareVersions("2.0.0-beta", "2.0.0"))
    }

    @Test fun firstApkAssetIsChosen() {
        val json = JSONObject(
            """
            {"tag_name": "v0.3.0", "body": "## Nouveautés\n- Accueil animé",
             "assets": [
               {"name": "checksums.txt", "browser_download_url": "https://example.invalid/checksums.txt", "size": 10},
               {"name": "noterial-0.3.0.apk", "browser_download_url": "https://example.invalid/noterial-0.3.0.apk", "size": 1234},
               {"name": "autre.APK", "browser_download_url": "https://example.invalid/autre.APK", "size": 99}
             ]}
            """,
        )
        val r = parseRelease(json)!!
        assertEquals("0.3.0", r.version)
        assertEquals("https://example.invalid/noterial-0.3.0.apk", r.apkUrl)
        assertEquals(1234L, r.size)
        assertEquals("## Nouveautés\n- Accueil animé", r.notes)
    }

    @Test fun releaseWithoutApkIsIgnored() {
        assertNull(parseRelease(JSONObject("""{"tag_name": "v1.0.0", "body": null, "assets": [{"name": "a.zip", "browser_download_url": "x"}]}""")))
        assertNull(parseRelease(JSONObject("""{"tag_name": "v1.0.0"}""")))
    }

    @Test fun nullBodyGivesEmptyNotes() {
        val r = parseRelease(JSONObject("""{"tag_name": "v1.0.0", "body": null, "assets": [{"name": "a.apk", "browser_download_url": "u"}]}"""))!!
        assertEquals("", r.notes)
    }

    @Test fun checkAtMostEverySixHours() {
        val h = 3600_000L
        assertTrue(checkDue(0, 100 * h)) // jamais vérifié
        assertFalse(checkDue(10 * h, 10 * h + 5 * h))
        assertFalse(checkDue(10 * h, 16 * h - 1))
        assertTrue(checkDue(10 * h, 16 * h))
        assertTrue(checkDue(10 * h, 9 * h)) // horloge reculée
    }
}
