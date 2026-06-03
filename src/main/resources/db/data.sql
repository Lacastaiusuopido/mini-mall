USE mini_mall;

INSERT INTO product (id, name, price, stock, status, created_at, updated_at)
VALUES
    (1, '迷你商城帆布包', 19.90, 100, 1, NOW(), NOW()),
    (2, '无线蓝牙耳机', 29.90, 80, 1, NOW(), NOW()),
    (3, '桌面机械键盘', 39.90, 60, 1, NOW(), NOW())
ON DUPLICATE KEY UPDATE
    name = VALUES(name),
    price = VALUES(price),
    stock = VALUES(stock),
    status = VALUES(status),
    updated_at = NOW();
