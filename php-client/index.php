<?php
$configPath = file_exists(__DIR__ . '/config.php')
    ? __DIR__ . '/config.php'
    : __DIR__ . '/config.php.example';
$config = require $configPath;

$translation = '';
$error = '';
$responseCode = null;

$backendUrl = $_POST['backend_url'] ?? $config['backend_url'];
$username = $_POST['username'] ?? $config['default_username'];
$password = $_POST['password'] ?? $config['default_password'];
$sourceLanguage = $_POST['source_language'] ?? $config['default_source_language'];
$sourceText = $_POST['source_text'] ?? '';

if ($_SERVER['REQUEST_METHOD'] === 'POST') {
    if (trim($sourceText) === '') {
        $error = 'Please enter some text to translate.';
    } elseif (trim($username) === '' || trim($password) === '') {
        $error = 'Basic Auth username and password are required.';
    } else {
        $payload = json_encode([
            'text' => $sourceText,
            'sourceLanguage' => $sourceLanguage ?: 'auto',
            'targetLanguage' => 'darija',
        ]);

        $ch = curl_init($backendUrl);
        curl_setopt_array($ch, [
            CURLOPT_POST => true,
            CURLOPT_RETURNTRANSFER => true,
            CURLOPT_HTTPHEADER => ['Content-Type: application/json'],
            CURLOPT_POSTFIELDS => $payload,
            CURLOPT_USERPWD => $username . ':' . $password,
        ]);

        $result = curl_exec($ch);
        if ($result === false) {
            $error = 'Could not reach backend: ' . curl_error($ch);
        } else {
            $responseCode = curl_getinfo($ch, CURLINFO_RESPONSE_CODE);
            $decoded = json_decode($result, true);
            if ($responseCode >= 200 && $responseCode < 300 && !empty($decoded['success'])) {
                $translation = $decoded['translatedText'] ?? '';
            } else {
                $error = $decoded['details'] ?? $decoded['error'] ?? 'Translation failed.';
            }
        }

        curl_close($ch);
    }
}
?>
<!DOCTYPE html>
<html lang="en">
<head>
  <meta charset="UTF-8">
  <meta name="viewport" content="width=device-width, initial-scale=1.0">
  <title>Darija Translator PHP Client</title>
  <style>
    body {
      margin: 0;
      font-family: "Segoe UI", Tahoma, sans-serif;
      background: linear-gradient(135deg, #faf3e0 0%, #f3ede4 100%);
      color: #1f2933;
    }
    .container {
      max-width: 860px;
      margin: 32px auto;
      background: rgba(255, 255, 255, 0.88);
      border-radius: 24px;
      padding: 28px;
      box-shadow: 0 16px 32px rgba(31, 41, 51, 0.1);
    }
    h1 {
      margin-top: 0;
    }
    label {
      display: block;
      margin: 14px 0 8px;
      font-weight: 600;
    }
    input, textarea, button {
      width: 100%;
      font: inherit;
      padding: 12px;
      border-radius: 12px;
      border: 1px solid #d1d5db;
      box-sizing: border-box;
    }
    textarea {
      min-height: 120px;
      resize: vertical;
    }
    button {
      margin-top: 18px;
      border: none;
      background: #0c7c59;
      color: white;
      font-weight: 700;
      cursor: pointer;
    }
    .message {
      margin-top: 16px;
      padding: 12px;
      border-radius: 12px;
    }
    .error {
      background: #fee2e2;
      color: #991b1b;
    }
    .success {
      background: #dcfce7;
      color: #166534;
    }
    .grid {
      display: grid;
      gap: 14px;
      grid-template-columns: repeat(auto-fit, minmax(220px, 1fr));
    }
  </style>
</head>
<body>
  <div class="container">
    <h1>Darija Translator PHP Client</h1>
    <p>This simple PHP page sends authenticated requests to the shared Java backend.</p>

    <form method="post">
      <div class="grid">
        <div>
          <label for="backend_url">Backend URL</label>
          <input id="backend_url" name="backend_url" type="url" value="<?= htmlspecialchars($backendUrl) ?>" required>
        </div>
        <div>
          <label for="source_language">Source Language</label>
          <input id="source_language" name="source_language" type="text" value="<?= htmlspecialchars($sourceLanguage) ?>" placeholder="auto">
        </div>
        <div>
          <label for="username">Basic Auth Username</label>
          <input id="username" name="username" type="text" value="<?= htmlspecialchars($username) ?>" required>
        </div>
        <div>
          <label for="password">Basic Auth Password</label>
          <input id="password" name="password" type="password" value="<?= htmlspecialchars($password) ?>" required>
        </div>
      </div>

      <label for="source_text">Text to Translate</label>
      <textarea id="source_text" name="source_text" required><?= htmlspecialchars($sourceText) ?></textarea>

      <button type="submit">Translate to Darija</button>
    </form>

    <?php if ($error): ?>
      <div class="message error"><?= htmlspecialchars($error) ?></div>
    <?php endif; ?>

    <?php if ($translation): ?>
      <div class="message success">
        <strong>Darija Translation:</strong>
        <p><?= htmlspecialchars($translation) ?></p>
      </div>
    <?php endif; ?>

    <?php if ($responseCode): ?>
      <p>HTTP status: <?= htmlspecialchars((string) $responseCode) ?></p>
    <?php endif; ?>
  </div>
</body>
</html>
