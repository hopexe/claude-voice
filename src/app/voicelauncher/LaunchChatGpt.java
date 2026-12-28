package app.voicelauncher;

/** Starts the pinned ChatGPT shortcut. */
public class LaunchChatGpt extends Launch {
    @Override VoiceApp app() { return VoiceApp.CHATGPT; }
}
