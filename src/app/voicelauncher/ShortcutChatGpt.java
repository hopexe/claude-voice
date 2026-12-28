package app.voicelauncher;

/** The ChatGPT entry in the "Launch Shortcut" list. */
public class ShortcutChatGpt extends Shortcut {
    @Override Class<?> target() { return LaunchChatGpt.class; }
    @Override VoiceApp app() { return VoiceApp.CHATGPT; }
    @Override int icon() { return R.drawable.icon_chatgpt; }
}
