CREATE INDEX idx_subscription_status_expiration
    ON tb_subscription (status, expiration_date);
