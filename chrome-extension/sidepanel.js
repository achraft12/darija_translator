const backendUrlInput = document.getElementById("backendUrl");
const usernameInput = document.getElementById("username");
const passwordInput = document.getElementById("password");
const sourceLanguageInput = document.getElementById("sourceLanguage");
const sourceTextInput = document.getElementById("sourceText");
const translatedTextInput = document.getElementById("translatedText");
const saveSettingsButton = document.getElementById("saveSettingsButton");
const translateButton = document.getElementById("translateButton");
const copyButton = document.getElementById("copyButton");
const speakButton = document.getElementById("speakButton");
const statusBox = document.getElementById("status");
const settingsMessage = document.getElementById("settingsMessage");

document.addEventListener("DOMContentLoaded", async () => {
  await loadSettings();
  await loadSelectedText();
});

chrome.runtime.onMessage.addListener((message) => {
  if (message.type === "selection-updated") {
    sourceTextInput.value = message.text || "";
    tryTranslateSelectedText();
  }
});

saveSettingsButton.addEventListener("click", async () => {
  await chrome.storage.local.set({
    backendUrl: backendUrlInput.value.trim(),
    username: usernameInput.value.trim(),
    password: passwordInput.value
  });
  settingsMessage.textContent = "Settings saved locally in the extension.";
});

translateButton.addEventListener("click", async () => {
  await translateText();
});

copyButton.addEventListener("click", async () => {
  if (!translatedTextInput.value.trim()) {
    setStatus("Nothing to copy yet.", "error");
    return;
  }

  await navigator.clipboard.writeText(translatedTextInput.value);
  setStatus("Translation copied to clipboard.", "success");
});

speakButton.addEventListener("click", () => {
  if (!translatedTextInput.value.trim()) {
    setStatus("Translate something first.", "error");
    return;
  }

  const utterance = new SpeechSynthesisUtterance(translatedTextInput.value);
  utterance.lang = "ar-MA";
  speechSynthesis.cancel();
  speechSynthesis.speak(utterance);
  setStatus("Reading the Darija result aloud.", "success");
});

async function loadSettings() {
  const { backendUrl, username, password } = await chrome.storage.local.get([
    "backendUrl",
    "username",
    "password"
  ]);

  if (backendUrl) {
    backendUrlInput.value = backendUrl;
  }
  if (username) {
    usernameInput.value = username;
  }
  if (password) {
    passwordInput.value = password;
  }
}

async function loadSelectedText() {
  const { selectedText } = await chrome.storage.local.get(["selectedText"]);
  if (selectedText) {
    sourceTextInput.value = selectedText;
    tryTranslateSelectedText();
  }
}

async function tryTranslateSelectedText() {
  if (!hasConnectionSettings() || !sourceTextInput.value.trim()) {
    return;
  }
  await translateText();
}

async function translateText() {
  const backendUrl = backendUrlInput.value.trim();
  const username = usernameInput.value.trim();
  const password = passwordInput.value;
  const sourceText = sourceTextInput.value.trim();
  const sourceLanguage = sourceLanguageInput.value.trim() || "auto";

  if (!backendUrl || !username || !password) {
    setStatus("Save backend URL and Basic Auth credentials first.", "error");
    return;
  }

  if (!sourceText) {
    setStatus("Select or enter text to translate.", "error");
    return;
  }

  setStatus("Translating...", "loading");
  translatedTextInput.value = "";

  try {
    const response = await fetch(backendUrl, {
      method: "POST",
      headers: {
        "Authorization": `Basic ${btoa(`${username}:${password}`)}`,
        "Content-Type": "application/json"
      },
      body: JSON.stringify({
        text: sourceText,
        sourceLanguage,
        targetLanguage: "darija"
      })
    });

    const payload = await response.json();
    if (!response.ok || !payload.success) {
      throw new Error(payload.details || payload.error || "Translation failed.");
    }

    translatedTextInput.value = payload.translatedText;
    setStatus(`Translated with ${payload.provider}.`, "success");
  } catch (error) {
    setStatus(error.message || "Could not reach the backend.", "error");
  }
}

function hasConnectionSettings() {
  return Boolean(
    backendUrlInput.value.trim() &&
    usernameInput.value.trim() &&
    passwordInput.value
  );
}

function setStatus(message, type) {
  statusBox.textContent = message;
  statusBox.className = `status ${type}`;
}

