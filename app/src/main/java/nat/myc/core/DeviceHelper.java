package nat.myc.core;

import android.os.SystemClock;
import android.util.Log;
import androidx.annotation.NonNull;
import androidx.test.uiautomator.By;
import androidx.test.uiautomator.UiDevice;
import androidx.test.uiautomator.Until;

import java.io.File;
import nat.myc.config.AppConfig;
import nat.myc.utils.Utils;

public class DeviceHelper {
    private final UiDevice device;

    public DeviceHelper(UiDevice device) {
        this.device = device;
    }

    /** Chờ package foreground (heuristic đủ dùng cho Unity). */
    public boolean waitForPackage(String pkg, long timeoutMs) {
        long end = SystemClock.uptimeMillis() + timeoutMs;
        int poll = 0;
        while (SystemClock.uptimeMillis() < end) {
            boolean onPkg = device.hasObject(By.pkg(pkg).depth(0));
            Log.d(AppConfig.TAG, "Đợi package '" + pkg + "' foreground... poll=" + (poll++) + " -> " + onPkg);
            if (onPkg) return true;
            Utils.sleep(350);
        }
        return false;
    }

    /** Kiểm tra GameView có hiển thị không (Wait ngắn) */
    public boolean isGameViewVisible() {
        final long TIMEOUT_MS = 1500; // 3 giây, bạn chỉnh theo nhu cầu
        try {
            return device.wait(Until.hasObject(By.desc("Game view")), TIMEOUT_MS);
        } catch (Exception e) {
            return false;
        }
    }

    /** Chờ GameView xuất hiện (Wait dài tùy chỉnh) */
    public boolean waitForGameView(long timeoutMs) {
        return device.wait(Until.hasObject(By.desc("Game view")), timeoutMs);
    }

    /** Chụp ảnh màn hình an toàn */
    public boolean takeSafeScreenshot(@NonNull File destFile) {
        // 1. Lấy thư mục cha của file đích
        File parentDir = destFile.getParentFile();
        // 2. Kiểm tra và tạo thư mục nếu chưa tồn tại
        if (parentDir != null && !parentDir.exists()) {
            if (!parentDir.mkdirs()) {
                Log.e(AppConfig.TAG, "Không tạo được thư mục: " + parentDir.getAbsolutePath());
                return false;
            }
        }
        Log.d(AppConfig.TAG, "Đang lưu screenshot vào: " + destFile.getAbsolutePath());
        // 3. Thực hiện chụp màn hình
        boolean success = device.takeScreenshot(destFile);

        if (!success) {
            Log.e(AppConfig.TAG, "Chụp màn hình thất bại (Có thể do FLAG_SECURE của quảng cáo)");
        } else {
            Log.d(AppConfig.TAG, "Chụp màn hình thành công");
        }

        return success;
    }
}