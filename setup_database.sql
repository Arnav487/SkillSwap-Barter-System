-- SkillSwap Barter System Database Setup Script
CREATE DATABASE IF NOT EXISTS skillswapdb;
USE skillswapdb;

CREATE TABLE IF NOT EXISTS users (
    id INT PRIMARY KEY AUTO_INCREMENT,
    public_id VARCHAR(36) NOT NULL UNIQUE,
    name VARCHAR(100) NOT NULL,
    email VARCHAR(100) UNIQUE NOT NULL,
    skill_offered VARCHAR(100) NOT NULL,
    skill_needed VARCHAR(100) NOT NULL,
    password VARCHAR(100) NOT NULL,
    availability VARCHAR(100),
    exchange_method VARCHAR(100)
);

-- Optional: Seed initial barter peers for instant matching
INSERT INTO users (public_id, name, email, skill_offered, skill_needed, password, availability, exchange_method)
VALUES
('7dff5b6e-7a50-4d4d-91d9-9aa54446b0e1', 'Sophia Chen', 'sophia@example.com', 'UI/UX & Figma', 'Python & Backend', 'pass123', 'Flexible / Weekdays', 'Online / Virtual'),
('ad42d5d2-7dca-49b7-8eb9-b0cfe71fd974', 'Marcus Vance', 'marcus@example.com', 'Python & Django', 'UI/UX & Figma', 'pass123', 'Weekends', 'Online / Virtual'),
('89e3e6ca-df23-4546-9d9d-260a455a7ce7', 'Elena Gomez', 'elena@example.com', 'Spanish Fluency', 'Acoustic Guitar', 'pass123', 'Evenings', 'In-Person'),
('5f0a22f8-60e1-4d92-bd21-4a1c50f474f5', 'Devon Park', 'devon@example.com', 'Acoustic Guitar', 'Spanish Fluency', 'pass123', 'Weekends', 'In-Person'),
('6a32609e-79fa-4943-9134-5f6551703a30', 'Aria Patel', 'aria@example.com', 'Machine Learning', 'Web Development', 'pass123', 'Flexible', 'Online / Virtual'),
('3434ae59-8982-48e7-85da-e56f7bca5bd0', 'Liam Wilson', 'liam@example.com', 'Digital Marketing', 'Video Editing', 'pass123', 'Weekdays', 'Hybrid')
ON DUPLICATE KEY UPDATE name=VALUES(name);
