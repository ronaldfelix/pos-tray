package org.spx;

import java.awt.*;
import javax.swing.JOptionPane;

public class TrayApp {

    private final Config config;
    private final PrintServer server;

    public TrayApp(Config config, PrintServer server) {
        this.config = config;
        this.server = server;
    }

    public void start() throws Exception {

        if (!SystemTray.isSupported()) {
            System.err.println("El system tray no está soportado.");
            return;
        }

        SystemTray tray = SystemTray.getSystemTray();
        Image img = Toolkit.getDefaultToolkit().createImage("icon.png");

        PopupMenu menu = new PopupMenu();

        MenuItem confHost = new MenuItem("Configurar Host");
        MenuItem confPort = new MenuItem("Configurar Puerto");
        MenuItem confKey = new MenuItem("Configurar Clave");
        MenuItem exit = new MenuItem("Salir");

        confHost.addActionListener(e -> {
            String h = JOptionPane.showInputDialog("Host permitido:", config.host);
            if (h != null && !h.isBlank()) {
                config.host = h.trim();
                config.save();
            }
        });

        confPort.addActionListener(e -> {
            String p = JOptionPane.showInputDialog("Puerto:", config.port);
            if (p != null) {
                config.port = Integer.parseInt(p);
                config.save();
                try { server.start(config.port, config); } catch (Exception ex) {}
            }
        });

        confKey.addActionListener(e -> {
            String k = JOptionPane.showInputDialog("Clave API:", config.apiKey);
            if (k != null) {
                config.apiKey = k.trim();
                config.save();
            }
        });

        exit.addActionListener(e -> {
            server.stop();
            System.exit(0);
        });

        menu.add(confHost);
        menu.add(confPort);
        menu.add(confKey);
        menu.addSeparator();
        menu.add(exit);

        TrayIcon icon = new TrayIcon(img, "PrinterAgent", menu);
        icon.setImageAutoSize(true);

        tray.add(icon);
    }
}
