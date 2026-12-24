package io.eliotesta98.Configuration;

import java.io.File;
import java.io.InputStream;
import java.net.URL;
import java.nio.file.Files;
import java.nio.file.Path;
import java.nio.file.Paths;

public final class ConfigFinder {

    private static final String CONFIG_NAME = "config.yml";

    private ConfigFinder() {
    }

    public static File find() {
        // 1) config.yml nella cartella da cui lanci l'applicazione
        //    (così il jar distribuito funziona con un config accanto)
        File local = new File(CONFIG_NAME);
        if (local.isFile()) {
            return local;
        }

        // 2) config.yml nel classpath: in sviluppo è in target/classes,
        //    da lì si risale alla root del progetto (dove c'è pom.xml)
        //    e si usa la copia in src/main/resources
        try {
            URL resource = ConfigFinder.class.getResource("/" + CONFIG_NAME);
            if (resource == null) {
                throw new IllegalStateException("config.yml non trovato nel classpath");
            }

            if ("file".equals(resource.getProtocol())) {
                Path resourceFile = Paths.get(resource.toURI());
                Path projectDir = resourceFile.getParent().getParent().getParent();
                File srcConfig = projectDir.resolve("src/main/resources/" + CONFIG_NAME).toFile();
                if (srcConfig.isFile()) {
                    return srcConfig;
                }
                return resourceFile.toFile();
            }

            // 3) config.yml è dentro il jar: lo estraggo nella cartella
            //    corrente così l'app è autonoma e il config resta modificabile
            try (InputStream in = resource.openStream()) {
                Files.copy(in, local.toPath());
                return local;
            }
        } catch (Exception e) {
            throw new IllegalStateException(
                    "config.yml non trovato: mettilo accanto all'applicazione o nel progetto", e);
        }
    }
}
