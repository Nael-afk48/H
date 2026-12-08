package com.example.util

import androidx.compose.ui.graphics.Color
import androidx.compose.ui.text.AnnotatedString
import androidx.compose.ui.text.LinkAnnotation
import androidx.compose.ui.text.SpanStyle
import androidx.compose.ui.text.TextLinkStyles
import androidx.compose.ui.text.buildAnnotatedString
import androidx.compose.ui.text.font.FontWeight
import com.example.data.TagPermission
import com.example.data.UserProfile

object MentionUtils {

    private val MENTION_REGEX = Regex("(?<![a-z0-9_])@([a-z0-9_]{3,20})")
    private val HASHTAG_REGEX = Regex("(?<![a-z0-9_])#([a-z0-9_]{2,30})")
    private val TRAILING_MENTION_REGEX = Regex("(?:^|\\s)@([a-z0-9_]{0,20})$")

    fun extractMentionedAliases(text: String): List<String> =
        MENTION_REGEX.findAll(text.lowercase())
            .map { it.groupValues[1] }
            .distinct()
            .take(5)
            .toList()

    fun extractHashtags(text: String): List<String> =
        HASHTAG_REGEX.findAll(text.lowercase())
            .map { it.groupValues[1] }
            .distinct()
            .take(8)
            .toList()

    fun extractTrailingMentionQuery(text: String): String? {
        val match = TRAILING_MENTION_REGEX.find(text.lowercase()) ?: return null
        return match.groupValues[1]
    }

    fun insertMention(text: String, alias: String): String {
        val cleanAlias = alias.trim().lowercase().removePrefix("@")
        val match = TRAILING_MENTION_REGEX.find(text.lowercase()) ?: return "$text @$cleanAlias "
        val tokenStart = match.range.first + if (text[match.range.first].isWhitespace()) 1 else 0
        return buildString {
            append(text.substring(0, tokenStart))
            append("@")
            append(cleanAlias)
            append(" ")
        }
    }

    fun filterMentionCandidates(
        profiles: List<UserProfile>,
        query: String
    ): List<UserProfile> {
        val clean = query.trim().lowercase().removePrefix("@")
        return profiles.filter { profile ->
            TagPermission.fromRaw(profile.tagPermission) != TagPermission.NOBODY &&
                (clean.isEmpty() ||
                    profile.alias.contains(clean, ignoreCase = true) ||
                    profile.displayName.contains(clean, ignoreCase = true))
        }.take(6)
    }

    fun buildMentionAnnotatedString(
        text: String,
        mentionColor: Color,
        hashtagColor: Color = mentionColor,
        onMentionClick: ((String) -> Unit)? = null,
        onHashtagClick: ((String) -> Unit)? = null
    ): AnnotatedString = buildAnnotatedString {
        append(text)
        val lowered = text.lowercase()
        MENTION_REGEX.findAll(lowered).forEach { match ->
            val alias = match.groupValues[1]
            val start = match.range.first
            val end = match.range.last + 1
            val style = SpanStyle(
                color = mentionColor,
                fontWeight = FontWeight.SemiBold
            )
            addStyle(style = style, start = start, end = end)
            if (onMentionClick != null) {
                addLink(
                    clickable = LinkAnnotation.Clickable(
                        tag = "mention_$alias",
                        styles = TextLinkStyles(style = style)
                    ) {
                        onMentionClick(alias)
                    },
                    start = start,
                    end = end
                )
            }
        }
        HASHTAG_REGEX.findAll(lowered).forEach { match ->
            val tag = match.groupValues[1]
            val start = match.range.first
            val end = match.range.last + 1
            val style = SpanStyle(
                color = hashtagColor,
                fontWeight = FontWeight.Medium
            )
            addStyle(style = style, start = start, end = end)
            if (onHashtagClick != null) {
                addLink(
                    clickable = LinkAnnotation.Clickable(
                        tag = "hashtag_$tag",
                        styles = TextLinkStyles(style = style)
                    ) {
                        onHashtagClick(tag)
                    },
                    start = start,
                    end = end
                )
            }
        }
    }
}
