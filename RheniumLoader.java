import javax.swing.*;
import javax.swing.border.EmptyBorder;
import java.awt.*;
import java.nio.file.*;
import java.io.*;
import java.security.MessageDigest;
import java.util.HexFormat;
import java.util.zip.ZipFile;

public final class RheniumLoader {
    static final String MOD = "rhenium-client-1.0.2.jar";
    static final String HASH = "b6f66e750fc1f998bb681dd533a53e1e6f6389fae0e55719c20a5f47c525233b";
    static final Color BG = new Color(17, 20, 35), FG = new Color(226, 230, 249);
    static Path defaultPath() {
        String app = System.getenv("APPDATA");
        Path home = Path.of(System.getProperty("user.home"));
        if (app != null) return Path.of(app, ".minecraft");
        if (System.getProperty("os.name").contains("Mac")) return home.resolve("Library/Application Support/minecraft");
        return home.resolve(".minecraft");
    }
    static boolean compatible(String v) {
        if (!v.matches("[0-9]{1,6}\\.[0-9]{1,6}\\.[0-9]{1,6}")) return false;
        String[] p = v.split("\\.");
        int a = Integer.parseInt(p[0]), b = Integer.parseInt(p[1]), c = Integer.parseInt(p[2]);
        return a > 0 || b > 19 || (b == 19 && c >= 3);
    }
    static String sha(byte[] b) throws Exception {
        return HexFormat.of().formatHex(MessageDigest.getInstance("SHA-256").digest(b));
    }
    static byte[] payload() throws Exception {
        try (InputStream in = RheniumLoader.class.getResourceAsStream("/payload/" + MOD)) {
            byte[] data = in != null ? in.readAllBytes() : Files.readAllBytes(Path.of(MOD));
            if (!sha(data).equals(HASH)) throw new IOException("Payload checksum mismatch.");
            return data;
        }
    }
    static Path install(Path root, String fabric) throws Exception {
        if (!compatible(fabric)) throw new IOException("Fabric Loader 0.19.3 or newer is required.");
        root = root.toAbsolutePath().normalize();
        if (!Files.isDirectory(root)) throw new IOException("Select an existing Minecraft instance folder.");
        if (root.getFileName() != null && !root.getFileName().toString().equals("mods")) {
            if (Files.isDirectory(root.resolve("minecraft"))) root = root.resolve("minecraft");
            else if (Files.isDirectory(root.resolve(".minecraft"))) root = root.resolve(".minecraft");
            root = root.resolve("mods");
        }
        byte[] data = payload();
        Files.createDirectories(root);
        Path dest = root.resolve(MOD);
        if (Files.isSymbolicLink(dest)) throw new IOException("Destination is a symbolic link; installation stopped.");
        try (var files = Files.list(root)) {
            for (Path f : files.filter(p -> p.toString().endsWith(".jar")).toList()) {
                if (f.equals(dest)) continue;
                try (ZipFile z = new ZipFile(f.toFile())) {
                    var entry = z.getEntry("fabric.mod.json");
                    if (entry == null) continue;
                    try (var in = z.getInputStream(entry)) {
                        String meta = new String(in.readNBytes(65536), java.nio.charset.StandardCharsets.UTF_8);
                        if (meta.matches("(?s).*\\\"id\\\"\\s*:\\s*\\\"sound_finder\\\".*"))
                            throw new IOException("Another Rhenium/Sound Finder mod is installed: " + f.getFileName());
                    }
                } catch (java.util.zip.ZipException e) { /* Unrelated invalid archive. */ }
            }
        }
        if (Files.exists(dest)) {
            if (sha(Files.readAllBytes(dest)).equals(HASH)) return dest;
            throw new IOException("Different file already exists; no files were overwritten.");
        }
        Files.copy(new ByteArrayInputStream(data), dest);
        return dest;
    }
    static void gui() {
        JFrame frame = new JFrame("Rhenium Loader | Base build");
        frame.setDefaultCloseOperation(JFrame.EXIT_ON_CLOSE);
        JPanel panel = new JPanel(); panel.setBackground(BG);
        panel.setBorder(new EmptyBorder(25, 28, 25, 28));
        panel.setLayout(new BoxLayout(panel, BoxLayout.Y_AXIS));
        JLabel title = new JLabel("RHENIUM  /  LOADER"); title.setForeground(new Color(164, 151, 255));
        title.setFont(new Font("SansSerif", Font.BOLD, 25)); panel.add(title);
        JLabel status = new JLabel("Base 1.0.2 · Minecraft 1.21.11 · Java 21"); status.setForeground(FG); panel.add(status);
        panel.add(Box.createVerticalStrut(18));
        JLabel p = new JLabel("Minecraft instance or mods folder"); p.setForeground(FG); panel.add(p);
        JTextField path = new JTextField(defaultPath().toString()); panel.add(path);
        JButton browse = new JButton("Browse..."); panel.add(browse);
        browse.addActionListener(e -> { JFileChooser fc = new JFileChooser(path.getText()); fc.setFileSelectionMode(JFileChooser.DIRECTORIES_ONLY); if (fc.showOpenDialog(frame) == JFileChooser.APPROVE_OPTION) path.setText(fc.getSelectedFile().getAbsolutePath()); });
        panel.add(Box.createVerticalStrut(12));
        JLabel fl = new JLabel("Installed Fabric Loader version (minimum 0.19.3)"); fl.setForeground(FG); panel.add(fl);
        JComboBox<String> fabric = new JComboBox<>(new String[]{"0.19.3"}); fabric.setEditable(true); panel.add(fabric);
        JCheckBox confirm = new JCheckBox("Fabric 1.21.11 and Fabric API are already installed"); confirm.setOpaque(false); confirm.setForeground(FG); panel.add(confirm);
        JLabel note = new JLabel("Offline installer: installs the original base mod only."); note.setForeground(FG); panel.add(note);
        panel.add(Box.createVerticalStrut(14));
        JButton go = new JButton("Install Rhenium"); go.setEnabled(false); panel.add(go);
        confirm.addActionListener(e -> go.setEnabled(confirm.isSelected()));
        go.addActionListener(e -> { try { Path out = install(Path.of(path.getText().trim()), String.valueOf(fabric.getEditor().getItem()).trim()); JOptionPane.showMessageDialog(frame, "Installed or already present:\n" + out + "\nOpen Minecraft with Fabric and press Right Shift."); } catch (Exception ex) { JOptionPane.showMessageDialog(frame, ex.getMessage(), "Installation stopped", JOptionPane.ERROR_MESSAGE); } });
        frame.setContentPane(panel); frame.setSize(610, 340); frame.setLocationRelativeTo(null); frame.setVisible(true);
    }
    public static void main(String[] args) throws Exception {
        if (args.length == 3 && args[0].equals("--install")) { System.out.println(install(Path.of(args[1]), args[2])); return; }
        if (args.length != 0) throw new IllegalArgumentException("Usage: java -jar Rhenium-Loader.jar [--install <instance> <fabric-loader-version>]");
        SwingUtilities.invokeLater(RheniumLoader::gui);
    }
}
