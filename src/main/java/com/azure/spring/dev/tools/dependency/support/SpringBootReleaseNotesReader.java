package com.azure.spring.dev.tools.dependency.support;

import com.azure.spring.dev.tools.dependency.configuration.DependencyProperties;
import org.jsoup.Jsoup;
import org.jsoup.nodes.Document;
import org.springframework.web.client.RestClient;


public class SpringBootReleaseNotesReader {

    private final RestClient restClient;
    private final DependencyProperties dependencyProperties;
    static final String CONTRIBUTORS_INFO = "<h2> <g-emoji class=\"g-emoji\" alias=\"heart\" "
        + "fallback-src=\"https://github.githubassets.com/images/icons/emoji/unicode/2764.png\">  ❤️ </g-emoji> "
        + "Contributors.*";

    public SpringBootReleaseNotesReader(RestClient restClient,
                                        DependencyProperties dependencyProperties) {
        this.restClient = restClient;
        this.dependencyProperties = dependencyProperties;
    }

    public String getUrl(String version) {
        return dependencyProperties.getRelease().getReleaseNotesUrl() + version;
    }

    public String getReleaseNotes(String version) {
        String url = getUrl(version);
        String htmlContents = restClient.get().uri(url).retrieve().body(String.class);
        return convertOutputString(url, htmlContents);
    }

    String convertOutputString(String url, String htmlContents) {
        Document doc = Jsoup.parse(htmlContents);
        String releaseNotes = doc.getElementsByClass("markdown-body my-3").html();
        releaseNotes = releaseNotes.replaceAll("\n", "")
                                   .replaceAll(CONTRIBUTORS_INFO, "")
                                   .replaceAll("<h2>", "<h4>")
                                   .replaceAll("</h2>", "</h4>");
        return String.format("<details><summary>Release notes</summary><p><em>Sourced from <a "
            + "href='%s'>spring-boot releases</a>.</em></p>", url) + releaseNotes + "</details>";
    }

}
