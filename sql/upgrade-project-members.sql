-- Older Group C versions mapped the same table as both an entity and a
-- collection of member IDs. Keep the existing rows and relax only the
-- unused collection's required join column. Safe to rerun.
DO $$
BEGIN
    IF EXISTS (
        SELECT 1
        FROM information_schema.columns
        WHERE table_schema = current_schema()
          AND table_name = 'project_members'
          AND column_name = 'project_project_id'
          AND is_nullable = 'NO'
    ) THEN
        ALTER TABLE project_members ALTER COLUMN project_project_id DROP NOT NULL;
    END IF;
END
$$;
