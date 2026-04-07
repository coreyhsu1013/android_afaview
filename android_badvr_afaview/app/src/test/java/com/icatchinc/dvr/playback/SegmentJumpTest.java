package com.icatchinc.dvr.playback;

import static org.junit.Assert.assertEquals;

import org.junit.Test;

public class SegmentJumpTest {

    // Three segments at 09:00, 12:30, 18:15
    private static final int[] SPANS = {9 * 60, 12 * 60 + 30, 18 * 60 + 15};

    // ---- forward ----

    @Test public void forward_beforeAll_picksFirst() {
        assertEquals(0, SegmentJump.pickAdjacent(SPANS, 8 * 60, true));
    }

    @Test public void forward_betweenFirstAndSecond_picksSecond() {
        assertEquals(1, SegmentJump.pickAdjacent(SPANS, 10 * 60, true));
    }

    @Test public void forward_exactlyOnSecond_picksThird() {
        // strict > so being on the segment jumps to the next one
        assertEquals(2, SegmentJump.pickAdjacent(SPANS, 12 * 60 + 30, true));
    }

    @Test public void forward_afterAll_wrapsToFirst() {
        assertEquals(0, SegmentJump.pickAdjacent(SPANS, 23 * 60, true));
    }

    // ---- backward ----

    @Test public void backward_afterAll_picksLast() {
        assertEquals(2, SegmentJump.pickAdjacent(SPANS, 23 * 60, false));
    }

    @Test public void backward_betweenSecondAndThird_picksSecond() {
        assertEquals(1, SegmentJump.pickAdjacent(SPANS, 15 * 60, false));
    }

    @Test public void backward_exactlyOnSecond_picksFirst() {
        assertEquals(0, SegmentJump.pickAdjacent(SPANS, 12 * 60 + 30, false));
    }

    @Test public void backward_beforeAll_wrapsToLast() {
        assertEquals(2, SegmentJump.pickAdjacent(SPANS, 0, false));
    }

    // ---- edge cases ----

    @Test public void emptyArrayReturnsNegativeOne() {
        assertEquals(-1, SegmentJump.pickAdjacent(new int[0], 720, true));
        assertEquals(-1, SegmentJump.pickAdjacent(new int[0], 720, false));
    }

    @Test public void nullArrayReturnsNegativeOne() {
        assertEquals(-1, SegmentJump.pickAdjacent(null, 720, true));
        assertEquals(-1, SegmentJump.pickAdjacent(null, 720, false));
    }

    @Test public void singleSegment_forwardWrapsToSelf() {
        int[] one = {600};
        // currentMinute > the only span → wrap forward to index 0
        assertEquals(0, SegmentJump.pickAdjacent(one, 800, true));
        // currentMinute < the only span → forward picks it
        assertEquals(0, SegmentJump.pickAdjacent(one, 400, true));
    }

    @Test public void singleSegment_backwardWrapsToSelf() {
        int[] one = {600};
        assertEquals(0, SegmentJump.pickAdjacent(one, 400, false));
        assertEquals(0, SegmentJump.pickAdjacent(one, 800, false));
    }

    @Test public void singleSegment_currentEqualsSpan_bothDirectionsWrap() {
        int[] one = {600};
        // Strict inequality means current==span isn't a match either way; both wrap.
        assertEquals(0, SegmentJump.pickAdjacent(one, 600, true));
        assertEquals(0, SegmentJump.pickAdjacent(one, 600, false));
    }
}
