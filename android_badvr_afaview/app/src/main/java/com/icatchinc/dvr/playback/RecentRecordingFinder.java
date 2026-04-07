package com.icatchinc.dvr.playback;

import java.util.Calendar;

/**
 * Pure logic for "find the most recent day with a recording, walking up to 12
 * months back from today". Extracted from {@link com.icatchinc.dvr.Activities.MainActivity}
 * so the calendar arithmetic can be unit-tested without the SDK or an Activity.
 *
 * The DVR SDK call (PeerRecordList.getRecordedDaysOfMonth) is injected as a
 * {@link MonthDayProvider} so tests can stub it.
 */
public final class RecentRecordingFinder {

    public interface MonthDayProvider {
        /** @return day numbers (1..31) recorded in the given (year, month=1..12), or null/empty. */
        int[] daysFor(int year, int month);
    }

    private RecentRecordingFinder() {}

    public static final int LOOKBACK_MONTHS = 12;

    /**
     * @param today    reference "now"; only days {@code <=} today's day in the
     *                 *current* month are eligible (older months can use any day)
     * @param provider DVR query
     * @return {year, month(1..12), day} of the latest recording, or {@code null}
     *         if nothing was found within {@link #LOOKBACK_MONTHS} months
     */
    public static int[] findMostRecent(Calendar today, MonthDayProvider provider) {
        if (today == null || provider == null) return null;
        Calendar cursor = (Calendar) today.clone();
        int todayY = today.get(Calendar.YEAR);
        int todayM = today.get(Calendar.MONTH) + 1;
        int todayD = today.get(Calendar.DAY_OF_MONTH);

        for (int i = 0; i < LOOKBACK_MONTHS; i++) {
            int y = cursor.get(Calendar.YEAR);
            int m = cursor.get(Calendar.MONTH) + 1;
            int[] days = provider.daysFor(y, m);
            if (days != null && days.length > 0) {
                // In the current month: only consider days <= today.
                // In older months: any recorded day is valid.
                boolean isCurrentMonth = (y == todayY && m == todayM);
                int maxAllowed = isCurrentMonth ? todayD : 31;
                int chosen = -1;
                for (int d : days) {
                    if (d >= 1 && d <= maxAllowed && d > chosen) chosen = d;
                }
                if (chosen > 0) return new int[]{y, m, chosen};
            }
            cursor.add(Calendar.MONTH, -1);
        }
        return null;
    }
}
