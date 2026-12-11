// Contact-form rules, kept free of Worker APIs so they can be unit tested with `node --test`.

export const ROLES = {
  teacher: "Teacher",
  administrator: "Administrator",
  "tech-coordinator": "Tech coordinator",
  other: "Other",
};

export const INTERESTS = {
  clubs: "Club Day Scheduler",
  tutoring: "Tutoring Scheduler",
  pilot: "A free pilot",
  custom: "A custom build",
  curriculum: "CS curriculum",
};

const EMAIL_RE = /^[^\s@]+@[^\s@]+\.[^\s@]+$/;

/** Turns FormData (or anything with get/getAll) into a plain, trimmed object. */
export function readForm(data) {
  const text = (k) => String(data.get(k) ?? "").trim();
  return {
    name: text("name"),
    email: text("email"),
    school: text("school"),
    role: text("role"),
    interests: [...new Set(data.getAll("interests").map(String))].filter((i) => i in INTERESTS),
    message: text("message"),
    website: text("website"),
  };
}

/** Returns a map of field -> error message. Empty means valid. */
export function validate(form) {
  const errors = {};
  if (!form.name) errors.name = "Please add your name.";
  else if (form.name.length > 120) errors.name = "Please keep your name under 120 characters.";

  if (!form.email) errors.email = "Please add your work email.";
  else if (form.email.length > 254 || !EMAIL_RE.test(form.email)) errors.email = "That email doesn't look quite right.";

  if (!form.school) errors.school = "Please add your school or district.";
  else if (form.school.length > 200) errors.school = "Please keep this under 200 characters.";

  if (form.role && !(form.role in ROLES)) errors.role = "Please pick a role from the list.";
  if (form.message.length > 4000) errors.message = "Please keep your message under 4,000 characters.";
  return errors;
}

/** True when the hidden honeypot field was filled in, which people can't see. */
export function isBot(form) {
  return form.website !== "";
}

/** Plain-text notification email. */
export function notificationText(form) {
  return [
    `Name: ${form.name}`,
    `Email: ${form.email}`,
    `School: ${form.school}`,
    `Role: ${ROLES[form.role] ?? "-"}`,
    `Interested in: ${form.interests.map((i) => INTERESTS[i]).join(", ") || "-"}`,
    "",
    form.message || "(no message)",
    "",
    `Reply to: ${form.email}`,
  ].join("\n");
}
