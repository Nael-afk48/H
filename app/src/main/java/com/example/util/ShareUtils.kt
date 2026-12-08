package com.example.util

import android.content.Context
import android.content.Intent
import android.graphics.Bitmap
import android.net.Uri
import androidx.core.content.FileProvider
import com.example.data.AccountType
import com.example.data.CatalogItem
import com.example.data.Post
import com.example.data.UserProfile
import java.io.File
import java.io.FileOutputStream

object ShareUtils {

    fun sharePost(context: Context, post: Post): Boolean {
        val circleLabel = post.parsedCircle().label
        val captionPart = post.caption.trim()
        val shareText = buildString {
            append("@${post.authorAlias} on haven · $circleLabel")
            if (!post.locationLabel.isNullOrBlank()) {
                append(" · ${post.locationLabel}")
            }
            if (captionPart.isNotEmpty()) {
                append("\n\n")
                append(captionPart)
            }
            if (!post.repostedAuthorAlias.isNullOrBlank() && !post.repostedCaption.isNullOrBlank()) {
                append("\n\nReposted from @${post.repostedAuthorAlias}: \"${post.repostedCaption}\"")
            }
        }

        val leadImage = post.allImages().firstOrNull()
        val imageUri = leadImage?.let { base64 ->
            writeTempShareImage(context, base64, post.id)
        }

        val sendIntent = Intent(Intent.ACTION_SEND).apply {
            putExtra(Intent.EXTRA_TEXT, shareText)
            putExtra(Intent.EXTRA_SUBJECT, "Moment by @${post.authorAlias} on haven")
            if (imageUri != null) {
                type = "image/jpeg"
                putExtra(Intent.EXTRA_STREAM, imageUri)
                addFlags(Intent.FLAG_GRANT_READ_URI_PERMISSION)
            } else {
                type = "text/plain"
            }
        }

        return try {
            val chooser = Intent.createChooser(sendIntent, "Share moment")
            chooser.addFlags(Intent.FLAG_ACTIVITY_NEW_TASK)
            context.startActivity(chooser)
            true
        } catch (_: Exception) {
            false
        }
    }

    fun shareProfileCard(context: Context, profile: UserProfile): Boolean {
        val shareText = buildString {
            append("Connect with @${profile.alias} on haven")
            if (profile.displayName.isNotBlank() && !profile.displayName.equals(profile.alias, ignoreCase = true)) {
                append(" (${profile.displayName})")
            }
            if (profile.parsedAccountType() != AccountType.PERSONAL) {
                append(" · ${profile.parsedAccountType().label}")
            }
            if (profile.bio.isNotBlank()) {
                append("\n\n${profile.bio.trim()}")
            }
            if (profile.websiteUrl.isNotBlank()) {
                append("\n${profile.websiteUrl.trim()}")
            }
        }

        val avatarUri = profile.avatarBase64?.let { base64 ->
            writeTempShareImage(context, base64, "profile_${profile.alias}")
        }

        val sendIntent = Intent(Intent.ACTION_SEND).apply {
            putExtra(Intent.EXTRA_TEXT, shareText)
            putExtra(Intent.EXTRA_SUBJECT, "@${profile.alias} on haven")
            if (avatarUri != null) {
                type = "image/jpeg"
                putExtra(Intent.EXTRA_STREAM, avatarUri)
                addFlags(Intent.FLAG_GRANT_READ_URI_PERMISSION)
            } else {
                type = "text/plain"
            }
        }

        return try {
            val chooser = Intent.createChooser(sendIntent, "Share @${profile.alias} profile")
            chooser.addFlags(Intent.FLAG_ACTIVITY_NEW_TASK)
            context.startActivity(chooser)
            true
        } catch (_: Exception) {
            false
        }
    }

    fun openExternalUrl(context: Context, rawUrl: String): Boolean {
        val trimmed = rawUrl.trim()
        if (trimmed.isBlank()) return false
        val normalized = when {
            trimmed.startsWith("https://", ignoreCase = true) -> trimmed
            trimmed.startsWith("http://", ignoreCase = true) -> trimmed
            trimmed.contains("://") -> return false
            else -> "https://$trimmed"
        }
        return try {
            val intent = Intent(Intent.ACTION_VIEW, Uri.parse(normalized)).apply {
                addFlags(Intent.FLAG_ACTIVITY_NEW_TASK)
            }
            context.startActivity(intent)
            true
        } catch (_: Exception) {
            false
        }
    }

    fun openEmailClient(context: Context, email: String, subject: String): Boolean {
        val clean = email.trim()
        if (clean.isBlank() || !clean.contains("@")) return false
        return try {
            val mailto = Uri.parse("mailto:${Uri.encode(clean)}?subject=${Uri.encode(subject)}")
            val intent = Intent(Intent.ACTION_SENDTO, mailto).apply {
                addFlags(Intent.FLAG_ACTIVITY_NEW_TASK)
            }
            context.startActivity(intent)
            true
        } catch (_: Exception) {
            false
        }
    }

    fun formatCatalogInquiryDraft(item: CatalogItem): String {
        val priceSuffix = item.priceLabel.takeIf { it.isNotBlank() }?.let { " ($it)" }.orEmpty()
        return "Hi! I'm interested in \"${item.title}\"$priceSuffix. Is it currently available?"
    }

    fun exportPersonalDataJson(
        context: Context,
        jsonContent: String,
        alias: String
    ): Boolean {
        return try {
            val dir = File(context.cacheDir, "data_exports").apply { mkdirs() }
            val safeAlias = alias.replace(Regex("[^a-zA-Z0-9_-]"), "").ifBlank { "member" }
            val file = File(dir, "haven_export_${safeAlias}.json")
            file.writeText(jsonContent, Charsets.UTF_8)
            val uri = FileProvider.getUriForFile(context, "${context.packageName}.fileprovider", file)

            val sendIntent = Intent(Intent.ACTION_SEND).apply {
                type = "application/json"
                putExtra(Intent.EXTRA_STREAM, uri)
                putExtra(Intent.EXTRA_SUBJECT, "haven personal data archive (@$safeAlias)")
                addFlags(Intent.FLAG_GRANT_READ_URI_PERMISSION)
            }
            val chooser = Intent.createChooser(sendIntent, "Export my haven data")
            chooser.addFlags(Intent.FLAG_ACTIVITY_NEW_TASK)
            context.startActivity(chooser)
            true
        } catch (_: Exception) {
            false
        }
    }

    private fun writeTempShareImage(context: Context, base64: String, postId: String) =
        try {
            val bitmap = ImageUtils.decodeBase64ToBitmap(base64)
            if (bitmap == null) {
                null
            } else {
                val dir = File(context.cacheDir, "shared_images").apply { mkdirs() }
                val safeId = postId.replace(Regex("[^a-zA-Z0-9_-]"), "").ifBlank { "moment" }
                val file = File(dir, "haven_share_${safeId}.jpg")
                FileOutputStream(file).use { out ->
                    bitmap.compress(Bitmap.CompressFormat.JPEG, 90, out)
                }
                bitmap.recycle()
                FileProvider.getUriForFile(context, "${context.packageName}.fileprovider", file)
            }
        } catch (_: Exception) {
            null
        }
}
