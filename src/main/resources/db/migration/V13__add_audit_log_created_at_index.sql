CREATE INDEX idx_merchant_created_at
  ON audit_log (merchant_id, created_at, id);
