package com.jerniganlabs.site

import org.slf4j.LoggerFactory
import org.springframework.http.MediaType
import org.springframework.stereotype.Component
import org.springframework.web.client.RestClient

/** Emails a notification for each new contact message through Resend's HTTPS API. */
@Component
class ContactNotifier(
    builder: RestClient.Builder,
    private val properties: ContactProperties,
) {
    private val log = LoggerFactory.getLogger(javaClass)
    private val client = builder.baseUrl(properties.resendBaseUrl).build()

    /** Returns true if an email went out. Never throws: the message is already saved. */
    fun notify(submission: ContactSubmission): Boolean {
        if (!properties.emailEnabled) {
            log.info("Saved contact submission {} (email notification not configured)", submission.id)
            return false
        }
        return try {
            client.post()
                .uri("/emails")
                .header("Authorization", "Bearer ${properties.resendApiKey}")
                .contentType(MediaType.APPLICATION_JSON)
                .body(
                    mapOf(
                        "from" to properties.from,
                        "to" to listOf(properties.notifyTo),
                        "reply_to" to submission.email,
                        "subject" to "New Jernigan Labs message from ${submission.name} (${submission.school})",
                        "text" to body(submission),
                    ),
                )
                .retrieve()
                .toBodilessEntity()
            true
        } catch (e: Exception) {
            log.warn("Saved contact submission {} but the notification email failed: {}", submission.id, e.message)
            false
        }
    }

    private fun body(s: ContactSubmission) = buildString {
        appendLine("Name: ${s.name}")
        appendLine("Email: ${s.email}")
        appendLine("School: ${s.school}")
        appendLine("Role: ${s.role?.let { ContactForm.ROLES[it] } ?: "-"}")
        appendLine("Interested in: ${s.interests?.split(",")?.joinToString { ContactForm.INTERESTS[it] ?: it } ?: "-"}")
        appendLine()
        appendLine(s.message ?: "(no message)")
    }
}
