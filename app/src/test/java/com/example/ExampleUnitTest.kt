package com.example

import com.example.data.CatalogItem
import com.example.data.DirectMessage
import com.example.data.Post
import com.example.data.PostMediaType
import com.example.data.ScreenTimeHelper
import com.example.data.StoryHighlight
import com.example.data.TagPermission
import com.example.data.UserProfile
import com.example.ui.components.ProfileQrMatrixHelper
import com.example.util.MentionUtils
import com.example.util.PhotoEdits
import com.example.util.PhotoFilter
import com.example.util.ShareUtils
import com.example.util.formatRelativeTime
import com.google.firebase.Timestamp
import org.junit.Assert.assertEquals
import org.junit.Assert.assertFalse
import org.junit.Assert.assertNull
import org.junit.Assert.assertTrue
import org.junit.Test
import java.util.Date
import java.util.concurrent.TimeUnit

class ExampleUnitTest {
    @Test
    fun formatRelativeTime_formatsCalmHumanReadableIntervals() {
        val nowMillis = 1_760_000_000_000L

        assertEquals("just now", formatRelativeTime(null, nowMillis))
        assertEquals(
            "just now",
            formatRelativeTime(Timestamp(Date(nowMillis - TimeUnit.SECONDS.toMillis(25))), nowMillis)
        )
        assertEquals(
            "2m ago",
            formatRelativeTime(Timestamp(Date(nowMillis - TimeUnit.MINUTES.toMillis(2))), nowMillis)
        )
        assertEquals(
            "5h ago",
            formatRelativeTime(Timestamp(Date(nowMillis - TimeUnit.HOURS.toMillis(5))), nowMillis)
        )
        assertEquals(
            "yesterday",
            formatRelativeTime(Timestamp(Date(nowMillis - TimeUnit.DAYS.toMillis(1))), nowMillis)
        )
        assertEquals(
            "4d ago",
            formatRelativeTime(Timestamp(Date(nowMillis - TimeUnit.DAYS.toMillis(4))), nowMillis)
        )
        assertEquals(
            "2w ago",
            formatRelativeTime(Timestamp(Date(nowMillis - TimeUnit.DAYS.toMillis(14))), nowMillis)
        )
    }

    @Test
    fun mentionUtils_extractsAndInsertsAliasesCorrectly() {
        val extracted = MentionUtils.extractMentionedAliases(
            "Coffee walk with @maya_woods and @Leo_99 (plus @maya_woods!)"
        )
        assertEquals(listOf("maya_woods", "leo_99"), extracted)

        assertEquals("ma", MentionUtils.extractTrailingMentionQuery("Hello @Ma"))
        assertEquals("", MentionUtils.extractTrailingMentionQuery("@"))
        assertNull(MentionUtils.extractTrailingMentionQuery("test@example.com"))

        assertEquals(
            "Morning @maya_woods ",
            MentionUtils.insertMention("Morning @ma", "maya_woods")
        )

        val candidates = listOf(
            UserProfile(uid = "1", alias = "maya_woods", tagPermission = TagPermission.EVERYONE.name),
            UserProfile(uid = "2", alias = "mason_k", tagPermission = TagPermission.NOBODY.name)
        )
        val filtered = MentionUtils.filterMentionCandidates(candidates, "ma")
        assertEquals(listOf("maya_woods"), filtered.map { it.alias })
    }

    @Test
    fun mentionUtils_extractsHashtagsDeterministically() {
        val tags = MentionUtils.extractHashtags(
            "Evening walk #QuietEvening with #FilmPhoto and #quietevening #A"
        )
        assertEquals(listOf("quietevening", "filmphoto"), tags)
    }

    @Test
    fun photoEdits_detectsIdentityVsModifiedStates() {
        assertTrue(PhotoEdits().isIdentity())
        assertFalse(PhotoEdits(filter = PhotoFilter.WARM_STONE).isIdentity())
        assertFalse(PhotoEdits(rotationDegrees = 90).isIdentity())
        assertFalse(PhotoEdits(brightness = 0.2f).isIdentity())
        assertFalse(PhotoEdits(overlayText = "Kyoto").isIdentity())
    }

    @Test
    fun postMediaTypeAndRichModels_parseAndSerializeCleanly() {
        val clipPost = Post(
            id = "p1",
            authorId = "u1",
            authorAlias = "maya",
            mediaType = PostMediaType.CLIP.name,
            musicLabel = "Lo-Fi Sunset",
            audioDurationSec = 14
        )
        assertTrue(clipPost.isClip())
        assertEquals(PostMediaType.CLIP, clipPost.parsedMediaType())
        assertEquals("Lo-Fi Sunset", clipPost.toCreateMap()["musicLabel"])
        assertEquals(PostMediaType.CLIP.name, clipPost.toCreateMap()["mediaType"])

        val highlight = StoryHighlight(id = "h1", ownerId = "u1", title = "Travel", noteText = "Kyoto morning")
        assertEquals("Travel", highlight.title)

        val richMessage = DirectMessage(
            id = "m1",
            senderId = "u1",
            senderAlias = "maya",
            body = "Check this spot",
            locationLabel = "Shibuya",
            sharedPostId = "p1",
            sharedPostAuthorAlias = "alex"
        )
        assertEquals("Shibuya", richMessage.locationLabel)
        assertEquals("p1", richMessage.sharedPostId)
    }

    @Test
    fun screenTimeHelper_tracksRolloverLimitsAndFormatting() {
        assertEquals("2026-12-08" to 130L, ScreenTimeHelper.nextUsageSnapshot("2026-12-08", 120L, "2026-12-08", 10L))
        assertEquals("2026-12-09" to 10L, ScreenTimeHelper.nextUsageSnapshot("2026-12-08", 900L, "2026-12-09", 10L))

        assertFalse(ScreenTimeHelper.shouldShowReminder(1200L, 0, "2026-12-08", ""))
        assertFalse(ScreenTimeHelper.shouldShowReminder(899L, 15, "2026-12-08", ""))
        assertTrue(ScreenTimeHelper.shouldShowReminder(900L, 15, "2026-12-08", ""))
        assertFalse(ScreenTimeHelper.shouldShowReminder(1800L, 15, "2026-12-08", "2026-12-08"))

        assertEquals("0m", ScreenTimeHelper.formatDuration(0L))
        assertEquals("<1m", ScreenTimeHelper.formatDuration(35L))
        assertEquals("14m", ScreenTimeHelper.formatDuration(840L))
        assertEquals("1h 15m", ScreenTimeHelper.formatDuration(4500L))
    }

    @Test
    fun screenTimeHelper_appendRecentSearchDeduplicatesAndCaps() {
        var list = emptyList<String>()
        list = ScreenTimeHelper.appendRecentSearch(list, "a")
        assertTrue(list.isEmpty())

        list = ScreenTimeHelper.appendRecentSearch(list, "#Kyoto")
        list = ScreenTimeHelper.appendRecentSearch(list, "maya")
        list = ScreenTimeHelper.appendRecentSearch(list, "#kyoto")
        assertEquals(listOf("#kyoto", "maya"), list)

        listOf("t1", "t2", "t3", "t4", "t5", "t6").forEach {
            list = ScreenTimeHelper.appendRecentSearch(list, it, maxItems = 6)
        }
        assertEquals(6, list.size)
        assertEquals("t6", list.first())
    }

    @Test
    fun profileQrMatrixHelper_isDeterministicAndHasFinderCorners() {
        val m1 = ProfileQrMatrixHelper.generateMatrix("haven:@maya:u1")
        val m2 = ProfileQrMatrixHelper.generateMatrix("haven:@maya:u1")
        assertEquals(21, m1.size)
        assertEquals(21, m1.first().size)
        assertEquals(m1, m2)
        // Top-left finder corners and center dot
        assertTrue(m1[0][0])
        assertTrue(m1[3][3])
        assertFalse(m1[1][1])
        // Top-right finder corner
        assertTrue(m1[0][20])
        assertTrue(m1[3][17])
    }

    @Test
    fun shareUtils_formatsCatalogInquiryDraftCleanly() {
        val priced = CatalogItem(id = "c1", title = "Matcha Bowl", priceLabel = "$42")
        val unpriced = CatalogItem(id = "c2", title = "Custom Print", priceLabel = "")
        assertEquals(
            "Hi! I'm interested in \"Matcha Bowl\" (\$42). Is it currently available?",
            ShareUtils.formatCatalogInquiryDraft(priced)
        )
        assertEquals(
            "Hi! I'm interested in \"Custom Print\". Is it currently available?",
            ShareUtils.formatCatalogInquiryDraft(unpriced)
        )
    }
}

