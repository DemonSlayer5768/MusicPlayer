package com.ldt.musicr.ui.widget.avsb;

import com.ldt.musicr.ui.widget.soundfile.SoundFile;

import org.junit.Test;

import static org.junit.Assert.assertFalse;
import static org.junit.Assert.assertTrue;

public class VisualSeekBarParserTest {
    @Test
    public void rejectsMissingOrIncompleteSoundFileData() {
        assertFalse(VisualSeekBarParser.hasUsableSoundFileData(null));
        assertFalse(VisualSeekBarParser.hasUsableSoundFileData(
                new TestSoundFile(2, 44100, 1024, null)));
        assertFalse(VisualSeekBarParser.hasUsableSoundFileData(
                new TestSoundFile(2, 44100, 1024, new int[]{1})));
    }

    @Test
    public void acceptsSoundFileWithCompleteFrameData() {
        assertTrue(VisualSeekBarParser.hasUsableSoundFileData(
                new TestSoundFile(2, 44100, 1024, new int[]{1, 2})));
    }

    private static final class TestSoundFile extends SoundFile {
        private final int frameCount;
        private final int sampleRate;
        private final int samplesPerFrame;
        private final int[] frameGains;

        private TestSoundFile(int frameCount, int sampleRate, int samplesPerFrame, int[] frameGains) {
            this.frameCount = frameCount;
            this.sampleRate = sampleRate;
            this.samplesPerFrame = samplesPerFrame;
            this.frameGains = frameGains;
        }

        @Override
        public int getNumFrames() {
            return frameCount;
        }

        @Override
        public int getSampleRate() {
            return sampleRate;
        }

        @Override
        public int getSamplesPerFrame() {
            return samplesPerFrame;
        }

        @Override
        public int[] getFrameGains() {
            return frameGains;
        }
    }
}
