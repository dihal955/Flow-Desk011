

UPDATE users SET role = 'SUPER_ADMIN' WHERE role = 'ADMIN';
ALTER TABLE users ALTER COLUMN role SET DEFAULT 'USER';


ALTER TABLE project_members ALTER COLUMN role SET DEFAULT 'VIEWER';


ALTER TABLE tasks ADD COLUMN created_by BIGINT REFERENCES users(id);


UPDATE tasks
SET created_by = (SELECT MIN(id) FROM users)
WHERE created_by IS NULL
  AND EXISTS (SELECT 1 FROM users);

ALTER TABLE tasks ALTER COLUMN created_by SET NOT NULL;


CREATE TABLE comments (
                          id         BIGSERIAL PRIMARY KEY,
                          task_id    BIGINT NOT NULL REFERENCES tasks(id) ON DELETE CASCADE,
                          author_id  BIGINT NOT NULL REFERENCES users(id) ON DELETE CASCADE,
                          body       TEXT   NOT NULL,
                          created_at TIMESTAMP WITH TIME ZONE NOT NULL DEFAULT NOW()
);

CREATE INDEX idx_comments_task_id ON comments(task_id);


CREATE TABLE sprints (
                         id          BIGSERIAL PRIMARY KEY,
                         project_id  BIGINT NOT NULL REFERENCES projects(id) ON DELETE CASCADE,
                         name        VARCHAR(150) NOT NULL,
                         start_date  DATE,
                         end_date    DATE,
                         created_by  BIGINT NOT NULL REFERENCES users(id),
                         created_at  TIMESTAMP WITH TIME ZONE NOT NULL DEFAULT NOW()
);

CREATE INDEX idx_sprints_project_id ON sprints(project_id);