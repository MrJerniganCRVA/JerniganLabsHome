package com.jerniganlabs.site

import jakarta.validation.constraints.Email
import jakarta.validation.constraints.NotBlank
import jakarta.validation.constraints.Pattern
import jakarta.validation.constraints.Size

/** What the contact form posts. Mutable so Spring MVC and Thymeleaf can bind it. */
class ContactForm {
    @field:NotBlank(message = "Please add your name.")
    @field:Size(max = 120, message = "Please keep your name under 120 characters.")
    var name: String = ""

    @field:NotBlank(message = "Please add your work email.")
    @field:Email(message = "That email doesn't look quite right.")
    @field:Size(max = 254, message = "That email is too long.")
    var email: String = ""

    @field:NotBlank(message = "Please add your school or district.")
    @field:Size(max = 200, message = "Please keep this under 200 characters.")
    var school: String = ""

    @field:Pattern(regexp = "^(|teacher|administrator|tech-coordinator|other)$", message = "Please pick a role from the list.")
    var role: String = ""

    var interests: MutableList<String> = mutableListOf()

    @field:Size(max = 4000, message = "Please keep your message under 4,000 characters.")
    var message: String = ""

    /** Honeypot. Hidden from people; bots tend to fill it in. */
    var website: String = ""

    companion object {
        val ROLES = linkedMapOf(
            "teacher" to "Teacher",
            "administrator" to "Administrator",
            "tech-coordinator" to "Tech coordinator",
            "other" to "Other",
        )
        val INTERESTS = linkedMapOf(
            "clubs" to "Club Day Scheduler",
            "tutoring" to "Tutoring Scheduler",
            "pilot" to "A free pilot",
            "curriculum" to "CS curriculum",
        )
    }
}
