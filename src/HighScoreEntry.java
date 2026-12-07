import java.io.*;
import java.util.ArrayList;

public class HighScoreEntry implements Serializable {
    public final String playerName;
    public final int scoreValue;

    public HighScoreEntry(String name, int score) {
        this.playerName = name;
        this.scoreValue = score;
    }

    @Override
    public String toString() {
        return "Name: " + playerName + ", Score: " + scoreValue;
    }

    public static void save(HighScoreEntry entry) throws IOException {
        File f = new File("scores.txt");
        boolean first = !f.exists();
        ObjectOutputStream oos;
        if (first) {
            oos = new ObjectOutputStream(new FileOutputStream("scores.txt", true));
        } else {
            oos = new ObjectOutputStream(new FileOutputStream("scores.txt", true)) {
                @Override
                protected void writeStreamHeader() throws IOException {
                    reset();
                }
            };
        }
        oos.writeObject(entry);
        oos.close();
    }

    public static ArrayList<HighScoreEntry> loadAll() throws IOException, ClassNotFoundException {
        ArrayList<HighScoreEntry> list = new ArrayList<>();
        File f = new File("scores.txt");
        if (!f.exists()) return list;

        ObjectInputStream ois = new ObjectInputStream(new FileInputStream(f));
        try {
            HighScoreEntry e;
            while ((e = (HighScoreEntry) ois.readObject()) != null) {
                list.add(e);
            }
        } catch (EOFException ignored) {
        }
        ois.close();
        return list;
    }
}
