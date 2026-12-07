package com.jerniganlabs.site

import jakarta.servlet.http.HttpServletRequest
import jakarta.servlet.http.HttpServletResponse
import jakarta.validation.Valid
import org.springframework.stereotype.Controller
import org.springframework.ui.Model
import org.springframework.validation.BindingResult
import org.springframework.web.bind.annotation.GetMapping
import org.springframework.web.bind.annotation.ModelAttribute
import org.springframework.web.bind.annotation.PostMapping
import org.springframework.web.servlet.mvc.support.RedirectAttributes

@Controller
class SiteController(
    private val contactService: ContactService,
    private val rateLimiter: RateLimiter,
) {
    @ModelAttribute
    fun options(model: Model) {
        model.addAttribute("roles", ContactForm.ROLES)
        model.addAttribute("interestOptions", ContactForm.INTERESTS)
    }

    @GetMapping("/")
    fun home(model: Model): String {
        if (!model.containsAttribute("contactForm")) model.addAttribute("contactForm", ContactForm())
        return "index"
    }

    @GetMapping("/privacy")
    fun privacy(): String = "privacy"

    @PostMapping("/contact")
    fun contact(
        @Valid @ModelAttribute("contactForm") form: ContactForm,
        result: BindingResult,
        request: HttpServletRequest,
        response: HttpServletResponse,
        model: Model,
        redirect: RedirectAttributes,
    ): String {
        // Bots that fill the hidden field get the normal thank-you and nothing is saved.
        if (form.website.isNotBlank()) {
            redirect.addFlashAttribute("sent", true)
            return "redirect:/#contact"
        }
        if (!rateLimiter.tryAcquire(request.remoteAddr ?: "unknown")) {
            response.status = 429
            model.addAttribute("formError", "That's a lot of messages in one hour. Please try again later or email hello@jerniganlabs.com.")
            return "index"
        }
        if (result.hasErrors()) {
            response.status = 400
            return "index"
        }
        contactService.submit(form)
        redirect.addFlashAttribute("sent", true)
        return "redirect:/#contact"
    }
}
