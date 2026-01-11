package nat.myc.utils;

import android.os.SystemClock;
import java.util.Random;
import java.util.concurrent.ThreadLocalRandom;

public class Utils {

    public static long nowMs() {
        return SystemClock.uptimeMillis();
    }
    public static int getRandom(int min, int max) {
        Random random = new Random();
        return random.nextInt(max - min + 1) + min;
    }
    public static long randBetween(long a, long b) {
        long span = Math.max(1, b - a + 1);
        return a + ThreadLocalRandom.current().nextLong(span);
    }
    public static void sleep(long ms) {
        SystemClock.sleep(ms);
    }
    public static void sleepRandom(int min, int max) {
        SystemClock.sleep(getRandom(min, max));
    }
}