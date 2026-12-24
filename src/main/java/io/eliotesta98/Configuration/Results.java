package io.eliotesta98.Configuration;

import com.fasterxml.jackson.annotation.JsonCreator;
import com.fasterxml.jackson.annotation.JsonValue;
import lombok.Getter;
import lombok.NoArgsConstructor;
import java.util.HashMap;
import java.util.List;
import java.util.Map;

@NoArgsConstructor
@Getter
public class Results {

    private Map<String, List<String>> results = new HashMap<>();

    @JsonCreator(mode = JsonCreator.Mode.DELEGATING)
    public Results(Map<String, List<String>> results) {
        this.results = results != null ? results : new HashMap<>();
    }

    @JsonValue
    public Map<String, List<String>> getResults() {
        return results;
    }

    @Override
    public String toString() {
        StringBuilder result = new StringBuilder();
        for (String key : results.keySet()) {
            result.append("\n").append(key).append(": \n");
            if(results.isEmpty()) {
                result.append("No results found.");
            } else {
                for (String value : results.get(key)) {
                    result.append(" - ").append(value).append("\n");
                }
            }
        }
        return result.toString();
    }

}
