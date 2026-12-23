package io.eliotesta98.Configuration;

import com.fasterxml.jackson.annotation.JsonIgnore;
import com.fasterxml.jackson.annotation.JsonIgnoreProperties;
import com.fasterxml.jackson.annotation.JsonProperty;
import com.fasterxml.jackson.databind.ObjectMapper;
import com.fasterxml.jackson.dataformat.yaml.YAMLFactory;
import com.fasterxml.jackson.dataformat.yaml.YAMLGenerator;
import lombok.Getter;
import lombok.NoArgsConstructor;
import lombok.ToString;
import java.io.File;
import java.io.IOException;
import java.util.HashMap;
import java.util.List;
import java.util.Map;

@ToString
@NoArgsConstructor
@JsonIgnoreProperties(ignoreUnknown = true)
public class Config {

    @JsonProperty("Urls")
    @Getter
    private Urls urls;

    @JsonProperty("Results")
    @Getter
    private Results results;

    @JsonIgnore
    private File file;

    public Config(File file) {
        this.file = file;
        load();
    }

    private void load() {
        try {
            ObjectMapper yamlMapper = new ObjectMapper(new YAMLFactory());
            Config loaded = yamlMapper.readValue(file, Config.class);
            this.urls = loaded.getUrls();
            this.urls.constructUrls();
            this.results = loaded.getResults();
        } catch (IOException e) {
            throw new RuntimeException("Unable to load config file: " + file.getAbsolutePath(), e);
        }
    }

    public void saveAsYaml(Map<String, List<String>> results) throws IOException {
        saveAsYaml(file, results);
    }

    public void saveAsYaml(File target, Map<String, List<String>> results) throws IOException {
        if(target == null) {
            target = file;
        }
        this.results = new Results(results);
        YAMLFactory yamlFactory = new YAMLFactory()
                .disable(YAMLGenerator.Feature.WRITE_DOC_START_MARKER);
        ObjectMapper objectMapper = new ObjectMapper(yamlFactory);
        objectMapper.writeValue(target, this);
    }

    public void saveCurrentState(File target) throws IOException {
        if(target == null) {
            target = file;
        }
        YAMLFactory yamlFactory = new YAMLFactory()
                .disable(YAMLGenerator.Feature.WRITE_DOC_START_MARKER);
        ObjectMapper objectMapper = new ObjectMapper(yamlFactory);
        objectMapper.writeValue(target, this);
    }
}
