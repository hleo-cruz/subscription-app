CREATE TABLE tb_user (
                         id UUID PRIMARY KEY,
                         name VARCHAR(150) NOT NULL,
                         email VARCHAR(150) NOT NULL UNIQUE,
                         document VARCHAR(50) NOT NULL UNIQUE,
                         age INTEGER,
                         created_at TIMESTAMP NOT NULL DEFAULT NOW()
);
