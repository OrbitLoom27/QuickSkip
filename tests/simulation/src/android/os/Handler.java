package android.os;

import java.util.ArrayList;
import java.util.List;

public final class Handler {
    private static final List<Task> queue = new ArrayList<>();
    private static final class Task {
        final Runnable callback;
        final long at;
        Task(Runnable callback, long at) { this.callback = callback; this.at = at; }
    }
    public Handler(Looper looper) {}
    public boolean postDelayed(Runnable callback, long delay) {
        queue.add(new Task(callback, SystemClock.time + delay));
        return true;
    }
    public void removeCallbacks(Runnable callback) { queue.removeIf(t -> t.callback == callback); }
    public static void reset() { queue.clear(); SystemClock.time = 30000; }
    public static void advance(long duration) {
        long end = SystemClock.time + duration;
        for (int n = 0; n < 10000; n++) {
            Task next = null;
            for (Task task : queue) {
                if (task.at <= end && (next == null || task.at < next.at)) next = task;
            }
            if (next == null) { SystemClock.time = end; return; }
            queue.remove(next);
            SystemClock.time = next.at;
            next.callback.run();
        }
        throw new AssertionError("Handler did not settle");
    }
}
