package com.icatchinc.dvr;

import static org.junit.Assert.assertEquals;

import org.junit.Test;

public class EventTypeClassifierTest {

    @Test public void nullAndEmpty_returnOther() {
        assertEquals(EventTypeClassifier.Category.OTHER, EventTypeClassifier.classify(null));
        assertEquals(EventTypeClassifier.Category.OTHER, EventTypeClassifier.classify(""));
    }

    @Test public void englishHuman() {
        assertEquals(EventTypeClassifier.Category.HUMAN, EventTypeClassifier.classify("Human detected"));
        assertEquals(EventTypeClassifier.Category.HUMAN, EventTypeClassifier.classify("Person at door"));
        assertEquals(EventTypeClassifier.Category.HUMAN, EventTypeClassifier.classify("People nearby"));
    }

    @Test public void chineseHuman() {
        assertEquals(EventTypeClassifier.Category.HUMAN, EventTypeClassifier.classify("人形偵測"));
        assertEquals(EventTypeClassifier.Category.HUMAN, EventTypeClassifier.classify("有人進入"));
    }

    @Test public void englishMotion() {
        assertEquals(EventTypeClassifier.Category.MOTION, EventTypeClassifier.classify("Motion detected"));
        assertEquals(EventTypeClassifier.Category.MOTION, EventTypeClassifier.classify("Movement on cam 1"));
    }

    @Test public void chineseMotion() {
        assertEquals(EventTypeClassifier.Category.MOTION, EventTypeClassifier.classify("移動偵測"));
    }

    @Test public void englishAbnormal() {
        assertEquals(EventTypeClassifier.Category.ABNORMAL, EventTypeClassifier.classify("Camera offline"));
        assertEquals(EventTypeClassifier.Category.ABNORMAL, EventTypeClassifier.classify("Disconnected"));
        assertEquals(EventTypeClassifier.Category.ABNORMAL, EventTypeClassifier.classify("Alarm triggered"));
    }

    @Test public void chineseAbnormal() {
        assertEquals(EventTypeClassifier.Category.ABNORMAL, EventTypeClassifier.classify("異常警報"));
        assertEquals(EventTypeClassifier.Category.ABNORMAL, EventTypeClassifier.classify("攝影機離線"));
    }

    @Test public void other() {
        assertEquals(EventTypeClassifier.Category.OTHER, EventTypeClassifier.classify("Hello"));
        assertEquals(EventTypeClassifier.Category.OTHER, EventTypeClassifier.classify("ding dong"));
    }

    @Test public void humanBeatsMotion() {
        // Human keyword takes precedence even if "motion" appears.
        assertEquals(EventTypeClassifier.Category.HUMAN,
                EventTypeClassifier.classify("Human motion detected"));
    }
}
