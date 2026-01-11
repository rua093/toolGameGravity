package nat.myc.logic;

import android.util.Log;
import androidx.test.uiautomator.UiDevice;
import nat.myc.config.AppConfig;
import nat.myc.utils.Utils;

public class SessionBreaker {
    // Biến lưu thời điểm nghỉ tiếp theo
    private long nextCutoffAt;

    public SessionBreaker() {
        // Khởi tạo thời điểm nghỉ lần đầu
        scheduleNextBreak();
    }

    private void scheduleNextBreak() {
        this.nextCutoffAt = Utils.nowMs() + Utils.randBetween(AppConfig.ACTIVE_MIN_MS, AppConfig.ACTIVE_MAX_MS);
    }

    // Chỉ về Home và đợi. KHÔNG force-stop, KHÔNG tự mở lại app.
    public void maybeTakeBreak(UiDevice d) throws Exception {
        long now = Utils.nowMs();
        if (now < nextCutoffAt) return;

        long breakMs = Utils.randBetween(AppConfig.BREAK_MIN_MS, AppConfig.BREAK_MAX_MS);
        Log.i(AppConfig.TAG, "⏸ Nghỉ " + (breakMs/1000) + "s (Home)…");

        try {
            d.pressHome();
        } catch (Throwable t) {
            Log.w(AppConfig.TAG, "Home fail: " + t);
        }

        Utils.sleep(breakMs);

        // lên lịch ca tiếp theo
        scheduleNextBreak();

        // Ném Exception để báo hiệu cho ToolPlayGame biết là vừa nghỉ xong (theo logic cũ của bạn)
        throw new Exception("Nghỉ ngơi xong");
    }
}