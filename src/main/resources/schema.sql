CREATE TABLE mission_items (
    id BIGINT GENERATED ALWAYS AS IDENTITY PRIMARY KEY,
    task VARCHAR(255) NOT NULL CHECK (TRIM(task) <> ''),
    input_date DATE NOT NULL,
    due_date DATE NOT NULL,
    status VARCHAR(20) CHECK (status = 'COMPLETE'),
    category VARCHAR(20) NOT NULL CHECK (category IN ('TASK', 'FLIGHT', 'CURRENCY'))
);
