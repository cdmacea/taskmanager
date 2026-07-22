CREATE DATABASE taskmanager;

DO
$$
BEGIN
   IF NOT EXISTS (SELECT FROM pg_roles WHERE rolname = 'taskmanager_app') THEN
      CREATE USER taskmanager_app WITH PASSWORD 'taskmanager_dev_pw';
   ELSE
      ALTER USER taskmanager_app WITH PASSWORD 'taskmanager_dev_pw';
   END IF;
END
$$;

GRANT ALL PRIVILEGES ON DATABASE taskmanager TO taskmanager_app;
