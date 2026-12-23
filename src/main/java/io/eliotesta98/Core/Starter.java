package io.eliotesta98.Core;

import io.eliotesta98.Configuration.Config;
import io.eliotesta98.Configuration.FileLoader;
import java.io.IOException;
import java.util.Arrays;
import java.util.List;
import java.util.Map;

public class Starter {

    private static final String HELP_MESSAGE = """
            Usage: java Starter\s
             - <class-name>\s
             - <last-search>\s
             - <get-config>\s
             - <help>\s
             - <version <add|remove> <version-string>>""";

    public static void main(String[] args) {
        if (args.length == 0) {
            System.out.println(HELP_MESSAGE);
            return;
        }
        String firstArg = args[0];
        FileLoader fileLoader = new FileLoader(
                "C:\\Users\\Elio Testa\\Documents\\GitHub\\DocumentationFinder\\src\\main\\resources",
                "config.yml"
        );
        Config config = new Config(fileLoader.getFile());
        switch (firstArg) {
            case "last-search":
                System.out.println("Last search: " + config.getResults());
                return;
            case "get-config":
                System.out.println("Config: " + config.getUrls());
                return;
            case "help":
                System.out.println(HELP_MESSAGE);
                return;
            case "version":
                if(args.length == 1) {
                    System.out.println("Please provide the operation add or remove");
                    return;
                }
                String secondArg = args[1];
                if(args.length == 2) {
                    System.out.println("Please provide a version number.");
                    return;
                }
                String thirdArg = args[2];
                if (thirdArg == null) {
                    System.out.println("Please provide a valid version number.");
                    return;
                }
                switch (secondArg) {
                    case "add":
                        config.getUrls().addUrl(thirdArg);
                        break;
                    case "remove":
                        config.getUrls().removeUrl(thirdArg);
                        break;
                }
                try {
                    config.saveCurrentState(null);
                } catch (IOException e) {
                    throw new RuntimeException(e);
                }
                return;
            default:
                Searcher searcher = new Searcher(config, Arrays.asList(args));
                Map<String, List<String>> resume = searcher.search();
                try {
                    config.saveAsYaml(resume);
                } catch (IOException e) {
                    throw new RuntimeException(e);
                }
        }
    }
}
