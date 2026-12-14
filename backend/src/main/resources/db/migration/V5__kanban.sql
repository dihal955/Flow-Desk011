ALTER TABLE tasks ADD COLUMN position INT NOT NULL DEFAULT 0;
ALTER TABLE tasks ADD COLUMN version  BIGINT NOT NULL DEFAULT 0;

CREATE INDEX idx_tasks_board ON tasks (project_id, status, position);