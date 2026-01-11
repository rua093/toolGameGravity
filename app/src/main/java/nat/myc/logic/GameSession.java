package nat.myc.logic;

import org.json.JSONObject;

/**
 * Class quản lý toàn bộ dữ liệu của một phiên chạy game.
 * (Thời gian, Số lượng quảng cáo, Serial máy, Dữ liệu báo cáo)
 */
public class GameSession {
    private String serial = "UNKNOWN";
    private long startTime;
    private long endTime;

    private int totalAds = 0;
    private int passedAds = 0;
    private int failedAds = 0;

    private String imageId = null;
    private final JSONObject extraData;

    public GameSession() {
        this.startTime = System.currentTimeMillis();
        this.extraData = new JSONObject();
        syncData(); // Khởi tạo dữ liệu ban đầu
    }

    // --- Getter & Setter ---

    public void setSerial(String serial) {
        if (serial != null) {
            this.serial = serial;
        }
    }

    public String getSerial() {
        return serial;
    }

    // --- Logic cộng dồn thống kê ---

    public void addPassedAd() {
        this.totalAds++;
        this.passedAds++;
        syncData();
    }

    public void addFailedAd() {
        this.totalAds++;
        this.failedAds++;
        syncData();
    }

    public void setImageId(String imageId) {
        this.imageId = imageId;
        syncData();
    }

    public void markEndTime() {
        this.endTime = System.currentTimeMillis();
        syncData();
    }

    /**
     * Lấy JSON Object mới nhất để gửi lên Server
     */
    public JSONObject getReportData() {
        syncData();
        return extraData;
    }

    // Đồng bộ các biến Java vào JSONObject
    private void syncData() {
        try {
            extraData.put("start_time", startTime);
            if (endTime > 0) extraData.put("end_time", endTime);

            extraData.put("total_ads", totalAds);
            extraData.put("passed_ads", passedAds);
            extraData.put("failed_ads", failedAds);

            if (imageId != null) extraData.put("image_id", imageId);
        } catch (Exception e) {
            e.printStackTrace();
        }
    }
}