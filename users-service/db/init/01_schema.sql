CREATE TABLE IF NOT EXISTS "User" (
  id SERIAL PRIMARY KEY,
  username VARCHAR(255) NOT NULL,
  phone VARCHAR(13) NOT NULL,
  address_living VARCHAR(255) NOT NULL,
  address_registration VARCHAR(255) NOT NULL
);

CREATE TABLE IF NOT EXISTS "Role" (
  id SERIAL PRIMARY KEY,
  role VARCHAR(100) NOT NULL,
  user_id INT NOT NULL REFERENCES "User"(id) ON DELETE CASCADE
);

CREATE INDEX IF NOT EXISTS idx_role_user_id ON "Role"(user_id);
CREATE INDEX IF NOT EXISTS idx_user_username ON "User"(username);
