import React, { useState } from "react";
import {
  ActivityIndicator,
  SafeAreaView,
  ScrollView,
  StatusBar,
  StyleSheet,
  Text,
  TextInput,
  TouchableOpacity,
  View
} from "react-native";

function toBasicAuth(username, password) {
  const chars = "ABCDEFGHIJKLMNOPQRSTUVWXYZabcdefghijklmnopqrstuvwxyz0123456789+/=";
  const input = `${username}:${password}`;
  let output = "";
  let index = 0;

  while (index < input.length) {
    const first = input.charCodeAt(index++);
    const second = input.charCodeAt(index++);
    const third = input.charCodeAt(index++);

    const enc1 = first >> 2;
    const enc2 = ((first & 3) << 4) | (second >> 4);
    let enc3 = ((second & 15) << 2) | (third >> 6);
    let enc4 = third & 63;

    if (Number.isNaN(second)) {
      enc3 = 64;
      enc4 = 64;
    } else if (Number.isNaN(third)) {
      enc4 = 64;
    }

    output +=
      chars.charAt(enc1) +
      chars.charAt(enc2) +
      chars.charAt(enc3) +
      chars.charAt(enc4);
  }

  return output;
}

export default function App() {
  const [backendUrl, setBackendUrl] = useState("http://localhost:9080/api/translate");
  const [username, setUsername] = useState("translator");
  const [password, setPassword] = useState("translator123");
  const [sourceLanguage, setSourceLanguage] = useState("auto");
  const [sourceText, setSourceText] = useState("");
  const [translatedText, setTranslatedText] = useState("");
  const [loading, setLoading] = useState(false);
  const [error, setError] = useState("");

  const translate = async () => {
    if (!sourceText.trim()) {
      setError("Please enter some text first.");
      return;
    }

    setLoading(true);
    setError("");
    setTranslatedText("");

    try {
      const response = await fetch(backendUrl, {
        method: "POST",
        headers: {
          Authorization: "Basic " + toBasicAuth(username, password),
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

      setTranslatedText(payload.translatedText);
    } catch (translationError) {
      setError(translationError.message);
    } finally {
      setLoading(false);
    }
  };

  return (
    <SafeAreaView style={styles.safeArea}>
      <StatusBar barStyle="dark-content" />
      <ScrollView contentContainerStyle={styles.container}>
        <Text style={styles.title}>Darija Translator Mobile</Text>
        <Text style={styles.subtitle}>
          Minimal React Native client for the secured Gemini-powered backend.
        </Text>

        <View style={styles.card}>
          <Text style={styles.label}>Backend URL</Text>
          <TextInput style={styles.input} value={backendUrl} onChangeText={setBackendUrl} autoCapitalize="none" />

          <Text style={styles.label}>Username</Text>
          <TextInput style={styles.input} value={username} onChangeText={setUsername} autoCapitalize="none" />

          <Text style={styles.label}>Password</Text>
          <TextInput style={styles.input} value={password} onChangeText={setPassword} secureTextEntry />

          <Text style={styles.label}>Source Language</Text>
          <TextInput style={styles.input} value={sourceLanguage} onChangeText={setSourceLanguage} autoCapitalize="none" />
        </View>

        <View style={styles.card}>
          <Text style={styles.label}>Text to Translate</Text>
          <TextInput
            style={[styles.input, styles.textarea]}
            value={sourceText}
            onChangeText={setSourceText}
            multiline
            placeholder="How are you today?"
          />

          <TouchableOpacity style={styles.button} onPress={translate} disabled={loading}>
            <Text style={styles.buttonText}>Translate to Darija</Text>
          </TouchableOpacity>

          {loading && <ActivityIndicator size="small" color="#0c7c59" style={styles.loader} />}
          {error ? <Text style={styles.error}>{error}</Text> : null}

          <Text style={styles.label}>Translated Text</Text>
          <TextInput
            style={[styles.input, styles.textarea]}
            value={translatedText}
            editable={false}
            multiline
            placeholder="Darija translation will appear here."
          />
        </View>
      </ScrollView>
    </SafeAreaView>
  );
}

const styles = StyleSheet.create({
  safeArea: {
    flex: 1,
    backgroundColor: "#f7efe3"
  },
  container: {
    padding: 20,
    gap: 18
  },
  title: {
    fontSize: 28,
    fontWeight: "700",
    color: "#123524"
  },
  subtitle: {
    fontSize: 15,
    color: "#5b6470"
  },
  card: {
    backgroundColor: "#fffaf4",
    borderRadius: 18,
    padding: 18,
    shadowColor: "#000",
    shadowOpacity: 0.08,
    shadowRadius: 12,
    shadowOffset: { width: 0, height: 6 },
    elevation: 3
  },
  label: {
    marginTop: 10,
    marginBottom: 6,
    fontWeight: "600",
    color: "#24323e"
  },
  input: {
    borderWidth: 1,
    borderColor: "#d4d7dc",
    borderRadius: 12,
    padding: 12,
    backgroundColor: "#ffffff"
  },
  textarea: {
    minHeight: 140,
    textAlignVertical: "top"
  },
  button: {
    marginTop: 18,
    backgroundColor: "#0c7c59",
    borderRadius: 12,
    paddingVertical: 14,
    alignItems: "center"
  },
  buttonText: {
    color: "#ffffff",
    fontWeight: "700"
  },
  loader: {
    marginTop: 12
  },
  error: {
    marginTop: 12,
    color: "#b91c1c"
  }
});
