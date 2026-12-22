package com.agniz.shared.ui

import com.agniz.shared.ui.onboarding.OnboardingPage
import com.agniz.shared.ui.onboarding.backgroundMotifForPage
import kotlin.test.Test
import kotlin.test.assertEquals

class OnboardingAnimationTest {
    @Test
    fun everySetupSlideHasUniqueAnimatedBackgroundMotif() {
        val motifs = OnboardingPage.entries.map(::backgroundMotifForPage)
        assertEquals(OnboardingPage.entries.size, motifs.toSet().size)
    }
}
