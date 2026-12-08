package com.jerniganlabs.site

import org.hamcrest.Matchers.containsString
import org.hamcrest.Matchers.not
import org.junit.jupiter.api.BeforeEach
import org.junit.jupiter.api.Test
import org.springframework.beans.factory.annotation.Autowired
import org.springframework.boot.test.context.SpringBootTest
import org.springframework.boot.webmvc.test.autoconfigure.AutoConfigureMockMvc
import org.springframework.test.web.servlet.MockMvc
import org.springframework.test.web.servlet.get
import org.springframework.test.web.servlet.post
import kotlin.test.assertEquals

@SpringBootTest(properties = ["jl.contact.max-per-hour=3"])
@AutoConfigureMockMvc
class SiteControllerTest {
    @Autowired lateinit var mvc: MockMvc
    @Autowired lateinit var repository: ContactSubmissionRepository

    @BeforeEach
    fun clear() = repository.deleteAll()

    private fun postContact(ip: String, vararg fields: Pair<String, String>) =
        mvc.post("/contact") {
            with { it.remoteAddr = ip; it }
            fields.forEach { (k, v) -> param(k, v) }
        }

    private val valid = arrayOf(
        "name" to "Pat Example",
        "email" to "pat@example.org",
        "school" to "Example High",
        "role" to "administrator",
        "interests" to "clubs",
        "message" to "We run club days with a Google Form.",
    )

    @Test
    fun `home page renders the headline and the form`() {
        mvc.get("/").andExpect {
            status { isOk() }
            content { string(containsString("Club days and tutoring pulls, without the spreadsheet.")) }
            content { string(containsString("action=\"/contact\"")) }
        }
    }

    @Test
    fun `privacy page renders`() {
        mvc.get("/privacy").andExpect { status { isOk() } }
    }

    @Test
    fun `valid submission is saved and redirects with a thank-you`() {
        postContact("10.0.0.1", *valid).andExpect {
            status { is3xxRedirection() }
            redirectedUrl("/#contact")
            flash { attribute("sent", true) }
        }
        val saved = repository.findAll().single()
        assertEquals("Pat Example", saved.name)
        assertEquals("clubs", saved.interests)
    }

    @Test
    fun `missing required fields re-render with errors and save nothing`() {
        postContact("10.0.0.2", "name" to "", "email" to "not-an-email", "school" to "").andExpect {
            status { isBadRequest() }
            content { string(containsString("Please add your name.")) }
            content { string(containsString("That email doesn&#39;t look quite right.")) }
        }
        assertEquals(0, repository.count())
    }

    @Test
    fun `filled honeypot looks successful but saves nothing`() {
        postContact("10.0.0.3", *valid, "website" to "http://spam.example").andExpect {
            status { is3xxRedirection() }
        }
        assertEquals(0, repository.count())
    }

    @Test
    fun `too many submissions from one address are refused`() {
        repeat(3) { postContact("10.0.0.4", *valid).andExpect { status { is3xxRedirection() } } }
        postContact("10.0.0.4", *valid).andExpect {
            status { isTooManyRequests() }
            content { string(containsString("a lot of messages")) }
            content { string(not(containsString("Got it, thanks."))) }
        }
        assertEquals(3, repository.count())
    }
}
