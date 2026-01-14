INSERT INTO tb_plan (
    id,
    description,
    monthly_price,
    status
)
VALUES
    (
        '11111111-1111-1111-1111-111111111111',
        'BASICO',
        19.90,
        'ACTIVE'
    ),
    (
        '22222222-2222-2222-2222-222222222222',
        'PREMIUM',
        39.90,
        'ACTIVE'
    ),
    (
        '33333333-3333-3333-3333-333333333333',
        'FAMILIA',
        59.90,
        'ACTIVE'
    )
ON CONFLICT (id) DO NOTHING;
