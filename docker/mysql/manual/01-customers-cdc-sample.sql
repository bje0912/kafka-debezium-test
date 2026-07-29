USE testdb;

-- CDC 확인을 위한 샘플 데이터를 customer 테이블에 적재
DELETE FROM customers
WHERE email IN ('cdc.alice@example.com', 'cdc.bob@example.com');

INSERT INTO customers (name, email, status)
VALUES
  ('Alice CDC', 'cdc.alice@example.com', 'ACTIVE'),
  ('Bob CDC', 'cdc.bob@example.com', 'ACTIVE');

UPDATE customers
SET name = 'Alice CDC Updated',
    status = 'INACTIVE'
WHERE email = 'cdc.alice@example.com';

DELETE FROM customers
WHERE email = 'cdc.bob@example.com';

SELECT id, name, email, status, created_at, updated_at
FROM customers
WHERE email IN ('cdc.alice@example.com', 'cdc.bob@example.com')
ORDER BY email;