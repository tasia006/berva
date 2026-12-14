# Berva 💧✨

**It's nearly impossible to quit AI today, but you can stay aware and control your impact privately with Berva.
Small limits add up.**

Berva is a Kotlin Multiplatform mobile application (iOS/Android) that allows to track AI water impact. Powered by the [EcoLogits](https://ecologits.ai/) methodology, it allows to set a daily water limit and build more mindful AI habits.

## Demo



https://github.com/user-attachments/assets/32a06e7d-765c-4f7d-af2e-4aec56e25358



## Key Features

- **In-App AI Chat:** Browse and chat with AI directly inside a WebView.
- **Zero Chat Storage:** Raw conversation text is never saved — only meta metrics (token count, response speed, AI model name, and estimated water usage) stay on your device.
- **Daily Control:** Set a custom daily water limit to keep your usage intentional.
- **Progress Charts:** Track your daily consumption against your goal over time.

## How It Works

1. **WebView & JS** You use the AI chat web page inside Berva's WebView while the script observes the response in the browser context.
2. **In-Memory Calculations:** Once generation finishes, tokens are counted locally with `tiktoken` and converted into an estimated water volume using `EcoLogits` formulas.
3. **Local Persistence:** The text is discarded immediately, and only the resulting metrics are written to the local database.

## Tech Stack

- **Architecture:** Kotlin Multiplatform (KMP)
- **UI:** Jetpack Compose 
- **Target Platforms:** Android + iOS
- **Local Storage:** Room DB
- **Mathematical Apparatus:** [EcoLogits](https://github.com/genai-impact/ecologits) methodology
- **Tokenization:** [tiktoken](https://github.com/openai/tiktoken) (for ChatGPT only)

## Current status

### What Works
- ChatGPT response tracking via WebView JS injection
- Token count, response speed, and water consumption estimation
- Local database storage for anonymized usage metrics
- Daily water limit configuration
- Progress charts and daily goal tracking

### In Progress / Not Ready Yet
- **Android WebView** is not set up to handle microphone input and "share" button press
- **iOS Support:** Shared KMP structure is in place, but the native iOS (`WKWebView`) implementation is not ready yet
- **Local DB data import and export** are not implemented yet
- **Switching between Color Themes** is in progress of implementation (see feature/theme-switcher branch) and currently works unstable
- **DeepSeek & Gemini:** Response parsing scripts for these providers are not implemented yet

## Known Issues & Troubleshooting

- **WebView won't open giving white screen with "ERR_UNKNOWN_URL_SCHEME"**
- **What to do:** try clearing the cache. If it doesn't help try to clear app's data or reinstall the app
- **Google won't let me log into my account saying browser was marked as unsafe**
- **What to do:** just try to log in again. Usually the problem is gone with the second try, but it can also take you some more attempts

## Credits & Acknowledgments

- **[EcoLogits](https://github.com/genai-impact/ecologits)** by GenAI Impact — for open-source methodology and research on the environmental footprint of generative AI.
- **[tiktoken](https://github.com/openai/tiktoken)** by OpenAI — for local BPE tokenization.
- **Icons** sourced via [Iconify](https://iconify.design/):
    - *Streamline* (`streamline-ultimate:google-analytics-logo-bold`, `streamline:ai-edit-spark-remix`) — licensed under [CC BY 4.0](https://creativecommons.org/licenses/by/4.0/) (adapted in size and color)
    - *selfh.st* (`selfhst:deepseek-dark`) — licensed under [CC BY 4.0](https://creativecommons.org/licenses/by/4.0/) (adapted in size and color)
    - *Microsoft Corporation* / Fluent UI System Icons (`fluent:settings-48-filled`) — MIT
    - *Arturo Wibawa* / Akar Icons (`akar-icons:chevron-left`) — MIT
    - *thesvg.org* / theSVG Color (`thesvg-color:openai-chatgpt`) — MIT

## Disclaimer

This is an independent open-source project and is **not affiliated with, endorsed by, or connected to OpenAI (ChatGPT), DeepSeek, or Google (Gemini)** in any way. All product names, logos, and trademarks are the property of their respective owners and are used solely to identify the third-party web services accessed through the WebView.
