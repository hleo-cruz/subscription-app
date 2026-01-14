CREATE TABLE tb_subscription (
                                 id UUID PRIMARY KEY,
                                 user_id UUID NOT NULL,
                                 plan_id UUID NOT NULL,
                                 status VARCHAR(20) NOT NULL,
                                 start_date DATE NOT NULL,
                                 expiration_date DATE NOT NULL,
                                 retry_count INTEGER NOT NULL DEFAULT 0,
                                 created_at TIMESTAMP NOT NULL DEFAULT NOW(),
                                 updated_at TIMESTAMP,

                                 CONSTRAINT fk_subscription_user
                                     FOREIGN KEY (user_id) REFERENCES tb_user(id),

                                 CONSTRAINT fk_subscription_plan
                                     FOREIGN KEY (plan_id) REFERENCES tb_plan(id)
);
