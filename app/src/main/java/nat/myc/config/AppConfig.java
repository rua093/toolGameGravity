package nat.myc.config;

public class AppConfig {
    // === Cấu hình App & Game ===
    public static final String TAG = "KTESTK_K";

    // Tên gói ứng dụng chính (App kiếm tiền)
    public static final String PKG_MAIN = "com.gravityfortune.gravfortn";
    public static final String ACT_MAIN = "com.unity3d.player.UnityPlayerActivity";
    // Tên gói Game mini
//    public static final String PKG_GAME = "com.skyoutlet.F2PKnifeUp";

    // === Cấu hình Server API ===
    public static final String SERVER_BASE_URL = "http://160.25.81.154:9000";
    public static final String URL_REPORT      = SERVER_BASE_URL + "/api/v1/report";
    public static final String URL_UPLOAD      = SERVER_BASE_URL + "/api/v1/images/";
    public static final String URL_DEBUG       = SERVER_BASE_URL + "/api/v1/debug-status";
    // Helper để tạo URL động
    public static String getAdConfigUrl(String pkg) {
        return SERVER_BASE_URL + "/api/v1/game-button-configs/by-package/" + pkg;
    }
    public static String getAdTextUrl(String pkg) {
        return SERVER_BASE_URL + "/api/v1/game-close-texts/by-package/" + pkg;
    }

    // === Cấu hình Thời gian (Timeouts & Delays) ===
    public static final long LAUNCH_TIMEOUT = 25_000; // 25s
    public static final long FIND_TIMEOUT   = 20_000; // 20s

    // Thời gian hoạt động và nghỉ ngơi
    public static final long ACTIVE_MIN_MS = 35 * 60_000;  // 35 phút
    public static final long ACTIVE_MAX_MS = 50 * 60_000;  // 50 phút
    public static final long BREAK_MIN_MS  =  5 * 60_000;  // 8 phút
    public static final long BREAK_MAX_MS  =  15 * 60_000; // 13 phút
}