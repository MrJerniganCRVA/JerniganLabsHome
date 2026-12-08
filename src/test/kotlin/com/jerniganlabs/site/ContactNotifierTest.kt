package com.jerniganlabs.site

import org.junit.jupiter.api.Test
import org.springframework.http.HttpMethod
import org.springframework.http.HttpStatus
import org.springframework.test.web.client.MockRestServiceServer
import org.springframework.test.web.client.match.MockRestRequestMatchers.header
import org.springframework.test.web.client.match.MockRestRequestMatchers.jsonPath
import org.springframework.test.web.client.match.MockRestRequestMatchers.method
import org.springframework.test.web.client.match.MockRestRequestMatchers.requestTo
import org.springframework.test.web.client.response.MockRestResponseCreators.withStatus
import org.springframework.test.web.client.response.MockRestResponseCreators.withSuccess
import org.springframework.web.client.RestClient
import kotlin.test.assertFalse
import kotlin.test.assertTrue

class ContactNotifierTest {
    private val submission = ContactSubmission(
        id = 7, name = "Pat", email = "pat@example.org", school = "Example High",
        role = "teacher", interests = "clubs,pilot", message = "Hello",
    )
    private val configured = ContactProperties(
        notifyTo = "owner@example.com", from = "Site <site@example.com>", resendApiKey = "re_test",
    )

    @Test
    fun `sends through Resend when configured`() {
        val builder = RestClient.builder()
        val server = MockRestServiceServer.bindTo(builder).build()
        server.expect(requestTo("https://api.resend.com/emails"))
            .andExpect(method(HttpMethod.POST))
            .andExpect(header("Authorization", "Bearer re_test"))
            .andExpect(jsonPath("$.to[0]").value("owner@example.com"))
            .andExpect(jsonPath("$.reply_to").value("pat@example.org"))
            .andRespond(withSuccess("{\"id\":\"abc\"}", org.springframework.http.MediaType.APPLICATION_JSON))

        assertTrue(ContactNotifier(builder, configured).notify(submission))
        server.verify()
    }

    @Test
    fun `a Resend error is swallowed`() {
        val builder = RestClient.builder()
        val server = MockRestServiceServer.bindTo(builder).build()
        server.expect(requestTo("https://api.resend.com/emails")).andRespond(withStatus(HttpStatus.UNPROCESSABLE_CONTENT))

        assertFalse(ContactNotifier(builder, configured).notify(submission))
    }

    @Test
    fun `does nothing when not configured`() {
        assertFalse(ContactNotifier(RestClient.builder(), ContactProperties()).notify(submission))
    }
}
