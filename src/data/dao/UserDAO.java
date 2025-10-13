package data.dao;

import shared.model.User;
import java.util.List;

/**
 * Interface định nghĩa các thao tác với bảng users
 */
public interface UserDAO {
    
    /**
     * Thêm người dùng mới
     */
    boolean createUser(User user);
    
    /**
     * Tìm người dùng theo username
     */
    User findByUsername(String username);
    
    /**
     * Tìm người dùng theo ID
     */
    User findById(int id);
    
    /**
     * Cập nhật thông tin người dùng
     */
    boolean updateUser(User user);
    
    /**
     * Cập nhật điểm xếp hạng
     */
    boolean updateRankingScore(int userId, int newScore);
    
    /**
     * Cập nhật số trận đấu và số trận thắng
     */
    boolean updateMatchStats(int userId, boolean won);
    
    /**
     * Lấy danh sách tất cả người dùng
     */
    List<User> getAllUsers();
    
    /**
     * Lấy bảng xếp hạng (sắp xếp theo điểm xếp hạng)
     */
    List<User> getLeaderboard();
    
    /**
     * Kiểm tra username đã tồn tại chưa
     */
    boolean usernameExists(String username);
    
    /**
     * Xác thực đăng nhập
     */
    User authenticate(String username, String password);
}
