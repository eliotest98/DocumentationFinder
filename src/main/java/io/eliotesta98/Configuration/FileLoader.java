package io.eliotesta98.Configuration;

import lombok.Getter;
import lombok.Setter;
import java.io.File;

@Getter
@Setter
public class FileLoader {

    private String path;
    private String configName;
    private File file;

    public FileLoader(String path, String configName) {
        this.path = path;
        this.configName = configName;
        this.file = new File(path, configName);
    }

}
