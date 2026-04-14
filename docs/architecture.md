# Architecture and Folder Structure

## Gemini choices used consistently

1. Free-tier Gemini model: `gemini-2.0-flash-lite`
2. API approach: direct HTTPS REST call to `POST /v1beta/models/{model}:generateContent`
3. Required environment variables:
   - `GEMINI_API_KEY`
   - `GEMINI_MODEL` (optional override, defaults to `gemini-2.0-flash-lite`)
   - `GEMINI_API_BASE_URL` (optional override)
   - `TRANSLATOR_BASIC_AUTH_USERNAME`
   - `TRANSLATOR_BASIC_AUTH_PASSWORD`

## High-level architecture

- `backend/`: Java Maven WAR running on Open Liberty with Jakarta REST, Jakarta Security Basic Auth, CDI, JSON-B, and a provider abstraction for Gemini.
- `chrome-extension/`: Manifest V3 extension using `chrome.sidePanel` and context menu integration.
- `php-client/`: Simple server-rendered PHP client that calls the backend with Basic Auth.
- `python-client/`: CLI client using `requests`.
- `react-native-client/`: Minimal Expo-based mobile client.
- `docs/`: UML diagrams, Postman collection, architecture notes, and demo support materials.

## Folder tree

```text
Assignment Paradigms/
├── .env.example
├── .gitignore
├── README.md
├── backend/
│   ├── pom.xml
│   └── src/main/
│       ├── java/com/assignmentparadigms/darija/
│       │   ├── config/
│       │   ├── dto/
│       │   ├── exception/
│       │   ├── filter/
│       │   ├── provider/
│       │   ├── resource/
│       │   ├── security/
│       │   └── service/
│       ├── liberty/config/server.xml
│       └── webapp/WEB-INF/beans.xml
├── chrome-extension/
│   ├── background.js
│   ├── manifest.json
│   ├── sidepanel.html
│   ├── sidepanel.js
│   └── styles.css
├── php-client/
│   ├── config.php.example
│   └── index.php
├── python-client/
│   ├── requirements.txt
│   └── translate_cli.py
├── react-native-client/
│   ├── App.js
│   ├── app.json
│   ├── babel.config.js
│   └── package.json
└── docs/
    ├── architecture.md
    ├── demo-script.md
    ├── github-project-description.md
    ├── diagrams/
    │   ├── class-diagram.puml
    │   ├── deployment-diagram.puml
    │   └── sequence-diagram.puml
    └── postman/
        └── Darija-Translator.postman_collection.json
```

