CREATE TABLE tb_subscription_history (
                                         id UUID PRIMARY KEY,
                                         subscription_id UUID NOT NULL,
                                         status VARCHAR(20) NOT NULL,
                                         event_date TIMESTAMP NOT NULL DEFAULT NOW(),

                                         CONSTRAINT fk_history_subscription
                                             FOREIGN KEY (subscription_id) REFERENCES tb_subscription(id)
);
