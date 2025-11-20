import com.sun.speech.freetts.Voice;
import com.sun.speech.freetts.VoiceManager;

public class TTSManager {
    private Voice voice;
    private boolean initialized = false;

    public TTSManager() {
        initializeTTS();
    }

    private void initializeTTS() {
        try {
            System.setProperty("freetts.voices", "com.sun.speech.freetts.en.us.cmu_us_kal.KevinVoiceDirectory");
            
            VoiceManager voiceManager = VoiceManager.getInstance();
            voice = voiceManager.getVoice("kevin16");
            
            if (voice == null) {
                System.err.println("Cannot find voice: kevin16");
                return;
            }
            
            voice.allocate();
            initialized = true;
            System.out.println("TTS initialized successfully with voice: " + voice.getName());
            
        } catch (Exception e) {
            System.err.println("Error initializing TTS: " + e.getMessage());
            e.printStackTrace();
        }
    }

    public void speak(String text) {
        if (!initialized || voice == null) {
            System.err.println("TTS not initialized. Cannot speak: " + text);
            return;
        }
        
        try {
            voice.speak(text);
        } catch (Exception e) {
            System.err.println("Error speaking text: " + e.getMessage());
        }
    }

    public void speakWithDelay(String text, int delayMs) {
        speak(text);
        try {
            Thread.sleep(delayMs);
        } catch (InterruptedException e) {
            Thread.currentThread().interrupt();
        }
    }

    public void cleanup() {
        if (voice != null) {
            voice.deallocate();
        }
    }

    public boolean isInitialized() {
        return initialized;
    }
}