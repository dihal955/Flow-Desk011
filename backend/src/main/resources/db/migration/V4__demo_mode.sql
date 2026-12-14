ALTER TABLE users   ADD COLUMN is_demo    BOOLEAN     NOT NULL DEFAULT FALSE;
ALTER TABLE users   ADD COLUMN created_at TIMESTAMPTZ NOT NULL DEFAULT NOW();

CREATE INDEX idx_users_demo ON users (is_demo, created_at);

ALTER TABLE projects ADD COLUMN created_by_id BIGINT REFERENCES users(id);
CREATE INDEX idx_projects_created_by ON projects (created_by_id);