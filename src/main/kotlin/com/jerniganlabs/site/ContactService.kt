package com.jerniganlabs.site

import org.springframework.stereotype.Service

@Service
class ContactService(
    private val repository: ContactSubmissionRepository,
    private val notifier: ContactNotifier,
) {
    /** Saves the message first, then tries to email a notification. A failed email never loses the message. */
    fun submit(form: ContactForm): ContactSubmission {
        val saved = repository.save(
            ContactSubmission(
                name = form.name.trim(),
                email = form.email.trim(),
                school = form.school.trim(),
                role = form.role.ifBlank { null },
                interests = form.interests.filter { it in ContactForm.INTERESTS }.distinct().joinToString(",").ifBlank { null },
                message = form.message.trim().ifBlank { null },
            ),
        )
        notifier.notify(saved)
        return saved
    }
}
