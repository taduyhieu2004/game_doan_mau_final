-- Script sửa encoding cho database và các cột đã tồn tại
-- Chạy script này để sửa lỗi encoding cho các cột đã tạo

USE game_doan_mau;

-- Sửa charset cho database (nếu chưa có)
ALTER DATABASE game_doan_mau CHARACTER SET utf8mb4 COLLATE utf8mb4_unicode_ci;

-- Sửa charset cho các cột VARCHAR đã tồn tại trong bảng rounds
ALTER TABLE rounds 
MODIFY COLUMN ans_player1 VARCHAR(100) CHARACTER SET utf8mb4 COLLATE utf8mb4_unicode_ci,
MODIFY COLUMN ans_player2 VARCHAR(100) CHARACTER SET utf8mb4 COLLATE utf8mb4_unicode_ci,
MODIFY COLUMN ans_correct VARCHAR(100) CHARACTER SET utf8mb4 COLLATE utf8mb4_unicode_ci;

-- Kiểm tra kết quả
SELECT COLUMN_NAME, CHARACTER_SET_NAME, COLLATION_NAME 
FROM INFORMATION_SCHEMA.COLUMNS 
WHERE TABLE_SCHEMA = 'game_doan_mau' 
AND TABLE_NAME = 'rounds'
AND COLUMN_NAME IN ('ans_player1', 'ans_player2', 'ans_correct');


