ALTER TABLE todos
ADD COLUMN is_deleted BOOLEAN NOT NULL DEFAULT FALSE;

CREATE INDEX idx_todos_user_deleted
ON todos(user_id, is_deleted);
