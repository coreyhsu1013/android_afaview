package com.icatchinc.dvr.playback;

import static org.junit.Assert.assertEquals;
import static org.junit.Assert.assertTrue;

import org.junit.Test;

import java.util.List;

public class RecordingBandMergerTest {

    @Test
    public void empty_nullOrEmpty() {
        assertTrue(RecordingBandMerger.merge(null).isEmpty());
        assertTrue(RecordingBandMerger.merge(new int[0]).isEmpty());
    }

    @Test
    public void single_minute_becomesOneBand() {
        List<int[]> b = RecordingBandMerger.merge(new int[]{10});
        assertEquals(1, b.size());
        assertEquals(10, b.get(0)[0]);
        assertEquals(11, b.get(0)[1]);
    }

    @Test
    public void contiguous_run_mergesToOneBand() {
        List<int[]> b = RecordingBandMerger.merge(new int[]{5, 6, 7, 8});
        assertEquals(1, b.size());
        assertEquals(5, b.get(0)[0]);
        assertEquals(9, b.get(0)[1]);
    }

    @Test
    public void gap_splitsBands() {
        List<int[]> b = RecordingBandMerger.merge(new int[]{5, 6, 10, 11});
        assertEquals(2, b.size());
        assertEquals(5, b.get(0)[0]);
        assertEquals(7, b.get(0)[1]);
        assertEquals(10, b.get(1)[0]);
        assertEquals(12, b.get(1)[1]);
    }

    @Test
    public void unsorted_input_sortedBeforeMerge() {
        List<int[]> b = RecordingBandMerger.merge(new int[]{20, 10, 11, 21});
        assertEquals(2, b.size());
        assertEquals(10, b.get(0)[0]);
        assertEquals(12, b.get(0)[1]);
        assertEquals(20, b.get(1)[0]);
        assertEquals(22, b.get(1)[1]);
    }

    @Test
    public void duplicates_ignored() {
        List<int[]> b = RecordingBandMerger.merge(new int[]{5, 5, 5, 6, 6});
        assertEquals(1, b.size());
        assertEquals(5, b.get(0)[0]);
        assertEquals(7, b.get(0)[1]);
    }

    @Test
    public void out_of_range_filtered() {
        List<int[]> b = RecordingBandMerger.merge(new int[]{-1, 1440, 5, 5000});
        assertEquals(1, b.size());
        assertEquals(5, b.get(0)[0]);
        assertEquals(6, b.get(0)[1]);
    }

    @Test
    public void full_day() {
        int[] all = new int[1440];
        for (int i = 0; i < 1440; i++) all[i] = i;
        List<int[]> b = RecordingBandMerger.merge(all);
        assertEquals(1, b.size());
        assertEquals(0, b.get(0)[0]);
        assertEquals(1440, b.get(0)[1]);
    }

    @Test
    public void boundary_minute_1439() {
        List<int[]> b = RecordingBandMerger.merge(new int[]{1438, 1439});
        assertEquals(1, b.size());
        assertEquals(1438, b.get(0)[0]);
        assertEquals(1440, b.get(0)[1]);
    }
}
