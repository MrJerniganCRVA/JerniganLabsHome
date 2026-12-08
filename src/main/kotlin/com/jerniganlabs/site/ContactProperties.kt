package com.jerniganlabs.site

import org.springframework.boot.context.properties.ConfigurationProperties

/**
 * Settings for the contact form, bound from `jl.contact.*` (see application.yml).
 *
 * @property notifyTo where new-message notifications go; blank turns email off.
 * @property from the From address on notifications. Must be on a domain verified in Resend.
 * @property resendApiKey Resend API key; blank turns email off. Railway blocks SMTP below the Pro plan, so email goes over HTTPS.
 * @property resendBaseUrl Resend API base URL (overridable for tests).
 * @property maxPerHour submissions allowed per client IP per rolling hour.
 */
@ConfigurationProperties("jl.contact")
data class ContactProperties(
    val notifyTo: String = "",
    val from: String = "",
    val resendApiKey: String = "",
    val resendBaseUrl: String = "https://api.resend.com",
    val maxPerHour: Int = 5,
) {
    val emailEnabled: Boolean get() = notifyTo.isNotBlank() && from.isNotBlank() && resendApiKey.isNotBlank()
}
