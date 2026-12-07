import javax.sound.sampled.*;
import javax.swing.*;
import java.io.File;
import java.io.IOException;

public class AudioHandler {
    private Clip backgroundClip;

    public AudioHandler() {
        try {
            AudioInputStream stream = AudioSystem.getAudioInputStream(
                    new File("assets/music/startmusic.wav"));
            backgroundClip = AudioSystem.getClip();
            backgroundClip.open(stream);
            // Döngüsel çalması için:
            backgroundClip.loop(Clip.LOOP_CONTINUOUSLY);
            backgroundClip.stop();
        } catch (UnsupportedAudioFileException | LineUnavailableException | IOException e) {
            JOptionPane.showMessageDialog(null, "Background audio yüklenemedi: " + e.getMessage());
        }
    }

    public void playBackground() {
        if (backgroundClip != null) {
            if (backgroundClip.getFramePosition() == backgroundClip.getFrameLength()) {
                backgroundClip.setFramePosition(0);
            }
            backgroundClip.start();
        }
    }

    public void stopBackground() {
        if (backgroundClip != null && backgroundClip.isRunning()) {
            backgroundClip.stop();
        }
    }

    public void playEffect(String relativePath) {
        new Thread(() -> {
            try {
                AudioInputStream effectStream = AudioSystem.getAudioInputStream(new File(relativePath));
                Clip effectClip = AudioSystem.getClip();
                effectClip.open(effectStream);
                effectClip.start();
                effectClip.addLineListener(event -> {
                    if (event.getType() == LineEvent.Type.STOP) {
                        effectClip.close();
                    }
                });
            } catch (UnsupportedAudioFileException | LineUnavailableException | IOException e) {
                SwingUtilities.invokeLater(() ->
                        JOptionPane.showMessageDialog(null, "Effect audio yüklenemedi: " + e.getMessage())
                );
            }
        }).start();
    }
}
