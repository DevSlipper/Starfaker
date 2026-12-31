package fakestar;

import java.io.*;
import java.nio.file.*;
import java.util.Properties;

final class Settings {
    private final Path file;
    int level;
    boolean enabled;
    private static final String HELP = "§7/fakestar set <0-999999> | enable | disable | reset | preview";

    Settings(Path file) {
        this.file = file;
        if (!Files.exists(file)) return;
        try (InputStream in = Files.newInputStream(file)) {
            Properties p = new Properties();
            p.load(in);
            level = parse(p.getProperty("level","0"));
            enabled = Boolean.parseBoolean(p.getProperty("enabled","false"));
        } catch (IOException | IllegalArgumentException ex) {
            System.err.println("[FakeStar] Invalid config, disabled: " + ex);
        }
    }

    private static int parse(String s) {
        if (!s.matches("[0-9]{1,6}")) throw new IllegalArgumentException();
        return Integer.parseInt(s);
    }

    // Null means this message belongs to Minecraft.
    String command(String line) {
        String[] words = line.trim().split("\\s+");
        if (!words[0].equalsIgnoreCase("/fakestar")) return null;
        if (words.length==1) return status()+"\n"+HELP;
        String action = words[1];
        if (words.length==3 && action.equalsIgnoreCase("set")) {
            try { level = parse(words[2]); }
            catch (IllegalArgumentException ex) { return "§cEnter a whole number from 0 to 999999."; }
            enabled = true;
        } else if (words.length!=2) return HELP;
        else if (action.equalsIgnoreCase("preview")) return "§7Preview "+Prestige.format(level,true);
        else if (action.equalsIgnoreCase("enable")) enabled = true;
        else if (action.equalsIgnoreCase("disable")) enabled = false;
        else if (action.equalsIgnoreCase("reset")) { enabled=false; level=0; }
        else return HELP;
        try { save(); }
        catch (IOException | SecurityException ex) {
            System.err.println("[FakeStar] Save failed: "+ex);
            return status()+"\n§cCould not save settings. Changes apply this session only.";
        }
        return status();
    }

    private String status() {
        return (enabled ? "§aEnabled " : "§7Disabled · stored ") + Prestige.format(level,true);
    }

    private void save() throws IOException {
        Files.createDirectories(file.getParent());
        Path tmp = Files.createTempFile(file.getParent(),"fakestar",".tmp");
        try {
            Properties p = new Properties();
            p.setProperty("level",Integer.toString(level));
            p.setProperty("enabled",Boolean.toString(enabled));
            try (OutputStream out = Files.newOutputStream(tmp)) { p.store(out,"FakeStar"); }
            try { Files.move(tmp,file,StandardCopyOption.REPLACE_EXISTING,StandardCopyOption.ATOMIC_MOVE); }
            catch (AtomicMoveNotSupportedException ex) { Files.move(tmp,file,StandardCopyOption.REPLACE_EXISTING); }
        } finally { Files.deleteIfExists(tmp); }
    }
}
