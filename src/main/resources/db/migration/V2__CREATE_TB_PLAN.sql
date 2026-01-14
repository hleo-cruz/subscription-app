CREATE TABLE tb_plan (
                         id UUID PRIMARY KEY,
                         description VARCHAR(100) NOT NULL,
                         monthly_price NUMERIC(10,2) NOT NULL,
                         status VARCHAR(20) NOT NULL,
                         created_at TIMESTAMP NOT NULL DEFAULT NOW()
);
