// Copyright (c) Microsoft Corporation. All rights reserved.
// Licensed under the MIT License.

package com.azure.spring.dev.tools.dependency.support;

import org.junit.jupiter.api.Assertions;
import org.junit.jupiter.api.Test;

class SpringBootReleaseNotesReaderTest {
    private final String releaseNotesUrl = "https://github.com/spring-projects/spring-boot/releases/tag/v2.7.0";
    private final SpringBootReleaseNotesReader springBootReleaseNotesReader =
        new SpringBootReleaseNotesReader(null, null);

    @Test
    void testConvertOutputString() {
        String htmlContents = "<div class=\"markdown-body my-3\"><h2>Bug Fixes</h2>\n"
            + "<ul><li>Keep &amp; parse this fix</li></ul></div>";
        String releaseNotesContents = springBootReleaseNotesReader.convertOutputString(releaseNotesUrl, htmlContents);

        Assertions.assertEquals(1, releaseNotesContents.trim().split("\n").length);
        Assertions.assertEquals(-1, releaseNotesContents.indexOf("h2"));
        Assertions.assertTrue(releaseNotesContents.contains("<h4>Bug Fixes</h4>"));
        Assertions.assertTrue(releaseNotesContents.contains("<li>Keep &amp; parse this fix</li>"));
        Assertions.assertNotEquals(-1, releaseNotesContents.indexOf(releaseNotesUrl));
        Assertions.assertTrue(releaseNotesContents.startsWith("<details><summary>Release notes</summary>"));
        Assertions.assertTrue(releaseNotesContents.endsWith("</details>"));
    }
}
