package nat.myc.utils;

import android.os.SystemClock;
import android.util.Log;

import java.util.Random;
import java.util.concurrent.ThreadLocalRandom;

import nat.myc.config.AppConfig;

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
    public static class ZoneSelector {
        private int[] weights;
        private final Random random = new Random();
        public ZoneSelector(int n) {
            weights = new int[n];
            for (int i = 0; i < n; i++) {
                weights[i] = 1;
            }
        }
        public int selectZone() {
            int totalWeight = 0;
            for (int w : weights) {
                totalWeight += w;
            }

            if (totalWeight == 0) {
                for (int i = 0; i < weights.length; i++) weights[i] = 1;
                totalWeight = weights.length;
            }

            int r = random.nextInt(totalWeight) + 1; // [1..totalWeight]

            int cumulative = 0;
            int selectedIndex = -1;

            for (int i = 0; i < weights.length; i++) {
                cumulative += weights[i];
                if (r <= cumulative) {
                    selectedIndex = i;
                    break;
                }
            }

            for (int i = 0; i < weights.length; i++) {
                if (i == selectedIndex) {
                    weights[i] = 0;
                } else {
                    if(i == 0){
                        weights[i] += 1;
                    } else {
                        weights[i] += 2;
                    }
                }
            }

            return selectedIndex;
        }
        public void printWeights() {
            StringBuilder sb = new StringBuilder("Zone Weights: ");
            for (int i = 0; i < weights.length; i++) {
                sb.append("[").append(i).append("]=").append(weights[i]).append(" ");
            }
            Log.d(AppConfig.TAG, sb.toString());
        }
    }
}