# Jernigan Labs preview site

One-page site for Jernigan Labs with a contact form. Spring Boot 4.2 + Kotlin 2.4, Thymeleaf templates, Postgres on Railway.

## Run it locally

Needs JDK 21. Locally the app uses an in-memory H2 database, so messages vanish on restart.

```bash
./gradlew bootRun          # http://localhost:8080
./gradlew test             # controller, form, rate limit, and email tests
```

## Where things live

| Path | What it is |
| --- | --- |
| `src/main/resources/templates/index.html` | The page. Copy edits go here. |
| `src/main/resources/templates/fragments.html` | `<head>`, header, footer shared by every page |
| `src/main/resources/templates/privacy.html` | Draft privacy page (replace before launch) |
| `src/main/resources/static/css/site.css` | All styles; colors are CSS variables at the top |
| `src/main/resources/static/js/site.js` | Demo-card tabs (optional; the page works without it) |
| `src/main/kotlin/.../SiteController.kt` | `GET /`, `GET /privacy`, `POST /contact` |
| `src/main/kotlin/.../ContactService.kt` | Saves the message, then asks `ContactNotifier` to email |
| `src/main/resources/db/migration/` | Flyway SQL migrations |

## How the contact form behaves

- Validates on the server and re-shows the form with field errors (HTTP 400).
- Saves to the database first, then emails a notification. A failed email never loses a message.
- On success it redirects back to `/#contact` with a thank-you (post/redirect/get, so refresh doesn't resubmit).
- A hidden `website` field catches bots: filled in means a fake thank-you and nothing saved.
- Each IP gets 5 submissions per rolling hour (`CONTACT_MAX_PER_HOUR`); the counter is in memory.

## Deploy on Railway

1. New project → Deploy from GitHub repo → this repo. Railway builds the `Dockerfile` in the repo root
   (JDK 21 build stage, slim JRE run stage), so no build or start command needs to be set by hand.
2. Add a **PostgreSQL** database to the project.
3. On the web service, set these variables:

   | Variable | Value |
   | --- | --- |
   | `SPRING_PROFILES_ACTIVE` | `prod` |
   | `PGHOST` | `${{Postgres.PGHOST}}` |
   | `PGPORT` | `${{Postgres.PGPORT}}` |
   | `PGDATABASE` | `${{Postgres.PGDATABASE}}` |
   | `PGUSER` | `${{Postgres.PGUSER}}` |
   | `PGPASSWORD` | `${{Postgres.PGPASSWORD}}` |
   | `CONTACT_NOTIFY_TO` | the business Gmail |
   | `CONTACT_FROM` | `Jernigan Labs <site@jerniganlabs.com>` |
   | `RESEND_API_KEY` | from resend.com |

   Railway can also reach Postgres over its private network; the `PG*` references above handle that.
4. Flyway creates the table on first start.
5. Settings → Networking → add custom domain `jerniganlabs.com` and create the DNS record Railway shows in Cloudflare.

### Why Resend instead of Gmail SMTP

Railway only allows outbound SMTP on the Pro plan and above, so notifications go through Resend's HTTPS API instead
([Railway docs](https://docs.railway.com/networking/outbound-networking)). In Resend, verify `jerniganlabs.com` by adding
the DNS records it gives you in Cloudflare, then create an API key. Until `RESEND_API_KEY`, `CONTACT_FROM`, and
`CONTACT_NOTIFY_TO` are all set, the form still saves messages and just logs that email is off.

To read saved messages before there's an admin page, use Railway's database **Data** tab or:

```sql
select created_at, name, email, school, role, interests, message from contact_submission order by created_at desc;
```

## Before launch

- Fill in `[PRICE]` and the `[30]`-day deletion window in `index.html` and `privacy.html`.
- Replace the photo placeholder and the draft privacy page.
- Don't go live until the SCC Certificate of Organization arrives (the footer says "LLC").
