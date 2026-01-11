package nat.myc;

import android.app.Instrumentation;
import android.content.Intent;
import android.graphics.Rect;
import android.os.Bundle;
import android.util.Log;

import androidx.test.ext.junit.runners.AndroidJUnit4;
import androidx.test.platform.app.InstrumentationRegistry;
import androidx.test.uiautomator.By;
import androidx.test.uiautomator.BySelector;
import androidx.test.uiautomator.UiDevice;
import androidx.test.uiautomator.UiObject2;
import androidx.test.uiautomator.Until;

import org.junit.Before;
import org.junit.Test;
import org.junit.runner.RunWith;

import java.util.concurrent.ThreadLocalRandom;

import nat.myc.config.AppConfig;
import nat.myc.core.DeviceHelper;
import nat.myc.core.NetworkHelper;
import nat.myc.core.TouchHelper;
import nat.myc.logic.AdManager;
import nat.myc.logic.GameSession;
import nat.myc.logic.SessionBreaker;
import nat.myc.utils.Utils;

@RunWith(AndroidJUnit4.class)
public class ToolPlayGame {

    // Cấu hình vòng lặp game
    private Long duration_modeplay = (long) (10 * 60 * 1000);
    private Long duration_modeads = (long) (30 * 60 * 1000);
    private Long deadline_mode = Utils.nowMs() + duration_modeads;
    private int current_mode = 4;
    private boolean myTick = false;

    // Các Component (Dependencies)
    private UiDevice d;
    private TouchHelper mTouch;
    private NetworkHelper mNetwork;
    private DeviceHelper mDevice;
    private SessionBreaker mBreaker;
    private AdManager mAdManager;
    private GameSession mSession; // Quản lý trạng thái và thống kê

    @Before
    public void setup() {
        Instrumentation ins = InstrumentationRegistry.getInstrumentation();
        d = UiDevice.getInstance(ins);

        // Khởi tạo các module
        mTouch = new TouchHelper(ins, d);
        mNetwork = new NetworkHelper();
        mDevice = new DeviceHelper(d);
        mBreaker = new SessionBreaker();

        // AdManager cần các helper để hoạt động
        mAdManager = new AdManager(d, mNetwork, mTouch, mDevice);

        // Khởi tạo Session mới cho lần chạy này
        mSession = new GameSession();
    }

    @Test
    public void runPlayGame() throws Exception {
        // 1. Lấy Serial từ tham số ADB
        Bundle args = InstrumentationRegistry.getArguments();
        String serialArg = args.getString("serial", "UNKNOWN");
        mSession.setSerial(serialArg); // Lưu vào session

        Log.d(AppConfig.TAG, "Tool Start. Serial: " + mSession.getSerial());

        while (true){
            try {
                // Refresh UiDevice (phòng trường hợp mất kết nối)
                d = UiDevice.getInstance(InstrumentationRegistry.getInstrumentation());

                Log.d(AppConfig.TAG, "====== BẮT ĐẦU VÒNG CHẠY MỚI ======");

                // 2. Mở App Chính (Kiếm tiền)
                if (!d.hasObject(By.pkg(AppConfig.PKG_MAIN).depth(0))) {
                    Log.d(AppConfig.TAG, "Khởi động App chính...");
                    Intent intent = new Intent();
                    intent.setClassName(AppConfig.PKG_MAIN, AppConfig.ACT_MAIN);
                    intent.addFlags(Intent.FLAG_ACTIVITY_NEW_TASK | Intent.FLAG_ACTIVITY_CLEAR_TASK | Intent.FLAG_ACTIVITY_CLEAR_TOP);
                    InstrumentationRegistry.getInstrumentation().getContext().startActivity(intent);
                    d.wait(Until.hasObject(By.pkg(AppConfig.PKG_MAIN).depth(0)), AppConfig.LAUNCH_TIMEOUT);
                }
                Utils.sleepRandom(6000, 10000);

                // 3. Click nút Play trong App chính để mở Mini Game
                Log.d(AppConfig.TAG, "Click mở mini-game...");
                // Tọa độ nút Play (F2P KnifeUp)
                mTouch.pressAndRelease(Utils.getRandom(570,866), Utils.getRandom(1981,2262), 0.01f, 60);

                // 4. Chờ Mini Game Load
                Log.d(AppConfig.TAG, "Đang chờ Mini Game: " + AppConfig.PKG_GAME);
                if (!mDevice.waitForPackage(AppConfig.PKG_GAME, AppConfig.LAUNCH_TIMEOUT)) {
                    throw new Exception("Mini-game không load được (Timeout)");
                }

                BySelector gameViewSel = By.desc("Game view");
                UiObject2 gameView = d.wait(Until.findObject(gameViewSel), AppConfig.FIND_TIMEOUT);

                // 5. Nếu không thấy Game View -> Có thể dính Ads ngay đầu game
                if (gameView == null) {
                    Log.d(AppConfig.TAG, "Chưa thấy GameView -> Check Ads đầu game...");
                    myTick = true;
                    // Gọi AdManager xử lý, truyền Session để ghi log
                    mAdManager.handleAds(myTick,191_919, mSession);

                    gameView = d.wait(Until.findObject(gameViewSel), AppConfig.FIND_TIMEOUT);
                    if (gameView == null) {
                        throw new Exception("Vẫn không thấy GameView sau khi check Ads. Reset vòng lặp.");
                    }
                }

                Log.d(AppConfig.TAG, "Đã vào Game. Đợi 7s...");
                Utils.sleep(7_000);

                // 6. Click Play trong Mini Game (Bắt đầu màn chơi)
                mTouch.pressAndRelease(Utils.getRandom(421,1031), Utils.getRandom(1706,1901), 0.01f, 80);

                // Tap nhẹ để lấy focus vào GameView
                gameView = d.findObject(gameViewSel);
                if (gameView != null) {
                    Rect gv = gameView.getVisibleBounds();
                    mTouch.pressAndRelease(Utils.getRandom(gv.centerX() - 200, gv.centerX() + 200),
                            Utils.getRandom(gv.centerY() - 100, gv.centerY() + 100), 0.01f, 60);
                    Utils.sleep(600);
                }

                // ===== 7. VÒNG LẶP CHƠI GAME (NÉM DAO) =====
                for (int i = 0; i > -1; i++) {
                    // a. Kiểm tra thời gian nghỉ ngơi (SessionBreaker)
                    mBreaker.maybeTakeBreak(d);

                    // b. Kiểm tra xem còn trong màn hình Game không
                    if (!mDevice.isGameViewVisible()) {
                        Log.d(AppConfig.TAG, "Mất GameView (tại dao " + i + ") -> Xử lý Ads");
                        myTick = true;

                        // Gọi AdManager
                        mAdManager.handleAds(myTick,191_919, mSession);

                        boolean back = mDevice.waitForGameView(AppConfig.FIND_TIMEOUT);
                        if (!back) {
                            Log.d(AppConfig.TAG, "Không quay lại được game sau Ads. Thoát vòng lặp ném.");
                            break;
                        }
                    }

                    // c. Logic đổi tốc độ ném (current_mode)
                    if (Utils.nowMs() > deadline_mode) {
                        if(current_mode == 10){
                            current_mode = 4;
                            deadline_mode = Utils.nowMs() + Utils.getRandom((int) (duration_modeads-60 * 1000), (int) (duration_modeads+60 * 1000));
                        } else if(current_mode == 4){
                            current_mode = 10;
                            deadline_mode = Utils.nowMs() + Utils.getRandom((int) (duration_modeplay-60 * 1000), (int) (duration_modeplay+60 * 1000));
                        }
                    }

                    // d. Thực hiện ném dao
                    if (i % current_mode == 0) {
                        // Ném trúng vùng play (chính xác hơn)
                        mTouch.pressAndRelease(Utils.getRandom(421,1031), Utils.getRandom(1706,1901),
                                mTouch.randomFloat(0.04f, 0.09f), Utils.getRandom(60, 210));
                    } else {
                        // Ném random vùng rộng
                        int x = Utils.getRandom(50, d.getDisplayWidth() - 50);
                        int y = Utils.getRandom((int) (d.getDisplayHeight() * 0.15), (int) (d.getDisplayHeight() * 0.5));
                        mTouch.pressAndRelease(x, y,
                                mTouch.randomFloat(0.04f, 0.09f), Utils.getRandom(60, 200));
                    }

                    // e. Sleep ngẫu nhiên giữa các lần ném
                    int chance = ThreadLocalRandom.current().nextInt(100);
                    int wait = (chance < 80) ? ThreadLocalRandom.current().nextInt(250, 500)
                            : ThreadLocalRandom.current().nextInt(501, 701);
                    Utils.sleep(wait);
                }

                Log.d(AppConfig.TAG, "Kết thúc lượt chơi. Chuẩn bị lượt mới.");

            } catch (Exception e) {
                Log.e(AppConfig.TAG, "Lỗi Main Loop (Reset sau 2-4s): " + e);
            }
            Utils.sleepRandom(2000, 4000);
        }
    }
}