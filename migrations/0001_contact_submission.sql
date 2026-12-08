CREATE TABLE IF NOT EXISTS contact_submission (
  id         INTEGER PRIMARY KEY AUTOINCREMENT,
  name       TEXT NOT NULL,
  email      TEXT NOT NULL,
  school     TEXT NOT NULL,
  role       TEXT,
  interests  TEXT,
  message    TEXT,
  created_at TEXT NOT NULL DEFAULT (datetime('now'))
);
