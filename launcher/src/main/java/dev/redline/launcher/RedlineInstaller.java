package dev.redline.launcher;

import javax.swing.*;
import javax.swing.border.EmptyBorder;
import java.awt.*;
import java.io.IOException;
import java.nio.file.Files;
import java.nio.file.Path;
import java.nio.file.StandardCopyOption;

public final class RedlineInstaller {
    private static final Color BG = new Color(22, 23, 34);
    private static final Color PANEL = new Color(34, 35, 50);
    private static final Color ACCENT = new Color(155, 114, 255);

    private final JFrame frame = new JFrame("REDLINE CLIENT Installer");
    private final JTextField gameDir = new JTextField(defaultGameDir(), 28);
    private final JTextField modJar = new JTextField("", 28);
    private final JLabel status = new JLabel("Выбери собранный REDLINE .jar и папку .minecraft.");

    public static void main(String[] args) {
        SwingUtilities.invokeLater(() -> new RedlineInstaller().show());
    }

    private void show() {
        frame.setDefaultCloseOperation(WindowConstants.EXIT_ON_CLOSE);
        frame.setSize(620, 340);
        frame.setLocationRelativeTo(null);
        frame.setResizable(false);

        JPanel root = new JPanel();
        root.setBackground(BG);
        root.setBorder(new EmptyBorder(22, 24, 22, 24));
        root.setLayout(new BoxLayout(root, BoxLayout.Y_AXIS));

        JLabel title = new JLabel("REDLINE CLIENT");
        title.setForeground(Color.WHITE);
        title.setFont(new Font(Font.SANS_SERIF, Font.BOLD, 24));

        JLabel subtitle = new JLabel("Windows installer • Minecraft 1.21.11 • Fabric");
        subtitle.setForeground(new Color(190, 186, 207));

        JPanel gamePanel = pathRow(gameDir, "Папка игры", "Выбрать папку", true);
        JPanel jarPanel = pathRow(modJar, "Файл мода", "Выбрать JAR", false);

        JButton install = new JButton("УСТАНОВИТЬ В MODS");
        install.setBackground(ACCENT);
        install.setForeground(Color.WHITE);
        install.setFocusPainted(false);
        install.addActionListener(e -> installMod());

        status.setForeground(new Color(205, 201, 220));

        root.add(title);
        root.add(Box.createVerticalStrut(5));
        root.add(subtitle);
        root.add(Box.createVerticalStrut(18));
        root.add(gamePanel);
        root.add(Box.createVerticalStrut(10));
        root.add(jarPanel);
        root.add(Box.createVerticalStrut(16));
        root.add(install);
        root.add(Box.createVerticalStrut(12));
        root.add(status);

        frame.setContentPane(root);
        frame.setVisible(true);
    }

    private JPanel pathRow(JTextField field, String label, String buttonText, boolean directory) {
        JPanel wrapper = new JPanel(new BorderLayout(8, 4));
        wrapper.setBackground(BG);
        JLabel caption = new JLabel(label);
        caption.setForeground(new Color(220, 216, 233));
        wrapper.add(caption, BorderLayout.NORTH);

        JPanel row = new JPanel(new BorderLayout(8, 0));
        row.setBackground(PANEL);
        row.setBorder(new EmptyBorder(9, 9, 9, 9));
        row.add(field, BorderLayout.CENTER);

        JButton browse = new JButton(buttonText);
        browse.addActionListener(e -> choosePath(directory));
        row.add(browse, BorderLayout.EAST);
        wrapper.add(row, BorderLayout.CENTER);
        return wrapper;
    }

    private void choosePath(boolean directory) {
        JFileChooser chooser = new JFileChooser(directory ? gameDir.getText() : null);
        chooser.setFileSelectionMode(directory ? JFileChooser.DIRECTORIES_ONLY : JFileChooser.FILES_ONLY);
        if (!directory) {
            chooser.setFileFilter(new javax.swing.filechooser.FileNameExtensionFilter("REDLINE mod (*.jar)", "jar"));
        }
        if (chooser.showOpenDialog(frame) == JFileChooser.APPROVE_OPTION) {
            if (directory) gameDir.setText(chooser.getSelectedFile().getAbsolutePath());
            else modJar.setText(chooser.getSelectedFile().getAbsolutePath());
        }
    }

    private void installMod() {
        try {
            Path source = Path.of(modJar.getText().trim());
            Path game = Path.of(gameDir.getText().trim());
            if (!Files.isRegularFile(source) || !source.getFileName().toString().toLowerCase().endsWith(".jar")) {
                status.setText("Укажи существующий JAR-файл мода.");
                return;
            }
            if (!Files.isDirectory(game)) {
                status.setText("Папка игры не найдена. Проверь путь .minecraft.");
                return;
            }
            Path mods = game.resolve("mods");
            Files.createDirectories(mods);
            Path destination = mods.resolve(source.getFileName());
            Files.copy(source, destination, StandardCopyOption.REPLACE_EXISTING);
            status.setText("Установлено: " + destination);
        } catch (IOException | RuntimeException exception) {
            status.setText("Ошибка установки: " + exception.getMessage());
        }
    }

    private static String defaultGameDir() {
        String appData = System.getenv("APPDATA");
        return appData == null ? "" : Path.of(appData, ".minecraft").toString();
    }
}
