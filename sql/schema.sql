-- Life RPG - MySQL schema
-- Run: mysql -u root -p < sql/schema.sql

CREATE DATABASE IF NOT EXISTS life_rpg CHARACTER SET utf8mb4 COLLATE utf8mb4_unicode_ci;
USE life_rpg;

CREATE TABLE IF NOT EXISTS users (
    id INT AUTO_INCREMENT PRIMARY KEY,
    email VARCHAR(255) NOT NULL UNIQUE,
    password_hash VARCHAR(255) NOT NULL,
    created_at TIMESTAMP DEFAULT CURRENT_TIMESTAMP
);

CREATE TABLE IF NOT EXISTS player_data (
    user_id INT PRIMARY KEY,
    player_name VARCHAR(100) NOT NULL DEFAULT 'Player',
    xp INT NOT NULL DEFAULT 0,
    level INT NOT NULL DEFAULT 0,
    last_decay DATETIME NULL,
    last_stats_snapshot_date VARCHAR(20) NULL,
    FOREIGN KEY (user_id) REFERENCES users(id) ON DELETE CASCADE
);

CREATE TABLE IF NOT EXISTS user_stats (
    user_id INT NOT NULL,
    stat_name VARCHAR(100) NOT NULL,
    value DOUBLE NOT NULL DEFAULT 1.0,
    PRIMARY KEY (user_id, stat_name),
    FOREIGN KEY (user_id) REFERENCES users(id) ON DELETE CASCADE
);

CREATE TABLE IF NOT EXISTS habits (
    id INT AUTO_INCREMENT PRIMARY KEY,
    user_id INT NOT NULL,
    name VARCHAR(255) NOT NULL,
    is_positive TINYINT(1) NOT NULL DEFAULT 1,
    effects_json TEXT NOT NULL,
    sort_order INT NOT NULL DEFAULT 0,
    FOREIGN KEY (user_id) REFERENCES users(id) ON DELETE CASCADE
);

CREATE TABLE IF NOT EXISTS goals (
    user_id INT PRIMARY KEY,
    main_goal TEXT,
    sub_goals_json TEXT,
    FOREIGN KEY (user_id) REFERENCES users(id) ON DELETE CASCADE
);

CREATE TABLE IF NOT EXISTS creativity_children (
    id INT AUTO_INCREMENT PRIMARY KEY,
    user_id INT NOT NULL,
    name VARCHAR(100) NOT NULL,
    FOREIGN KEY (user_id) REFERENCES users(id) ON DELETE CASCADE
);

CREATE TABLE IF NOT EXISTS daily_logs (
    user_id INT NOT NULL,
    date_key VARCHAR(20) NOT NULL,
    done_json TEXT,
    bad_json TEXT,
    journal TEXT,
    PRIMARY KEY (user_id, date_key),
    FOREIGN KEY (user_id) REFERENCES users(id) ON DELETE CASCADE
);

CREATE TABLE IF NOT EXISTS journal_entries (
    user_id INT NOT NULL,
    date_key VARCHAR(20) NOT NULL,
    content TEXT,
    PRIMARY KEY (user_id, date_key),
    FOREIGN KEY (user_id) REFERENCES users(id) ON DELETE CASCADE
);

CREATE TABLE IF NOT EXISTS daily_stats_snapshots (
    id INT AUTO_INCREMENT PRIMARY KEY,
    user_id INT NOT NULL,
    date_key VARCHAR(20) NOT NULL,
    strength INT NOT NULL DEFAULT 0,
    health INT NOT NULL DEFAULT 0,
    discipline INT NOT NULL DEFAULT 0,
    focus INT NOT NULL DEFAULT 0,
    skills INT NOT NULL DEFAULT 0,
    charisma INT NOT NULL DEFAULT 0,
    calm INT NOT NULL DEFAULT 0,
    UNIQUE KEY uk_user_date (user_id, date_key),
    FOREIGN KEY (user_id) REFERENCES users(id) ON DELETE CASCADE
);
