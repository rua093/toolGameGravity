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
public class ToolPlayGameGravity {

    // Cấu hình vòng lặp game

    // Các Component (Dependencies)
    private UiDevice d;
    private TouchHelper mTouch;
    private NetworkHelper mNetwork;
    private DeviceHelper mDevice;
    private SessionBreaker mBreaker;
    private AdManager mAdManager;
    private GameSession mSession; // Quản lý trạng thái và thống kê
    private Utils.ZoneSelector zoneSelector;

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
        zoneSelector = new Utils.ZoneSelector(6);

    }

    @Test
    public void runPlayGame() throws Exception {
        // 1. Lấy Serial từ tham số ADB
        Bundle args = InstrumentationRegistry.getArguments();
        String serialArg = args.getString("serial", "UNKNOWN");
        String roomHashArg = args.getString("room_hash", "UNKNOWN");
        mSession.setSerial(serialArg); // Lưu vào session
        mSession.setRoom_hash(roomHashArg);

        Log.d(AppConfig.TAG, "Tool Start. Serial: " + mSession.getSerial());

        while (true){
            try {
                // Refresh UiDevice (phòng trường hợp mất kết nối)
                d = UiDevice.getInstance(InstrumentationRegistry.getInstrumentation());
                d.pressHome();
                Log.d(AppConfig.TAG, "====== BẮT ĐẦU VÒNG CHẠY MỚI ======");
                Log.d(AppConfig.TAG, "Khởi động App chính...");
                Intent intent = new Intent();
                intent.setClassName(AppConfig.PKG_MAIN, AppConfig.ACT_MAIN);
                intent.addFlags(Intent.FLAG_ACTIVITY_NEW_TASK | Intent.FLAG_ACTIVITY_CLEAR_TASK);
                InstrumentationRegistry.getInstrumentation().getContext().startActivity(intent);
                boolean ok = d.wait(Until.hasObject(By.pkg(AppConfig.PKG_MAIN).depth(0)), AppConfig.LAUNCH_TIMEOUT);
                if (ok) {
                    Log.d(AppConfig.TAG, "Đã vào app chính.");
                } else {
                    Log.d(AppConfig.TAG, "KHÔNG vào được app chính.");
                    Utils.sleep(2000);
                    continue;
                }
                Utils.sleep(15000);
                BySelector gameViewSel = By.desc("Game view");
                UiObject2 gameView = d.wait(Until.findObject(gameViewSel), AppConfig.FIND_TIMEOUT);

                // 5. Nếu không thấy Game View -> Có thể dính Ads ngay đầu game
                if (gameView == null) {
                    Log.d(AppConfig.TAG, "Chưa thấy GameView -> Check Ads đầu game...");
                    mAdManager.handleAds(true,200_000, mSession);

                    gameView = d.wait(Until.findObject(gameViewSel), AppConfig.FIND_TIMEOUT);
                    if (gameView == null) {
                        throw new Exception("Vẫn không thấy GameView sau khi check Ads. Reset vòng lặp.");
                    }
                }
                Log.d(AppConfig.TAG, "Đã vào Game. Đợi vài giây...");
                Utils.sleepRandom(2000, 5000);

                // Tap nhẹ để lấy focus vào GameView
                gameView = d.findObject(gameViewSel);
                if (gameView != null) {
                    Rect gv = gameView.getVisibleBounds();
                    mTouch.pressAndRelease(Utils.getRandom(gv.centerX() - 200, gv.centerX() + 200),
                            Utils.getRandom(gv.centerY() - 100, gv.centerY() + 100), 0.01f, 60);
                    Utils.sleep(600);
                }

                for (int i = 0; i > -1; i++) {
                    // a. Kiểm tra thời gian nghỉ ngơi (SessionBreaker)
                    mBreaker.maybeTakeBreak(d);

                    // b. Kiểm tra xem còn trong màn hình Game không
                    if (!mDevice.isGameViewVisible()) {
                        Log.d(AppConfig.TAG, "Mất GameView (tại dao " + i + ") -> Xử lý Ads");
                        // Gọi AdManager
                        mAdManager.handleAds(true,200_000, mSession);

                        boolean back = mDevice.waitForGameView(AppConfig.FIND_TIMEOUT);
                        if (!back) {
                            Log.d(AppConfig.TAG, "Không quay lại được game sau Ads. Thoát vòng lặp ném.");
                            break;
                        }
                    }
                    UiObject2 gvNow = d.findObject(gameViewSel);
                    if (gvNow == null) {
                        Log.d(AppConfig.TAG, "Game view null ngay trước khi ném -> thử handle quảng cáo rồi thoát vòng.");
                        mAdManager.handleAds(true,200_000, mSession);
                        if (!mDevice.waitForGameView(8_000)){
                            break;
                        }
                        gvNow = d.findObject(gameViewSel);
                        if (gvNow == null){
                            break;
                        }
                    }
                    int zoneIndex = zoneSelector.selectZone();
                    Log.d(AppConfig.TAG, "Zone: " + zoneIndex);
                    zoneSelector.printWeights();
                    switch (zoneIndex) {
                        case 0:
                            //con heo
                            mTouch.pressAndRelease(Utils.getRandom(33,173), Utils.getRandom(335,451),
                                    mTouch.randomFloat(0.04f, 0.09f), Utils.getRandom(60, 210));
                            break;

                        case 1:
                            mTouch.pressAndRelease(Utils.getRandom(36,1369), Utils.getRandom(661,2093),
                                    mTouch.randomFloat(0.04f, 0.09f), Utils.getRandom(60, 210));
                            break;

                        case 2:
                            mTouch.pressAndRelease(Utils.getRandom(414,1012), Utils.getRandom(1447,1944),
                                    mTouch.randomFloat(0.04f, 0.09f), Utils.getRandom(60, 210));
                            break;

                        case 3:
                            //dau x
                            mTouch.pressAndRelease(Utils.getRandom(1205,1324), Utils.getRandom(560,670),
                                    mTouch.randomFloat(0.04f, 0.09f), Utils.getRandom(60, 210));
                            break;

                        case 4:
                            mTouch.pressAndRelease(Utils.getRandom(408,1015), Utils.getRandom(1767,2258),
                                    mTouch.randomFloat(0.04f, 0.09f), Utils.getRandom(60, 210));
                            break;

                        case 5:
                            mTouch.pressAndRelease(Utils.getRandom(1217,1324), Utils.getRandom(710,813),
                                    mTouch.randomFloat(0.04f, 0.09f), Utils.getRandom(60, 210));
                            break;

                        default:
                            mTouch.pressAndRelease(Utils.getRandom(36,1369), Utils.getRandom(661,2096),
                                    mTouch.randomFloat(0.04f, 0.09f), Utils.getRandom(60, 210));
                            break;
                    }

                    int chance = ThreadLocalRandom.current().nextInt(101);
                    int wait;

                    if (chance <= 30 && i % 15 != 0) {
                        wait = ThreadLocalRandom.current().nextInt(300, 750);
                    } else if (chance <= 60 && i % 15 != 0) {
                        wait = ThreadLocalRandom.current().nextInt(800, 1250);
                    } else if (chance <= 90 && i % 15 != 0) {
                        wait = ThreadLocalRandom.current().nextInt(1500, 3000);
                    } else {
                        wait = ThreadLocalRandom.current().nextInt(4000, 8000);
                    }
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