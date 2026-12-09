CREATE TABLE IF NOT EXISTS premium_purchases (
  token_hash TEXT PRIMARY KEY,
  product_id TEXT NOT NULL,
  package_name TEXT NOT NULL,
  purchase_state TEXT NOT NULL,
  active INTEGER NOT NULL DEFAULT 0,
  order_id TEXT,
  updated_at TEXT NOT NULL DEFAULT CURRENT_TIMESTAMP,
  voided_at TEXT
);

CREATE INDEX IF NOT EXISTS idx_premium_active
  ON premium_purchases(active);
