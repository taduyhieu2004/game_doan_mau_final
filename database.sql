-- Script tạo cơ sở dữ liệu cho game Đoán Màu Online
CREATE DATABASE IF NOT EXISTS game_doan_mau CHARACTER SET utf8mb4 COLLATE utf8mb4_unicode_ci;
USE game_doan_mau;

-- Bảng users để lưu thông tin người chơi
CREATE TABLE users (
    id INT PRIMARY KEY AUTO_INCREMENT,
    username VARCHAR(50) NOT NULL UNIQUE,
    password VARCHAR(255) NOT NULL, -- Sẽ được lưu dưới dạng hash SHA-256
    ranking_score INT NOT NULL DEFAULT 0,
    total_matches INT NOT NULL DEFAULT 0,
    wins INT NOT NULL DEFAULT 0
);

-- Bảng matches để lưu thông tin trận đấu
CREATE TABLE matches (
    id INT PRIMARY KEY AUTO_INCREMENT,
    player1_id INT NOT NULL,
    player2_id INT NOT NULL,
    player1_final_score FLOAT, -- NULL cho đến khi trận đấu kết thúc
    player2_final_score FLOAT, -- NULL cho đến khi trận đấu kết thúc
    winner_id INT,             -- NULL cho đến khi có người thắng hoặc hòa
    status VARCHAR(20) NOT NULL, -- 'IN_PROGRESS', 'COMPLETED', 'ABORTED'
    start_time TIMESTAMP DEFAULT CURRENT_TIMESTAMP,
    FOREIGN KEY (player1_id) REFERENCES users(id),
    FOREIGN KEY (player2_id) REFERENCES users(id),
    FOREIGN KEY (winner_id) REFERENCES users(id)
);

-- Bảng rounds để lưu chi tiết từng vòng chơi
CREATE TABLE rounds (
    id INT PRIMARY KEY AUTO_INCREMENT,
    match_id INT NOT NULL,
    round_number INT NOT NULL,
    player1_round_score FLOAT NOT NULL, -- Điểm trong vòng (0, 0.5, 1)
    player2_round_score FLOAT NOT NULL, -- Điểm trong vòng (0, 0.5, 1)
    ans_player1 VARCHAR(100) CHARACTER SET utf8mb4 COLLATE utf8mb4_unicode_ci, -- Câu trả lời của player 1 (format: "color1,color2,color3")
    ans_player2 VARCHAR(100) CHARACTER SET utf8mb4 COLLATE utf8mb4_unicode_ci, -- Câu trả lời của player 2 (format: "color1,color2,color3")
    ans_correct VARCHAR(100) CHARACTER SET utf8mb4 COLLATE utf8mb4_unicode_ci, -- Câu trả lời đúng (format: "color1,color2,color3")
    time_ans_player1 BIGINT, -- Thời gian trả lời của player 1 (milliseconds)
    time_ans_player2 BIGINT, -- Thời gian trả lời của player 2 (milliseconds)
    FOREIGN KEY (match_id) REFERENCES matches(id) ON DELETE CASCADE
);

-- Tạo một số user mẫu để test
INSERT INTO users (username, password, ranking_score, total_matches, wins) VALUES
('admin', '5e884898da28047151d0e56f8dc6292773603d0d6aabbdd62a11ef721d1542d8', 100, 10, 7), -- password: password
('player1', '5e884898da28047151d0e56f8dc6292773603d0d6aabbdd62a11ef721d1542d8', 85, 8, 5),  -- password: password
('player2', '5e884898da28047151d0e56f8dc6292773603d0d6aabbdd62a11ef721d1542d8', 70, 6, 3);  -- password: password
