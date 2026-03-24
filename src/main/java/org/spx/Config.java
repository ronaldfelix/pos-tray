package org.spx;

import com.fasterxml.jackson.databind.ObjectMapper;
import java.io.File;

public class Config {
    public String host = "localhost";
    public int port = 18000;
    public String apiKey = "1234";

    private static final String FILE = "config.json";

    public static Config load() {   
        try {
            File f = new File(FILE);
            if (!f.exists()) {
                Config c = new Config();
                c.save();
                return c;
            }
            return new ObjectMapper().readValue(f, Config.class);

        } catch (Exception e) {
            e.printStackTrace();
            return new Config();
        }
    }

    public void save() {
        try {
            new ObjectMapper()
                    .writerWithDefaultPrettyPrinter()
                    .writeValue(new File(FILE), this);
        } catch (Exception e) {
            e.printStackTrace();
        }
    }
}
