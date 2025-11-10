-- Script migration để thêm các cột mới vào bảng rounds cho chức năng lịch sử
-- Chạy script này nếu database đã tồn tại và cần cập nhật schema

USE game_doan_mau;

-- Thêm các cột mới vào bảng rounds
ALTER TABLE rounds 
ADD COLUMN ans_player1 VARCHAR(100) AFTER player2_round_score,
ADD COLUMN ans_player2 VARCHAR(100) AFTER ans_player1,
ADD COLUMN ans_correct VARCHAR(100) AFTER ans_player2,
ADD COLUMN time_ans_player1 BIGINT AFTER ans_correct,
ADD COLUMN time_ans_player2 BIGINT AFTER time_ans_player1;

-- Kiểm tra kết quả
SELECT COLUMN_NAME, DATA_TYPE, IS_NULLABLE 
FROM INFORMATION_SCHEMA.COLUMNS 
WHERE TABLE_SCHEMA = 'game_doan_mau' 
AND TABLE_NAME = 'rounds'
ORDER BY ORDINAL_POSITION;


