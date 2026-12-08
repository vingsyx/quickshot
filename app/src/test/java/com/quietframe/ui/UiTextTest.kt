package com.quietframe.ui

import com.quietframe.data.AppLanguage
import org.junit.Assert.assertEquals
import org.junit.Test

class UiTextTest {
    @Test fun cameraAndSettingsLabelsFollowSelectedLanguage() {
        assertEquals("Камера", textFor(AppLanguage.RU).camera)
        assertEquals("Settings", textFor(AppLanguage.EN).settings)
        assertEquals("Ajustes", textFor(AppLanguage.ES).settings)
        assertEquals("Foto guardada", textFor(AppLanguage.ES).saved)
    }
}
