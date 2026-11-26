-- Runs once, only when the mysql_data volume is first created.

-- One database per service
CREATE DATABASE IF NOT EXISTS payflow_auth    CHARACTER SET utf8mb4 COLLATE utf8mb4_0900_ai_ci;
CREATE DATABASE IF NOT EXISTS payflow_wallet  CHARACTER SET utf8mb4 COLLATE utf8mb4_0900_ai_ci;
CREATE DATABASE IF NOT EXISTS payflow_payment CHARACTER SET utf8mb4 COLLATE utf8mb4_0900_ai_ci;

-- Shared application user ('%' = can connect from any host, e.g. other containers)
CREATE USER IF NOT EXISTS 'payflow'@'%' IDENTIFIED BY 'payflow';

-- Privileges on these three databases only (no *.*).
-- In GRANT, "_" is a wildcard in database names, so it is escaped as "\_"
-- to match each name exactly.
GRANT ALL PRIVILEGES ON `payflow\_auth`.*    TO 'payflow'@'%';
GRANT ALL PRIVILEGES ON `payflow\_wallet`.*  TO 'payflow'@'%';
GRANT ALL PRIVILEGES ON `payflow\_payment`.* TO 'payflow'@'%';

FLUSH PRIVILEGES;