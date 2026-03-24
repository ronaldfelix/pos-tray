package org.spx;

public class App {

    public static void main(String[] args) throws Exception {

        Config cfg = Config.load();
        PrintServer server = new PrintServer();
        server.start(cfg.port, cfg);

        TrayApp tray = new TrayApp(cfg, server);
        tray.start();

        System.out.println("Agente corriendo en segundo plano...");
    }
}
