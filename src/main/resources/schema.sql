-- Users table. The original table was named "user", but USER is a
-- reserved word in H2 2.x, so the unquoted name fails on the current H2.
-- The table is renamed to "users"; the columns keep the original names.
CREATE TABLE IF NOT EXISTS users (
	id INT NOT NULL PRIMARY KEY,
	name VARCHAR(50),
	email VARCHAR(50)
);
