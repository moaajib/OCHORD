package com.music.ochord

import com.music.ochord.data.AppUpdateChecker
import kotlinx.serialization.json.Json
import kotlinx.serialization.json.jsonArray
import kotlinx.serialization.json.jsonObject
import org.junit.Assert.assertEquals
import org.junit.Assert.assertNull
import org.junit.Test

class UpdateAssetSelectionTest {

    @Test fun universal22WorksOnAllSupportedAbis() {
        val only = Json.parseToJsonElement(
            """{"assets":[{"name":"OCHORD-v2.2.apk","browser_download_url":"https://x/universal","state":"uploaded","size":100}]}"""
        ).jsonObject
        for (abi in listOf("arm64-v8a", "armeabi-v7a", "x86", "x86_64")) {
            assertEquals("OCHORD-v2.2.apk", AppUpdateChecker.selectUpdateApk(only, listOf(abi), "OCHORD-")?.name)
        }
    }

    private val release = Json.parseToJsonElement(
        """
        {"assets":[
          {"name":"OCHORD-v1.9.1.apk","browser_download_url":"https://x/universal","state":"uploaded","digest":"sha256:${"a".repeat(64)}","size":100},
          {"name":"OCHORD-v1.9.1_arm64-v8a.apk","browser_download_url":"https://x/arm64","state":"uploaded","digest":"sha256:${"b".repeat(64)}","size":70},
          {"name":"OCHORD-v1.9.1_armeabi-v7a.apk","browser_download_url":"https://x/arm","state":"uploaded","digest":"sha256:${"c".repeat(64)}","size":60},
          {"name":"OCHORDTV-v1.9.1.apk","browser_download_url":"https://x/tv","state":"uploaded","digest":"sha256:${"d".repeat(64)}","size":90}
        ]}
        """.trimIndent(),
    ).jsonObject

    @Test
    fun `the device ABI split wins over the universal APK`() {
        val asset = AppUpdateChecker.selectUpdateApk(release, listOf("arm64-v8a", "armeabi-v7a"), "OCHORD-")
        assertEquals("OCHORD-v1.9.1_arm64-v8a.apk", asset?.name)
        assertEquals("https://x/arm64", asset?.url)
        assertEquals("b".repeat(64), asset?.sha256)
        assertEquals(70L, asset?.size)
    }

    @Test
    fun `the universal APK is the fallback when no ABI matches`() {
        val asset = AppUpdateChecker.selectUpdateApk(release, listOf("x86_64"), "OCHORD-")
        assertEquals("OCHORD-v1.9.1.apk", asset?.name)
    }

    @Test
    fun `the TV APK is never selected by the phone prefix`() {
        val asset = AppUpdateChecker.selectUpdateApk(release, listOf("arm64-v8a"), "OCHORD-")
        assertEquals("OCHORD-v1.9.1_arm64-v8a.apk", asset?.name)
        assertNull(AppUpdateChecker.selectUpdateApk(release, emptyList(), "NoSuchPrefix-"))
    }

    @Test
    fun `a different or unreadable package is refused, never thrown`() {
        assertEquals(true, AppUpdateChecker.isExpectedPackage("com.music.ochord", "com.music.ochord"))
        // A dev build offered the release APK.
        assertEquals(false, AppUpdateChecker.isExpectedPackage("com.music.ochord", "com.dev.bitchord"))
        assertEquals(false, AppUpdateChecker.isExpectedPackage(null, "com.music.ochord"))
    }

    @Test
    fun currentReleaseSplitsAndUniversal() {
        val arm = "OCHORD-2.0-arm64-v8a.apk"
        val intel = "OCHORD-2.0-x86_64.apk"
        val universal = "OCHORD-2.0-universal.apk"
        val assets = releases(listOf(arm, universal, intel)).first().jsonObject
        fun select(abi: String) = AppUpdateChecker.selectUpdateApk(assets, listOf(abi), "OCHORD-")?.name
        assertEquals(intel, select("x86_64"))
        assertEquals(arm, select("arm64-v8a"))
        assertEquals(universal, select("armeabi-v7a"))
        assertNull(AppUpdateChecker.selectUpdateApk(releases(listOf(arm)).first().jsonObject, listOf("x86_64"), "OCHORD-"))
    }

    private fun apk(name: String) =
        """{"name":"$name","browser_download_url":"https://x/$name","state":"uploaded"}"""

    private fun releases(vararg assetNames: List<String>) = Json.parseToJsonElement(
        assetNames.joinToString(",", "[", "]") { names -> """{"assets":[${names.joinToString(",") { apk(it) }}]}""" },
    ).jsonArray

    @Test
    fun `TV skips a newer release that has no TV APK`() {
        val update = AppUpdateChecker.findTvUpdate(
            releases(listOf("OCHORD-v1.12.apk"), listOf("OCHORD-v1.11.apk", "OCHORDTV-v1.11.apk")),
            listOf("arm64-v8a"),
            "OCHORDTV-",
        )
        assertEquals("1.11", update?.version)
        assertEquals("OCHORDTV-v1.11.apk", update?.asset?.name)
    }

    @Test
    fun `TV version comes from the file name, not the release order`() {
        val update = AppUpdateChecker.findTvUpdate(
            releases(listOf("OCHORDTV-v1.9.apk"), listOf("OCHORDTV-v1.10.1_arm64-v8a.apk")),
            listOf("arm64-v8a"),
            "OCHORDTV-",
        )
        assertEquals("1.10.1", update?.version)
    }

    @Test
    fun `TV has nothing to offer when no release has a TV APK`() {
        assertNull(AppUpdateChecker.findTvUpdate(releases(listOf("OCHORD-v1.12.apk")), emptyList(), "OCHORDTV-"))
    }
}
