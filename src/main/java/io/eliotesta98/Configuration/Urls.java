package io.eliotesta98.Configuration;

import com.fasterxml.jackson.annotation.JsonIgnore;
import com.fasterxml.jackson.annotation.JsonProperty;
import lombok.Getter;
import lombok.NoArgsConstructor;

import java.util.ArrayList;
import java.util.List;

@NoArgsConstructor
public class Urls {
    @JsonProperty("Url")
    private String url;

    @JsonProperty("Versions")
    private List<String> versions;

    @JsonProperty("LatestVersionUrl")
    private String latestVersionUrl;

    @JsonIgnore
    @Getter
    private List<String> urls = new ArrayList<>();

    public void constructUrls() {
        for (String version : versions) {
            urls.add(url.replace("{version}", version));
        }

        urls.add(latestVersionUrl);
    }

    public void addUrl(String version) {
        versions.add(version);
        urls.add(url.replace("{version}", version));
    }

    public void removeUrl(String version) {
        versions.remove(version);
        urls.remove(url.replace("{version}", version));
    }

    @Override
    public String toString() {
        StringBuilder result = new StringBuilder();
        result.append("\nUrl: ").append(url).append("\n");
        result.append("\nVersions:\n");
        if(versions.isEmpty()) {
            result.append("No versions found.");
        } else {
            for (String version : versions) {
                result.append(" - ").append(version).append("\n");
            }
        }
        result.append("\nLatest Version URL: ").append(latestVersionUrl).append("\n");
        result.append("\nURLs:\n");
        if(urls.isEmpty()) {
            result.append("No URLs found.");
        } else {
            for (String value : urls) {
                result.append(" - ").append(value).append("\n");
            }
        }
        return result.toString();
    }

}