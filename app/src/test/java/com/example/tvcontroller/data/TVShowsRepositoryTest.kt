package com.example.tvcontroller.data

import org.junit.Assert.assertEquals
import org.junit.Test

class TVShowsRepositoryTest {
    @Test
    fun extractsEpisodeNumberFromZeroPaddedEpisodeName() {
        assertEquals(4, extractEpisodeNumber("Mad.Men.S03E04.mkv"))
    }

    @Test
    fun extractsEpisodeNumberFromMultiDigitEpisodeName() {
        assertEquals(13, extractEpisodeNumber("Mad.Men.S03E13"))
    }

    @Test
    fun extractsEpisodeNumberCaseInsensitively() {
        assertEquals(13, extractEpisodeNumber("Mad.Men.s03e13"))
    }

    @Test(expected = IllegalArgumentException::class)
    fun rejectsEpisodeNameWithoutSeasonEpisodePattern() {
        extractEpisodeNumber("Mad.Men.Episode13.mkv")
    }
}
