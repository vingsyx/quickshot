package com.quietframe.ui

import com.quietframe.data.AppLanguage
import com.quietframe.data.Retention

data class UiText(
    val camera: String, val settings: String, val takePhoto: String, val switchCamera: String,
    val saved: String, val saveFailed: String, val permissionTitle: String,
    val permissionBody: String, val allowCamera: String, val language: String,
    val retention: String, val backToCamera: String, val privacy: String,
    val appName: String, val chooseLanguage: String, val openAppSettings: String,
    val gallery: String, val noPhotos: String, val deletingIn: String, val aboutAutoDelete: String,
    val galleryButton: String = gallery,
    val video: String = "Video",
    val holdHint: String = "",
    val recording: String = "Recording",
    val holdHintMuted: String = "Allow microphone to record video",
    val savingPhoto: String = "Saving photo…",
    val savingVideo: String = "Saving video…",
    val videoSaved: String = "Video saved",
    val saveFailedVideo: String = "Could not save video",
)

fun textFor(language: AppLanguage) = when (language) {
    AppLanguage.RU -> UiText("Камера", "Настройки", "Сделать фото", "Переключить камеру", "Фото сохранено", "Не удалось сохранить фото", "Нужны разрешения", "Камера нужна для фото, микрофон используется только при записи видео. Фото и видео появятся в галерее телефона и удалятся после выбранного срока. На Android 8–9 также нужен доступ к файлам.", "Разрешить доступ", "Язык", "Срок хранения", "Вернуться к камере", "Фото и видео сохраняются в галерее телефона и автоматически удаляются по таймеру.", "Quick Shot", "Выберите язык", "Открыть настройки приложения", "Мои фото", "Пока нет фото", "Удаление через", "Фото и видео также удалятся из галереи телефона.", video = "Видео", holdHint = "Нажмите — фото · удерживайте — видео", recording = "Идёт запись…", holdHintMuted = "Разрешите микрофон, чтобы записать видео", savingPhoto = "Сохраняет фото…", savingVideo = "Сохраняет видео…", videoSaved = "Видео сохранено", saveFailedVideo = "Не удалось сохранить видео")
    AppLanguage.EN -> UiText("Camera", "Settings", "Take photo", "Switch camera", "Photo saved", "Could not save photo", "Permissions needed", "Camera access is needed for photos. The microphone is used only when recording video. Photos and videos appear in your phone gallery and are removed after the selected time. Android 8–9 also needs file access.", "Allow access", "Language", "Photo retention", "Back to camera", "Photos and videos are saved to your phone gallery and automatically deleted on a timer.", "Quick Shot", "Choose a language", "Open app settings", "My photos", "No photos yet", "Deletes in", "Photos and videos will also be removed from your phone gallery.", video = "Video", holdHint = "Tap for photo · hold for video", recording = "Recording…", holdHintMuted = "Allow microphone to record video", savingPhoto = "Saving photo…", savingVideo = "Saving video…", videoSaved = "Video saved", saveFailedVideo = "Could not save video")
    AppLanguage.ES -> UiText("Cámara", "Ajustes", "Hacer foto", "Cambiar cámara", "Foto guardada", "No se pudo guardar la foto", "Se necesitan permisos", "La cámara se usa para hacer fotos. El micrófono solo se usa al grabar vídeo. Las fotos y los vídeos aparecen en la galería y se borran al terminar el plazo. Android 8–9 también necesita acceso a archivos.", "Permitir acceso", "Idioma", "Conservar fotos", "Volver a la cámara", "Las fotos y vídeos se guardan en la galería del teléfono y se borran automáticamente.", "Quick Shot", "Elige un idioma", "Abrir ajustes de la aplicación", "Mis fotos", "Todavía no hay fotos", "Se borra en", "Las fotos y vídeos también se borrarán de la galería del teléfono.", video = "Vídeo", holdHint = "Toca para foto · mantén para vídeo", recording = "Grabando…", holdHintMuted = "Permite el micrófono para grabar vídeo", savingPhoto = "Guardando foto…", savingVideo = "Guardando vídeo…", videoSaved = "Vídeo guardado", saveFailedVideo = "No se pudo guardar el vídeo")
}

fun retentionLabel(value: Retention, language: AppLanguage): String = when (language) {
    AppLanguage.RU -> when (value) {
        Retention.ONE_MINUTE -> "1 минута"; Retention.FIVE_MINUTES -> "5 минут"; Retention.FIFTEEN_MINUTES -> "15 минут"
        Retention.THIRTY_MINUTES -> "30 минут"; Retention.ONE_HOUR -> "1 час"; Retention.SIX_HOURS -> "6 часов"
        Retention.TWELVE_HOURS -> "12 часов"; Retention.ONE_DAY -> "24 часа"; Retention.THREE_DAYS -> "3 дня"
        Retention.SEVEN_DAYS -> "7 дней"; Retention.THIRTY_DAYS -> "30 дней"
    }
    AppLanguage.EN -> when (value) {
        Retention.ONE_MINUTE -> "1 minute"; Retention.FIVE_MINUTES -> "5 minutes"; Retention.FIFTEEN_MINUTES -> "15 minutes"
        Retention.THIRTY_MINUTES -> "30 minutes"; Retention.ONE_HOUR -> "1 hour"; Retention.SIX_HOURS -> "6 hours"
        Retention.TWELVE_HOURS -> "12 hours"; Retention.ONE_DAY -> "24 hours"; Retention.THREE_DAYS -> "3 days"
        Retention.SEVEN_DAYS -> "7 days"; Retention.THIRTY_DAYS -> "30 days"
    }
    AppLanguage.ES -> when (value) {
        Retention.ONE_MINUTE -> "1 minuto"; Retention.FIVE_MINUTES -> "5 minutos"; Retention.FIFTEEN_MINUTES -> "15 minutos"
        Retention.THIRTY_MINUTES -> "30 minutos"; Retention.ONE_HOUR -> "1 hora"; Retention.SIX_HOURS -> "6 horas"
        Retention.TWELVE_HOURS -> "12 horas"; Retention.ONE_DAY -> "24 horas"; Retention.THREE_DAYS -> "3 días"
        Retention.SEVEN_DAYS -> "7 días"; Retention.THIRTY_DAYS -> "30 días"
    }
}
