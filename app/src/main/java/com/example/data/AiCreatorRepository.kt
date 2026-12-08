package com.example.data

import android.graphics.Bitmap
import android.util.Log
import com.google.firebase.Firebase
import com.google.firebase.ai.GenerativeModel
import com.google.firebase.ai.ai
import com.google.firebase.ai.type.Content
import com.google.firebase.ai.type.QuotaExceededException
import com.google.firebase.ai.type.RequestTimeoutException
import com.google.firebase.ai.type.Schema
import com.google.firebase.ai.type.ServerException
import com.google.firebase.ai.type.ThinkingLevel
import com.google.firebase.ai.type.content
import com.google.firebase.ai.type.generationConfig
import com.google.firebase.ai.type.thinkingConfig
import kotlinx.coroutines.CancellationException
import kotlinx.coroutines.TimeoutCancellationException
import kotlinx.coroutines.withTimeout
import org.json.JSONObject

private const val TAG = "AiCreatorRepository"
private const val PRIMARY_MODEL_ID = "gemini-4-hydrogen"
private const val FALLBACK_MODEL_ID = "gemini-3.5-flash-lite"
private const val PRIMARY_TIMEOUT_MS = 25_000L
private const val FALLBACK_TIMEOUT_MS = 35_000L

data class AiPostIdeaResult(
    val caption: String,
    val hashtags: List<String>,
    val bestFormatTip: String,
    val bestTimeWindow: String
)

data class ThreadAiBrief(
    val summary: String,
    val suggestedReplies: List<String>
)

class AiCreatorRepository {

    private val postIdeasSchema = Schema.obj(
        properties = mapOf(
            "caption" to Schema.string(description = "A warm, thoughtful, minimalist social post caption under 220 characters"),
            "hashtags" to Schema.array(
                items = Schema.string(),
                description = "3 to 5 concise lowercase hashtags without # prefix"
            ),
            "bestFormatTip" to Schema.string(description = "Brief advice on photo carousel, poll, or story framing"),
            "bestTimeWindow" to Schema.string(description = "Recommended calm posting time window, e.g. 8:00 AM - 10:00 AM")
        )
    )

    private val threadBriefSchema = Schema.obj(
        properties = mapOf(
            "summary" to Schema.string(description = "Concise 2-sentence overview of the post and discussion"),
            "suggestedReplies" to Schema.array(
                items = Schema.string(),
                description = "3 thoughtful, concise reply suggestions under 85 characters each"
            )
        )
    )

    private val dmRepliesSchema = Schema.obj(
        properties = mapOf(
            "replies" to Schema.array(
                items = Schema.string(),
                description = "3 calm, friendly quick-reply messages under 80 characters each"
            )
        )
    )

    private fun structuredModel(
        modelId: String,
        thinkingLevel: ThinkingLevel,
        schema: Schema
    ): GenerativeModel = Firebase.ai.generativeModel(
        modelName = modelId,
        generationConfig = generationConfig {
            responseMimeType = "application/json"
            responseSchema = schema
            maxOutputTokens = 4096
            thinkingConfig = thinkingConfig { this.thinkingLevel = thinkingLevel }
        }
    )

    private fun textModel(
        modelId: String,
        thinkingLevel: ThinkingLevel
    ): GenerativeModel = Firebase.ai.generativeModel(
        modelName = modelId,
        generationConfig = generationConfig {
            maxOutputTokens = 2048
            thinkingConfig = thinkingConfig { this.thinkingLevel = thinkingLevel }
        }
    )

    suspend fun generatePostCoachIdea(
        topic: String,
        circle: HavenCircle,
        accountType: AccountType
    ): Result<AiPostIdeaResult> = runTextWithFailover(
        promptText = """
            You are an editorial assistant for 'haven', a calm luxury chronological social sanctuary.
            Account mode: ${accountType.label}.
            Circle: ${circle.label}.
            User prompt or idea: "$topic".
            Write an authentic, refined caption (max 220 characters, plain English, no hype or clickbait), 3 to 5 lowercase hashtags without '#', one concise format suggestion, and a calm posting window.
        """.trimIndent(),
        schema = postIdeasSchema
    ).mapCatching { rawJson -> parsePostIdeaJson(rawJson) }

    suspend fun analyzePhotoForPost(
        bitmap: Bitmap,
        circle: HavenCircle
    ): Result<AiPostIdeaResult> = runContentWithFailover(
        prompt = content {
            image(bitmap)
            text(
                """
                Analyze this photograph for a post on 'haven' in the '${circle.label}' circle.
                Suggest an evocative, calm caption under 220 characters, 3 to 5 relevant lowercase hashtags without '#', a visual/carousel framing tip, and a recommended posting time window.
                """.trimIndent()
            )
        },
        schema = postIdeasSchema
    ).mapCatching { rawJson -> parsePostIdeaJson(rawJson) }

    suspend fun generatePhotoAltText(bitmap: Bitmap): Result<String> = runContentWithFailover(
        prompt = content {
            image(bitmap)
            text(
                """
                Write a clear, natural visual accessibility description (Alt-Text) for screen-reader users of this photograph.
                Be accurate and concise (1-2 sentences, under 180 characters). Do not start with "Image of" or "Photo of".
                """.trimIndent()
            )
        },
        schema = null
    ).mapCatching { text -> text.trim().take(200) }

    suspend fun summarizeThreadAndSuggestReplies(
        post: Post,
        comments: List<PostComment>
    ): Result<ThreadAiBrief> {
        val commentLines = comments.takeLast(12).joinToString("\n") { c ->
            "- @${c.authorAlias}: ${c.body.take(140)}"
        }.ifBlank { "No replies yet." }
        return runTextWithFailover(
            promptText = """
                Summarize this calm thread on 'haven' and suggest 3 thoughtful replies.
                Original post by @${post.authorAlias} (${post.parsedCircle().label}): "${post.caption.take(260)}"
                Recent replies:
                $commentLines

                Provide a concise 2-sentence summary and 3 friendly, specific quick-reply options under 85 characters each.
            """.trimIndent(),
            schema = threadBriefSchema
        ).mapCatching { rawJson -> parseThreadBriefJson(rawJson) }
    }

    suspend fun suggestDmReplies(
        peerAlias: String,
        recentMessages: List<DirectMessage>,
        currentUid: String
    ): Result<List<String>> {
        val transcript = recentMessages.takeLast(8).joinToString("\n") { msg ->
            val speaker = if (msg.senderId == currentUid) "Me" else "@$peerAlias"
            val snippet = when {
                msg.body.isNotBlank() -> msg.body.take(140)
                !msg.locationLabel.isNullOrBlank() -> "[Shared location: ${msg.locationLabel}]"
                !msg.imageBase64.isNullOrBlank() -> "[Shared photo]"
                !msg.audioBase64.isNullOrBlank() -> "[Voice note]"
                else -> "[Attachment]"
            }
            "$speaker: $snippet"
        }.ifBlank { "New conversation with @$peerAlias." }

        return runTextWithFailover(
            promptText = """
                Suggest 3 natural, calm direct-message reply options for Me to send to @$peerAlias based on the recent messages:
                $transcript

                Each reply must be polite, concise (under 80 characters), and contextually relevant.
            """.trimIndent(),
            schema = dmRepliesSchema
        ).mapCatching { rawJson -> parseDmRepliesJson(rawJson) }
    }

    suspend fun analyzeCreatorStrategy(
        profile: UserProfile,
        posts: List<Post>,
        stats: ProfileStats,
        followersCount: Int
    ): Result<String> {
        val topCaptions = posts.take(5).joinToString("\n") { p ->
            "- [${p.parsedCircle().label}] \"${p.caption.take(80)}\" (${p.reactionCount} likes, ${p.commentCount} replies)"
        }.ifBlank { "No published posts yet." }
        return runTextWithFailover(
            promptText = """
                Provide a concise, actionable creator & audience strategy brief for @${profile.alias} (${profile.parsedAccountType().label}).
                Real account metrics:
                - Followers: $followersCount
                - Total posts: ${stats.totalMoments}
                - Total reactions: ${stats.totalReactions}
                - Total replies: ${stats.totalReplies}
                Recent posts:
                $topCaptions

                Cover in 3 short sections with plain headings:
                1. Audience & Performance Readout (estimate engagement health based on the metrics above)
                2. Content & Format Prediction (recommend carousels, polls, or circle focus)
                3. Next 3 Concrete Post Prompts tailored to their niche.
                Keep it crisp, calm, and practical (under 220 words).
            """.trimIndent(),
            schema = null
        )
    }

    suspend fun draftBusinessReply(
        profile: UserProfile,
        customerInquiry: String
    ): Result<String> = runTextWithFailover(
        promptText = """
            You are the customer care assistant for @${profile.alias} (${profile.displayName}, ${profile.parsedAccountType().label}${if (profile.categoryLabel.isNotBlank()) " · ${profile.categoryLabel}" else ""}).
            Bio: ${profile.bio}
            Contact email: ${profile.contactEmail.ifBlank { "via Direct Message" }}
            Customer inquiry: "$customerInquiry"

            Write one polite, clear, helpful reply under 90 words that answers warmly and invites next steps cleanly.
        """.trimIndent(),
        schema = null
    )

    suspend fun checkCaptionSafety(caption: String): Result<String> {
        val clean = caption.trim().take(400)
        if (clean.length < 3) {
            return Result.failure(IllegalArgumentException("Write at least a few words first."))
        }
        return runTextWithFailover(
            promptText = """
                Review this social post draft for community safety, harassment/spam risk, and calm tone on 'haven':
                "$clean"

                Reply in 2 concise sentences: first state if it looks welcoming/safe or flags any risk (spam, hostility, privacy exposure), then give one quick polish tip.
            """.trimIndent(),
            schema = null
        )
    }

    private suspend fun runTextWithFailover(
        promptText: String,
        schema: Schema?
    ): Result<String> = runContentWithFailover(
        prompt = content { text(promptText) },
        schema = schema
    )

    private suspend fun runContentWithFailover(
        prompt: Content,
        schema: Schema?
    ): Result<String> {
        val primary = if (schema != null) {
            structuredModel(PRIMARY_MODEL_ID, ThinkingLevel.LOW, schema)
        } else {
            textModel(PRIMARY_MODEL_ID, ThinkingLevel.LOW)
        }
        return try {
            val output = streamWithTimeout(primary, prompt, PRIMARY_TIMEOUT_MS)
            Result.success(output)
        } catch (e: CancellationException) {
            if (e !is TimeoutCancellationException) throw e
            fallbackStream(prompt, schema, e)
        } catch (e: Exception) {
            if (!isTransientAiFailure(e)) {
                Log.e(TAG, "AI request failed (non-transient)", e)
                return Result.failure(e)
            }
            fallbackStream(prompt, schema, e)
        }
    }

    private suspend fun fallbackStream(
        prompt: Content,
        schema: Schema?,
        primaryError: Exception
    ): Result<String> {
        Log.w(TAG, "Primary AI model transient issue, retrying fallback $FALLBACK_MODEL_ID", primaryError)
        val fallback = if (schema != null) {
            structuredModel(FALLBACK_MODEL_ID, ThinkingLevel.MINIMAL, schema)
        } else {
            textModel(FALLBACK_MODEL_ID, ThinkingLevel.MINIMAL)
        }
        return try {
            val output = streamWithTimeout(fallback, prompt, FALLBACK_TIMEOUT_MS)
            Result.success(output)
        } catch (e: CancellationException) {
            if (e is TimeoutCancellationException) {
                Result.failure(IllegalStateException("AI request timed out. Please try again."))
            } else {
                throw e
            }
        } catch (e: Exception) {
            Log.e(TAG, "Fallback AI model failed", e)
            Result.failure(e)
        }
    }

    private suspend fun streamWithTimeout(
        model: GenerativeModel,
        prompt: Content,
        timeoutMs: Long
    ): String = withTimeout(timeoutMs) {
        val sb = StringBuilder()
        model.generateContentStream(prompt).collect { chunk ->
            chunk.text?.let { sb.append(it) }
        }
        val text = sb.toString().trim()
        if (text.isEmpty()) throw IllegalStateException("AI returned an empty response.")
        text
    }

    private fun isTransientAiFailure(e: Exception): Boolean {
        if (e is TimeoutCancellationException || e is RequestTimeoutException || e is QuotaExceededException) {
            return true
        }
        if (e is ServerException) {
            val msg = e.localizedMessage.orEmpty()
            return msg.contains("429") || msg.contains("503") || msg.contains("504") ||
                msg.contains("UNAVAILABLE", ignoreCase = true) || msg.contains("DEADLINE", ignoreCase = true)
        }
        return false
    }

    private fun parsePostIdeaJson(rawJson: String): AiPostIdeaResult {
        val json = JSONObject(rawJson)
        val caption = json.optString("caption", "").trim()
        val hashtagsArr = json.optJSONArray("hashtags")
        val hashtags = buildList {
            if (hashtagsArr != null) {
                for (i in 0 until hashtagsArr.length()) {
                    val tag = hashtagsArr.optString(i, "").trim().removePrefix("#").lowercase()
                    if (tag.isNotBlank()) add("#$tag")
                }
            }
        }
        val bestFormatTip = json.optString("bestFormatTip", "").trim()
        val bestTimeWindow = json.optString("bestTimeWindow", "").trim()
        return AiPostIdeaResult(
            caption = caption,
            hashtags = hashtags,
            bestFormatTip = bestFormatTip,
            bestTimeWindow = bestTimeWindow
        )
    }

    private fun parseThreadBriefJson(rawJson: String): ThreadAiBrief {
        val json = JSONObject(rawJson)
        val summary = json.optString("summary", "").trim()
        val arr = json.optJSONArray("suggestedReplies")
        val replies = buildList {
            if (arr != null) {
                for (i in 0 until arr.length()) {
                    val item = arr.optString(i, "").trim()
                    if (item.isNotBlank()) add(item)
                }
            }
        }.take(3)
        return ThreadAiBrief(summary = summary, suggestedReplies = replies)
    }

    private fun parseDmRepliesJson(rawJson: String): List<String> {
        val json = JSONObject(rawJson)
        val arr = json.optJSONArray("replies")
        return buildList {
            if (arr != null) {
                for (i in 0 until arr.length()) {
                    val item = arr.optString(i, "").trim()
                    if (item.isNotBlank()) add(item)
                }
            }
        }.take(3)
    }
}
