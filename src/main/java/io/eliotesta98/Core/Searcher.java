package io.eliotesta98.Core;

import io.eliotesta98.Configuration.Config;
import io.eliotesta98.seleniumutils.SeleniumDriver;
import org.openqa.selenium.JavascriptExecutor;
import org.openqa.selenium.WebDriver;

import java.net.URL;
import java.util.*;

public class Searcher {

    private static final List<String> JAVADOC_INDEXES = List.of(
            "index-all.html",
            "allclasses-frame.html",
            "allclasses-noframe.html"
    );

    private final Config config;
    private final List<String> whatSearch;

    public Searcher(Config config, List<String> whatSearch) {
        this.config = config;
        List<String> stripped = new ArrayList<>();
        for (String search : whatSearch) {
            search = search.strip();
            int lastDot = search.lastIndexOf('.');
            if (lastDot > 0) {
                String tail = search.substring(lastDot + 1);
                if (!tail.isEmpty() && Character.isLowerCase(tail.charAt(0))) {
                    stripped.add(search.substring(0, lastDot) + ":" + tail);
                    continue;
                }
            }
            stripped.add(search);
        }
        this.whatSearch = stripped;
    }

    public Map<String, List<String>> search() {
        SeleniumDriver seleniumDriver = new SeleniumDriver(false, 5);
        Map<String, List<String>> resume = new HashMap<>();
        try {
            for (String versionUrl : config.getUrls().getUrls()) {
                for (String search : whatSearch) {
                    resume.putIfAbsent(search, new ArrayList<>());
                    int colonIndex = search.indexOf(':');
                    String className = colonIndex >= 0 ? search.substring(0, colonIndex) : search;
                    String methodName = colonIndex >= 0 ? search.substring(colonIndex + 1) : null;

                    List<String> classPages = findClassPages(seleniumDriver, versionUrl, className);
                    if (classPages.isEmpty() && methodName == null) {
                        int lastDot = className.lastIndexOf('.');
                        if (lastDot > 0) {
                            List<String> parentPages = findClassPages(
                                    seleniumDriver, versionUrl, className.substring(0, lastDot));
                            if (!parentPages.isEmpty()) {
                                classPages = parentPages;
                                methodName = className.substring(lastDot + 1);
                            }
                        }
                    }
                    if (classPages.isEmpty()) {
                        System.out.println("Class '" + className + "' NOT found on " + versionUrl);
                        continue;
                    }

                    List<String> matches = methodName == null
                            ? classPages
                            : findMethodAnchors(seleniumDriver, classPages, methodName);
                    if (matches.isEmpty()) {
                        System.out.println("Method '" + methodName + "' NOT found on " + versionUrl);
                        continue;
                    }
                    resume.get(search).addAll(matches);
                    for (String match : matches) {
                        System.out.println("Found '" + search + "' on " + match);
                    }
                }
            }
        } finally {
            seleniumDriver.close();
            if (resume.isEmpty()) {
                System.out.println("Class '" + whatSearch + "' NOT found on any version");
            } else {
                for (String found : resume.keySet()) {
                    System.out.println("Class '" + found + "' found on: ");
                    for (String match : resume.get(found)) {
                        System.out.println(" - " + match);
                    }
                }
            }
        }
        return resume;
    }

    private List<String> findClassPages(SeleniumDriver seleniumDriver, String versionUrl, String whatSearch) {
        String rootUrl = ensureTrailingSlash(versionUrl);
        Set<String> candidates = new LinkedHashSet<>();

        for (String index : JAVADOC_INDEXES) {
            String indexUrl = resolveUrl(rootUrl, index);
            if (indexUrl != null) {
                candidates.addAll(collectMatchingLinks(seleniumDriver, indexUrl, rootUrl, whatSearch));
            }
        }

        List<String> matches = new ArrayList<>();
        for (String candidate : candidates) {
            if (isMatchingClassPage(candidate, rootUrl, whatSearch)) {
                matches.add(candidate);
            }
        }
        return matches;
    }

    private List<String> findMethodAnchors(SeleniumDriver seleniumDriver, List<String> classPages, String methodName) {
        Set<String> matches = new LinkedHashSet<>();
        String needle = methodName.toLowerCase(Locale.ROOT);

        for (String classPage : classPages) {
            seleniumDriver.open(null, classPage);

            WebDriver driver = seleniumDriver.getDriver();
            Object result = ((JavascriptExecutor) driver).executeScript(
                    "return Array.from(document.querySelectorAll('a[href*=\"#\"]')).map(a => a.getAttribute('href'));"
            );
            if (!(result instanceof List<?> hrefs)) {
                continue;
            }

            for (Object item : hrefs) {
                String href = item == null ? "" : item.toString();
                int hashIndex = href.indexOf('#');
                if (hashIndex < 0) {
                    continue;
                }
                String fragment = href.substring(hashIndex + 1);
                int parenIndex = fragment.indexOf('(');
                int dashIndex = fragment.indexOf('-');
                String anchorName;
                if (parenIndex >= 0 && (dashIndex < 0 || parenIndex < dashIndex)) {
                    anchorName = fragment.substring(0, parenIndex);
                } else if (dashIndex > 0) {
                    anchorName = fragment.substring(0, dashIndex);
                } else {
                    anchorName = fragment;
                }
                if (!anchorName.toLowerCase(Locale.ROOT).contains(needle)) {
                    continue;
                }
                String base = href.substring(0, hashIndex);
                String resolved = base.isBlank() ? classPage : resolveUrl(classPage, base);
                if (resolved != null) {
                    matches.add(resolved + "#" + fragment);
                }
            }
        }
        return new ArrayList<>(matches);
    }

    private List<String> collectMatchingLinks(SeleniumDriver seleniumDriver, String pageUrl, String rootUrl, String whatSearch) {
        seleniumDriver.open(null, pageUrl);

        WebDriver driver = seleniumDriver.getDriver();
        Object result = ((JavascriptExecutor) driver).executeScript(
                "return Array.from(document.querySelectorAll('a[href]')).map(a => ({"
                        + "text: a.innerText.trim(),"
                        + "href: a.getAttribute('href')"
                        + "}));"
        );
        if (!(result instanceof List<?> links)) {
            return List.of();
        }

        List<String> matches = new ArrayList<>();
        for (Object item : links) {
            if (!(item instanceof Map<?, ?> link)) {
                continue;
            }
            Object textValue = link.get("text");
            Object hrefValue = link.get("href");
            String text = textValue == null ? null : textValue.toString();
            String href = hrefValue == null ? null : hrefValue.toString();
            if (!isPotentialMatch(text, href, whatSearch)) {
                continue;
            }

            String absoluteUrl = resolveUrl(pageUrl, href);
            if (absoluteUrl != null && absoluteUrl.startsWith(rootUrl)) {
                matches.add(absoluteUrl);
            }
        }
        return matches;
    }

    private boolean isPotentialMatch(String linkText, String href, String whatSearch) {
        String text = linkText == null ? "" : linkText.strip();
        String simpleName = getSimpleName(whatSearch);
        String hrefName = getFileName(href);

        return text.equals(whatSearch)
                || text.equals(simpleName)
                || hrefName.equals(whatSearch)
                || hrefName.equals(simpleName)
                || (whatSearch.contains(".")
                && (text.endsWith("." + simpleName) || hrefName.endsWith("." + simpleName)));
    }

    private boolean isMatchingClassPage(String pageUrl, String rootUrl, String whatSearch) {
        if (!pageUrl.startsWith(rootUrl)) {
            return false;
        }

        String relativePath = pageUrl.substring(rootUrl.length());
        if (!relativePath.endsWith(".html")) {
            return false;
        }

        String pathWithoutExtension = relativePath.substring(0, relativePath.length() - ".html".length());
        int lastSlash = pathWithoutExtension.lastIndexOf('/');
        String fileName = lastSlash >= 0
                ? pathWithoutExtension.substring(lastSlash + 1)
                : pathWithoutExtension;
        String packagePath = lastSlash >= 0
                ? pathWithoutExtension.substring(0, lastSlash)
                : "";
        if (isUsagePage(packagePath)) {
            return false;
        }
        String packageName = packagePath.replace('/', '.');
        String qualifiedName = packageName.isEmpty() ? fileName : packageName + "." + fileName;

        if (!whatSearch.contains(".")) {
            return fileName.equals(whatSearch);
        }
        return qualifiedName.equals(whatSearch)
                || qualifiedName.endsWith("." + whatSearch)
                || fileName.equals(whatSearch);
    }

    private boolean isUsagePage(String packagePath) {
        for (String segment : packagePath.split("/")) {
            if (segment.equals("class-use") || segment.equals("package-use")) {
                return true;
            }
        }
        return false;
    }

    private String getSimpleName(String className) {
        int lastDot = className.lastIndexOf('.');
        return lastDot >= 0 ? className.substring(lastDot + 1) : className;
    }

    private String getFileName(String url) {
        if (url == null || url.isBlank()) {
            return "";
        }

        String path = url;
        int queryIndex = path.indexOf('?');
        if (queryIndex >= 0) {
            path = path.substring(0, queryIndex);
        }
        int fragmentIndex = path.indexOf('#');
        if (fragmentIndex >= 0) {
            path = path.substring(0, fragmentIndex);
        }

        int slashIndex = path.lastIndexOf('/');
        String fileName = slashIndex >= 0 ? path.substring(slashIndex + 1) : path;
        if (fileName.endsWith(".html")) {
            fileName = fileName.substring(0, fileName.length() - ".html".length());
        }
        return fileName;
    }

    private static String ensureTrailingSlash(String url) {
        return url.endsWith("/") ? url : url + "/";
    }

    private static String resolveUrl(String base, String src) {
        try {
            URL resolved = new URL(new URL(base), src);
            String protocol = resolved.getProtocol();
            if (!"http".equalsIgnoreCase(protocol) && !"https".equalsIgnoreCase(protocol)) {
                return null;
            }
            return resolved.getProtocol() + "://" + resolved.getAuthority() + resolved.getPath();
        } catch (Exception e) {
            return null;
        }
    }
}
