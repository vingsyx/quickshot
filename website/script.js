const translations = {
  ru: {
    pageTitle: "Quick Shot — фото не копятся в памяти",
    meta: "Quick Shot временно сохраняет фото и видео, а затем удаляет их, чтобы освободить память телефона.",
    language: "Выбор языка",
    headline: "Фото не копятся в памяти.",
    download: "Скачать APK",
    platform: "Для Android 8.0 и новее",
    description: "Quick Shot временно сохраняет фото и видео в галерее, а затем автоматически удаляет их по выбранному сроку — чтобы освободить память телефона.",
    github: "Мой GitHub",
  },
  es: {
    pageTitle: "Quick Shot — tus fotos no se acumulan",
    meta: "Quick Shot guarda fotos y vídeos temporalmente y después los elimina para liberar espacio en el teléfono.",
    language: "Elegir idioma",
    headline: "Tus fotos no se acumulan.",
    download: "Descargar APK",
    platform: "Para Android 8.0 y versiones posteriores",
    description: "Quick Shot guarda fotos y vídeos temporalmente en la galería y los elimina automáticamente después del plazo que elijas, para liberar espacio en el teléfono.",
    github: "Mi GitHub",
  },
  en: {
    pageTitle: "Quick Shot — photos won't pile up",
    meta: "Quick Shot stores photos and videos temporarily, then deletes them to free up space on your phone.",
    language: "Choose language",
    headline: "Photos won't pile up.",
    download: "Download APK",
    platform: "For Android 8.0 and newer",
    description: "Quick Shot saves photos and videos to your gallery temporarily, then automatically deletes them after the time you choose to free up space on your phone.",
    github: "My GitHub",
  },
};

const languageButtons = document.querySelectorAll("[data-language]");

function setLanguage(language) {
  const text = translations[language] || translations.en;
  document.documentElement.lang = language;
  document.title = text.pageTitle;
  document.querySelector('meta[name="description"]').content = text.meta;
  document.querySelector(".language-switch").setAttribute("aria-label", text.language);
  document.querySelector("#headline").textContent = text.headline;
  document.querySelector("#download-label").textContent = text.download;
  document.querySelector("#platform-label").textContent = text.platform;
  document.querySelector("#description").textContent = text.description;
  document.querySelector("#github-label").textContent = text.github;

  languageButtons.forEach((button) => {
    button.setAttribute("aria-pressed", String(button.dataset.language === language));
  });
}

languageButtons.forEach((button) => {
  button.addEventListener("click", () => setLanguage(button.dataset.language));
});

const preferredLanguage = navigator.language?.slice(0, 2).toLowerCase();
setLanguage(translations[preferredLanguage] ? preferredLanguage : "en");
