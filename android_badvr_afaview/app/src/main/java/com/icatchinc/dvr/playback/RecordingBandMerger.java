package com.icatchinc.dvr.playback;

import java.util.ArrayList;
import java.util.Arrays;
import java.util.Collections;
import java.util.List;

/**
 * Merges per-minute recording markers into contiguous bands for the
 * EventColorBarView blue layer (spec 1.2.1 "一般連續錄影").
 *
 * Input: an int[] of minute-of-day values (0..1439) from PeerRecordList
 * TimeSpan entries. Duplicates and unsorted order are tolerated.
 *
 * Output: a list of {startMin, endMinExclusive} ranges, each representing a
 * continuous block of recorded minutes. Gaps of one or more minutes split
 * bands.
 */
public final class RecordingBandMerger {

    private RecordingBandMerger() { }

    public static List<int[]> merge(int[] minutes) {
        if (minutes == null || minutes.length == 0) return Collections.emptyList();

        int[] sorted = minutes.clone();
        Arrays.sort(sorted);

        List<int[]> bands = new ArrayList<>();
        int start = -1;
        int prev = -2;
        for (int m : sorted) {
            if (m < 0 || m > 1439) continue;
            if (start < 0) {
                start = m;
                prev = m;
                continue;
            }
            if (m == prev) continue; // duplicate
            if (m == prev + 1) {
                prev = m;
            } else {
                bands.add(new int[]{start, prev + 1});
                start = m;
                prev = m;
            }
        }
        if (start >= 0) bands.add(new int[]{start, prev + 1});
        return bands;
    }
}
