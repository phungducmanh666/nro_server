package game.server.application.util;

public class ThreadUtil {
    public static void Delay(int millis) {
        try {
            Thread.sleep(millis);
        } catch (Exception e) {
        }
    }
}
