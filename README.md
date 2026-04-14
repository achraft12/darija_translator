# LLM-powered RESTful Web Service for Translation to Moroccan Darija

This university mini project translates input text into Moroccan Darija through a secure Java REST backend and several client applications.

## Gemini free-tier choice

The backend is implemented with these fixed choices:

1. Free-tier model: `gemini-2.0-flash-lite`
2. API path: `POST https://generativelanguage.googleapis.com/v1beta/models/gemini-2.0-flash-lite:generateContent`
3. Required secret: `GEMINI_API_KEY`

Why this choice:

- It satisfies the requirement to use the Google Gemini Developer API with a normal Google AI Studio API key.
- It keeps the implementation on a low-cost Flash/Lite path instead of a Pro model.
- The provider is isolated behind `TranslationProvider`, so another provider can be added later without changing the REST API.

## Architecture summary

- Backend: Java 17 + Maven + Open Liberty + Jakarta REST + Jakarta Security Basic Auth
- LLM provider: `TranslationProvider` interface with `GeminiTranslationProvider`
- Browser client: Chrome extension using Manifest V3 and `chrome.sidePanel`
- Other clients: PHP page, Python CLI, React Native app
- Documentation: README, Postman collection, PlantUML diagrams, demo script

The full tree is documented in [docs/architecture.md](/C:/Users/achra/Documents/Assignment%20Paradigms/docs/architecture.md).

## Backend API

### Base URL

`http://localhost:9080/api`

### Endpoints

- `GET /health`
- `POST /translate`

### Authentication

`POST /translate` is protected by Basic Authentication.

Default development credentials:

- Username: `translator`
- Password: `translator123`

Override them with these environment variables before starting the backend:

- `TRANSLATOR_BASIC_AUTH_USERNAME`
- `TRANSLATOR_BASIC_AUTH_PASSWORD`

### Request example

```json
{
  "text": "How are you today?",
  "sourceLanguage": "en",
  "targetLanguage": "darija"
}
```

### Success response example

```json
{
  "success": true,
  "sourceText": "How are you today?",
  "translatedText": "Kidayr lyoum?",
  "sourceLanguage": "en",
  "targetLanguage": "darija",
  "provider": "gemini"
}
```

### Error response example

```json
{
  "success": false,
  "error": "Invalid request",
  "details": "Text must not be empty."
}
```

## How to create the Gemini API key

1. Go to Google AI Studio.
2. Sign in with your Google account.
3. Create an API key for the Gemini Developer API.
4. Export the key as `GEMINI_API_KEY`.

PowerShell example:

```powershell
$env:GEMINI_API_KEY="your-key-here"
$env:TRANSLATOR_BASIC_AUTH_USERNAME="translator"
$env:TRANSLATOR_BASIC_AUTH_PASSWORD="translator123"
```

Notes:

- The project uses the free tier only.
- Free-tier limits depend on Google's current rate limits and quotas.
- If the quota is exceeded, the backend returns a clean error response.

## Running the backend

From the `backend/` folder:

```powershell
mvn clean package
mvn liberty:run
```

Then test:

```powershell
curl http://localhost:9080/api/health
```

Protected translation request:

```powershell
curl -X POST "http://localhost:9080/api/translate" `
  -H "Authorization: Basic dHJhbnNsYXRvcjp0cmFuc2xhdG9yMTIz" `
  -H "Content-Type: application/json" `
  -d "{\"text\":\"How are you today?\",\"sourceLanguage\":\"en\",\"targetLanguage\":\"darija\"}"
```

If you prefer a plain username and password with `curl.exe`:

```powershell
curl.exe -u translator:translator123 -X POST "http://localhost:9080/api/translate" `
  -H "Content-Type: application/json" `
  -d "{\"text\":\"Welcome to the university project demo\",\"sourceLanguage\":\"en\",\"targetLanguage\":\"darija\"}"
```

## Postman and Thunder Client

- Import [docs/postman/Darija-Translator.postman_collection.json](/C:/Users/achra/Documents/Assignment%20Paradigms/docs/postman/Darija-Translator.postman_collection.json)
- Set:
  - `baseUrl = http://localhost:9080/api`
  - `username = translator`
  - `password = translator123`

## Running the Chrome extension

1. Open `chrome://extensions`
2. Enable Developer mode
3. Click Load unpacked
4. Select the folder [chrome-extension](/C:/Users/achra/Documents/Assignment%20Paradigms/chrome-extension)
5. Open any webpage, select text, right-click, and choose `Translate to Darija`
6. Save the backend URL and Basic Auth credentials in the side panel once

Optional features included:

- Automatic selected-text capture
- Side panel display
- Read aloud using Web Speech API
- Copy result button
- Loading and error states

## Running the PHP client

From the `php-client/` folder:

```powershell
php -S localhost:8081
```

Then open:

`http://localhost:8081`

The client file is [php-client/index.php](/C:/Users/achra/Documents/Assignment%20Paradigms/php-client/index.php).

## Running the Python client

From the `python-client/` folder:

```powershell
python -m venv .venv
.venv\Scripts\activate
pip install -r requirements.txt
python translate_cli.py --text "This project uses Gemini free tier"
```

## Running the React Native client

From the `react-native-client/` folder:

```powershell
npm install
npm start
```

Important note for mobile testing:

- Android emulator should usually call the local backend through `http://10.0.2.2:9080/api/translate`
- iOS simulator can use `http://localhost:9080/api/translate`
- A physical device must use your computer's LAN IP instead of `localhost`

Main app file: [react-native-client/App.js](/C:/Users/achra/Documents/Assignment%20Paradigms/react-native-client/App.js)

## PlantUML diagrams

- [Class Diagram](/C:/Users/achra/Documents/Assignment%20Paradigms/docs/diagrams/class-diagram.puml)
- [Deployment Diagram](/C:/Users/achra/Documents/Assignment%20Paradigms/docs/diagrams/deployment-diagram.puml)
- [Sequence Diagram](/C:/Users/achra/Documents/Assignment%20Paradigms/docs/diagrams/sequence-diagram.puml)

## Main backend files

- [TranslatorResource.java](/C:/Users/achra/Documents/Assignment%20Paradigms/backend/src/main/java/com/assignmentparadigms/darija/resource/TranslatorResource.java)
- [TranslationService.java](/C:/Users/achra/Documents/Assignment%20Paradigms/backend/src/main/java/com/assignmentparadigms/darija/service/TranslationService.java)
- [TranslationProvider.java](/C:/Users/achra/Documents/Assignment%20Paradigms/backend/src/main/java/com/assignmentparadigms/darija/provider/TranslationProvider.java)
- [GeminiTranslationProvider.java](/C:/Users/achra/Documents/Assignment%20Paradigms/backend/src/main/java/com/assignmentparadigms/darija/provider/GeminiTranslationProvider.java)
- [ApplicationIdentityStore.java](/C:/Users/achra/Documents/Assignment%20Paradigms/backend/src/main/java/com/assignmentparadigms/darija/security/ApplicationIdentityStore.java)
- [GlobalExceptionMapper.java](/C:/Users/achra/Documents/Assignment%20Paradigms/backend/src/main/java/com/assignmentparadigms/darija/exception/GlobalExceptionMapper.java)

## 5-minute demo walkthrough

Use [docs/demo-script.md](/C:/Users/achra/Documents/Assignment%20Paradigms/docs/demo-script.md) for the live presentation.

Fastest demo path:

1. Show `/api/health`
2. Show one `curl` or Postman call to `/api/translate`
3. Demonstrate the Chrome extension side panel
4. Demonstrate the Python CLI or PHP client
5. End with the deployment diagram and class diagram

## Free-tier note

This project is designed for the Google Gemini Developer API free tier, but actual model availability, quotas, and rate limits depend on Google's current platform policies.

