package client.view.util;

import javax.sound.sampled.*;
import java.io.File;
import java.io.InputStream;
import java.net.URL;
import java.net.URI;

/**
 * Class quản lý nhạc nền cho game
 */
public class MusicPlayer {
    private Clip backgroundMusic;
    private boolean isPlaying = false;
    private float volume = 0.5f; // Volume mặc định 50%
    
    /**
     * Phát nhạc nền từ resource
     * Nếu không tìm thấy file nhạc, sẽ bỏ qua (không báo lỗi)
     */
    public void playBackgroundMusic() {
        if (isPlaying) return;
        
        try {
            // Load file nhạc từ đường dẫn tuyệt đối
//            String musicPath = "C:\\Users\\DELL\\Downloads\\ltm\\src\\Outtro.wav";
            String musicPath= "";
            File musicFile = new File(musicPath);
            
            if (musicFile.exists() && musicFile.isFile()) {
                AudioInputStream audioInputStream = AudioSystem.getAudioInputStream(musicFile);
                backgroundMusic = AudioSystem.getClip();
                backgroundMusic.open(audioInputStream);
                
                // Set volume
                if (backgroundMusic.isControlSupported(FloatControl.Type.MASTER_GAIN)) {
                    FloatControl gainControl = (FloatControl) backgroundMusic.getControl(FloatControl.Type.MASTER_GAIN);
                    float range = gainControl.getMaximum() - gainControl.getMinimum();
                    float gain = (range * volume) + gainControl.getMinimum();
                    gainControl.setValue(gain);
                }
                
                backgroundMusic.loop(Clip.LOOP_CONTINUOUSLY);
                isPlaying = true;
                System.out.println("Đã phát nhạc nền: " + musicPath);
            } else {
                // Không có file nhạc - bỏ qua (không báo lỗi)
                System.out.println("Không tìm thấy file nhạc nền tại: " + musicPath + ", tiếp tục không có nhạc");
            }
        } catch (Exception e) {
            // Lỗi khi load nhạc - bỏ qua (không báo lỗi)
            System.out.println("Không thể phát nhạc nền: " + e.getMessage() + " (tiếp tục không có nhạc)");
        }
    }
    
    /**
     * Dừng nhạc nền
     */
    public void stopBackgroundMusic() {
        if (backgroundMusic != null && isPlaying) {
            backgroundMusic.stop();
            backgroundMusic.close();
            isPlaying = false;
        }
    }
    
    /**
     * Đặt volume (0.0 - 1.0)
     */
    public void setVolume(float volume) {
        this.volume = Math.max(0.0f, Math.min(1.0f, volume));
        if (backgroundMusic != null && backgroundMusic.isControlSupported(FloatControl.Type.MASTER_GAIN)) {
            FloatControl gainControl = (FloatControl) backgroundMusic.getControl(FloatControl.Type.MASTER_GAIN);
            float range = gainControl.getMaximum() - gainControl.getMinimum();
            float gain = (range * this.volume) + gainControl.getMinimum();
            gainControl.setValue(gain);
        }
    }
    
    /**
     * Kiểm tra xem nhạc có đang phát không
     */
    public boolean isPlaying() {
        return isPlaying;
    }
}

