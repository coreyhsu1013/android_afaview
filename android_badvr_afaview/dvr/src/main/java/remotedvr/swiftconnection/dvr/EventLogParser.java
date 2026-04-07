package remotedvr.swiftconnection.dvr;

import java.util.ArrayList;
import java.util.Calendar;
import java.util.Collections;
import java.util.List;
import java.util.concurrent.Executors;

import remotedvr.swiftconnection.Native.PeerSDK.Peer.LogList.PeerLog;
import remotedvr.swiftconnection.Native.PeerSDK.Peer.LogList.Type.LogType;
import remotedvr.swiftconnection.Native.PeerSDK.Peer.Peer;
import remotedvr.swiftconnection.Native.PeerSDK.Type.DateTime;

/**
 * Task 2.3: parse system PeerLog list into a sorted list of "interesting"
 * event timestamps (motion / sensor / AI line/field/people-counting) so the
 * playback UI can jump between them.
 *
 * No firmware dependency beyond what already exists in PeerLog.
 */
public final class EventLogParser {

    public static final int COLOR_NORMAL = 0;
    public static final int COLOR_MOTION = 1; // orange family
    public static final int COLOR_SENSOR = 2; // red family

    public static final class EventRecord {
        public final long timeMs;
        public final int color;
        public final int type;
        public final int channel;

        public EventRecord(long timeMs, int color, int type, int channel) {
            this.timeMs = timeMs;
            this.color = color;
            this.type = type;
            this.channel = channel;
        }
    }

    public interface Callback {
        void onEventsLoaded(List<EventRecord> events);
    }

    private EventLogParser() {}

    /** Load PeerLog on a worker thread, then post the parsed list back. */
    public static void loadAsync(final Peer peer, final Callback cb) {
        if (peer == null || cb == null) return;
        Executors.newSingleThreadExecutor().execute(new Runnable() {
            @Override
            public void run() {
                List<EventRecord> events;
                try {
                    PeerLog[] logs = peer.getLogList();
                    events = parse(logs);
                } catch (Throwable t) {
                    events = new ArrayList<>();
                }
                cb.onEventsLoaded(events);
            }
        });
    }

    static List<EventRecord> parse(PeerLog[] logs) {
        List<EventRecord> out = new ArrayList<>();
        if (logs == null) return out;
        for (PeerLog log : logs) {
            if (log == null) continue;
            int type = log.getType();
            int color = classify(type);
            if (color == COLOR_NORMAL) continue;
            DateTime dt = log.getTime();
            if (dt == null) continue;
            Calendar cal = Calendar.getInstance();
            cal.set(Calendar.YEAR, dt.getYear());
            cal.set(Calendar.MONTH, dt.getMonth() - 1);
            cal.set(Calendar.DAY_OF_MONTH, dt.getDay());
            cal.set(Calendar.HOUR_OF_DAY, dt.getHour());
            cal.set(Calendar.MINUTE, dt.getMinute());
            cal.set(Calendar.SECOND, dt.getSecond());
            cal.set(Calendar.MILLISECOND, 0);
            int ch = log.hasChannel() ? log.getChannel() : -1;
            out.add(new EventRecord(cal.getTimeInMillis(), color, type, ch));
        }
        Collections.sort(out, (a, b) -> Long.compare(a.timeMs, b.timeMs));
        return out;
    }

    public static int classify(int logType) {
        switch (logType) {
            case LogType.LogType_Sensor:
            case LogType.LogType_SensorStop:
                return COLOR_SENSOR;
            case LogType.LogType_Motion:
            case LogType.LogType_MotionStop:
            case LogType.LogType_LR:
            case LogType.LogType_FR:
            case LogType.LogType_PP:
                return COLOR_MOTION;
            default:
                return COLOR_NORMAL;
        }
    }

    /** Filter to events on the given local Y/M/D. */
    public static List<EventRecord> forDay(List<EventRecord> all, int year, int month, int day) {
        List<EventRecord> out = new ArrayList<>();
        if (all == null) return out;
        Calendar cal = Calendar.getInstance();
        for (EventRecord r : all) {
            cal.setTimeInMillis(r.timeMs);
            if (cal.get(Calendar.YEAR) == year
                    && cal.get(Calendar.MONTH) + 1 == month
                    && cal.get(Calendar.DAY_OF_MONTH) == day) {
                out.add(r);
            }
        }
        return out;
    }

    /**
     * Find the index of the next event strictly after {@code fromMs}.
     * Returns -1 if none. Assumes list is sorted ascending.
     */
    public static int findNext(List<EventRecord> sorted, long fromMs) {
        if (sorted == null || sorted.isEmpty()) return -1;
        int lo = 0, hi = sorted.size();
        while (lo < hi) {
            int mid = (lo + hi) >>> 1;
            if (sorted.get(mid).timeMs <= fromMs) lo = mid + 1;
            else hi = mid;
        }
        return lo < sorted.size() ? lo : -1;
    }

    /** Index of the latest event strictly before {@code fromMs}, or -1. */
    public static int findPrev(List<EventRecord> sorted, long fromMs) {
        if (sorted == null || sorted.isEmpty()) return -1;
        int lo = 0, hi = sorted.size();
        while (lo < hi) {
            int mid = (lo + hi) >>> 1;
            if (sorted.get(mid).timeMs < fromMs) lo = mid + 1;
            else hi = mid;
        }
        return lo > 0 ? lo - 1 : -1;
    }
}
