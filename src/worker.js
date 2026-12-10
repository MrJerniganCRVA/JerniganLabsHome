// Serves the static site from ./public and handles POST /api/contact.
import { readForm, validate, isBot, notificationText } from "./contact.js";

export default {
  async fetch(request, env, ctx) {
    const url = new URL(request.url);
    if (url.pathname === "/api/contact") {
      if (request.method !== "POST") return new Response("Method not allowed", { status: 405, headers: { Allow: "POST" } });
      return handleContact(request, env);
    }
    return env.ASSETS.fetch(request);
  },
};

async function handleContact(request, env) {
  const wantsJson = (request.headers.get("Accept") || "").includes("application/json");
  const reply = (status, body, redirectTo) =>
    wantsJson
      ? Response.json(body, { status })
      : Response.redirect(new URL(redirectTo, request.url).toString(), 303);

  let form;
  try {
    form = readForm(await request.formData());
  } catch {
    return reply(400, { ok: false, error: "That form didn't come through. Please try again." }, "/?error=1#contact");
  }

  // Bots that fill the hidden field get the normal thank-you and nothing happens.
  if (isBot(form)) return reply(200, { ok: true }, "/?sent=1#contact");

  if (env.CONTACT_LIMITER) {
    const ip = request.headers.get("CF-Connecting-IP") || "unknown";
    const { success } = await env.CONTACT_LIMITER.limit({ key: ip });
    if (!success) {
      return reply(429, { ok: false, error: "That's a lot of messages at once. Please wait a minute or email jerniganlabs@gmail.com." }, "/?error=1#contact");
    }
  }

  const errors = validate(form);
  if (Object.keys(errors).length) return reply(400, { ok: false, errors }, "/?error=1#contact");

  // Save first (if a database is attached), then email. Either one is enough to not lose the message.
  let saved = false;
  if (env.DB) {
    try {
      await env.DB.prepare(
        "INSERT INTO contact_submission (name, email, school, role, interests, message) VALUES (?, ?, ?, ?, ?, ?)",
      )
        .bind(form.name, form.email, form.school, form.role || null, form.interests.join(",") || null, form.message || null)
        .run();
      saved = true;
    } catch (e) {
      console.error("Saving contact submission failed", e);
    }
  }

  let emailed = false;
  if (env.EMAIL && env.CONTACT_TO && env.CONTACT_FROM) {
    try {
      await env.EMAIL.send({
        to: env.CONTACT_TO,
        from: env.CONTACT_FROM,
        replyTo: form.email,
        subject: `New Jernigan Labs message from ${form.name} (${form.school})`,
        text: notificationText(form),
      });
      emailed = true;
    } catch (e) {
      console.error("Contact notification email failed", e);
    }
  }

  // Workers Logs keeps this line, so a message is never fully lost even if both of the above fail.
  console.log("contact_submission", JSON.stringify({ saved, emailed, ...form, website: undefined }));

  if (!saved && !emailed) {
    return reply(500, { ok: false, error: "Something went wrong sending that. Please email jerniganlabs@gmail.com." }, "/?error=1#contact");
  }
  return reply(200, { ok: true }, "/?sent=1#contact");
}
