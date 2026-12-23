# Jernigan Labs preview site

A one-page site with a contact form. Plain HTML and CSS in `public/`, plus one small Cloudflare Worker
(`src/worker.js`) that handles the contact form. No server, no build step, no database to babysit.

## Run it locally

Needs Node 20+.

```bash
npm install
npx wrangler d1 migrations apply jerniganlabs-site --local   # once, creates the local table
npm run dev      # http://localhost:8787 (emails are simulated locally)
```

For local email testing, put `CONTACT_TO=you@example.com` in a `.dev.vars` file (it's gitignored).

```bash
npm test         # form validation tests
```

## Where things live

| Path | What it is |
| --- | --- |
| `public/index.html` | The page. Copy edits go here. |
| `public/privacy.html` | Privacy policy (update the date at the top whenever it changes) |
| `public/404.html` | Not-found page |
| `public/css/site.css` | All styles; colors are CSS variables at the top |
| `public/og-image.png` | Link preview image (1200x630) for texts, LinkedIn, etc. Swap in your own at the same size. |
| `public/apple-touch-icon.png` | Home-screen icon for iPhones (180x180) |
| `public/robots.txt` | Lets search engines crawl the site |
| `public/js/site.js` | Demo-card tabs and in-place form submit (the page works without it) |
| `src/worker.js` | `POST /api/contact`: validate, save to D1, email you |
| `src/contact.js` | Form rules (validation, honeypot, email text) |
| `wrangler.jsonc` | Cloudflare config: assets, email, rate limit, database |
| `migrations/` | D1 table definitions |

## How the contact form behaves

- Validates on the server; with JavaScript on, errors show next to each field, and without it the form still works.
- Saves the message to D1, then emails it to `CONTACT_TO`. Either one succeeding counts; every submission is also
  written to Workers Logs.
- A hidden `website` field catches bots: filled in means a fake thank-you and nothing saved.
- Each IP gets 5 submissions per minute.

## Deploy on Cloudflare (one-time setup, about 30 minutes)

All of this is in the Cloudflare dashboard for the account that holds jerniganlabs.com.

1. **Database.** Storage & Databases → D1 → Create database named `jerniganlabs-site`. Copy its ID into
   `database_id` in `wrangler.jsonc` and commit. The ID is safe in a public repo: it only identifies the
   database, and nothing can read or write it without your Cloudflare login or an API token. Then open the database's Console tab and paste in
   `migrations/0001_contact_submission.sql`, or run `npm run db:migrate` from your machine.
2. **Email.** jerniganlabs.com → Email → Email Routing: add your business Gmail under Destination addresses
   and click the verification link Cloudflare sends. Then onboard jerniganlabs.com for Email Sending.
   Then, after step 3 creates the Worker: the Worker → Settings → Variables and Secrets → Add →
   type **Secret**, name `CONTACT_TO`, value = that Gmail address. It's a secret so the address
   never lands in this public repo, and deploys don't overwrite it.
3. **Worker.** Workers & Pages → Create → Import a repository → pick this repo. Build command: leave empty.
   Deploy command: `npx wrangler deploy`. Every push to `main` redeploys.
4. **Domain.** The Worker → Settings → Domains & Routes → Add custom domain `jerniganlabs.com`
   (and `www.jerniganlabs.com` if you want it).
5. Submit the form once on the live site and check that the email arrives.

Read saved messages in the D1 database's Console tab:

```sql
SELECT created_at, name, email, school, role, interests, message FROM contact_submission ORDER BY id DESC;
```

## Before launch

- Replace the photo placeholder.
- Have the privacy page reviewed, and keep it in step with the scheduling tools if what they store changes.
- Link previews and the canonical links point at https://jerniganlabs.com, so they only work once that domain serves the site.
- Don't go live until the SCC Certificate of Organization arrives (the footer says "LLC").
