package Tasks;

import java.net.*;
import java.net.http.*;

public class RateLimiter {
    private final int maxRequests;
    private final long windowMillis;
    private final String[] ips = new String[200];
    private final long[][] logs = new long[200][];
    private final int[] counts = new int[200];
    private int ipCount = 0;

    public RateLimiter(int maxRequests, long windowMillis) {
        this.maxRequests = maxRequests;
        this.windowMillis = windowMillis;
        for (int i = 0; i < 200; i++) {
            logs[i] = new long[maxRequests + 5];
        }
    }

    public synchronized boolean allowRequest(String clientIp) {
        long now = System.currentTimeMillis();
        int idx = findOrAddIp(clientIp);

        int valid = 0;
        long[] t = logs[idx];
        for (int i = 0; i < counts[idx]; i++) {
            if (now - t[i] <= windowMillis) {
                t[valid++] = t[i];
            }
        }
        counts[idx] = valid;

        if (counts[idx] >= maxRequests) {
            System.out.println("[ANOMALY ALERT] Rate limit exceeded by IP: " + clientIp);
            return false;
        }

        t[counts[idx]++] = now;
        return true;
    }

    private int findOrAddIp(String ip) {
        for (int i = 0; i < ipCount; i++) {
            if (ips[i].equals(ip)) return i;
        }
        ips[ipCount] = ip;
        return ipCount++;
    }
}