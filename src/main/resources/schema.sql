CREATE TABLE IF NOT EXISTS users (
    users_id SERIAL PRIMARY KEY,
    first_name VARCHAR(100) NOT NULL,
    last_name VARCHAR(100) NOT NULL,
    EMAIL VARCHAR(255) UNIQUE NOT NULL
);

CREATE TABLE IF NOT EXISTS tasks (
    tasks_id SERIAL PRIMARY KEY,
    title VARCHAR(100) NOT NULL,
    description TEXT NOT NULL,
    status VARCHAR(25) DEFAULT 'pendiente' CHECK (status IN('pendiente', 'en progreso', 'terminado')),
    priority VARCHAR(20) NOT NULL CHECK (priority IN ('baja', 'media', 'alta')),
    created_at TIMESTAMP DEFAULT CURRENT_TIMESTAMP NOT NULL,
    completed_at DATE,
    due_date DATE,
    users_id BIGINT NOT NULL,
    CONSTRAINT fk_tasks_users
        FOREIGN KEY (users_id)
        REFERENCES users (users_id)
        ON DELETE RESTRICT
);