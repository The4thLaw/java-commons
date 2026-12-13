package org.the4thlaw.commons.utils.h2;

import static org.assertj.core.api.Assertions.assertThat;

import org.junit.jupiter.api.Test;

/**
 * Tests for {@link H2LocalUpgrader}.
 */
class H2LocalUpgraderTest {
     /**
     * Ensures that the version from the classpath is properly retrieved.
     */
    @Test
    void testVersionFromClasspath() {
        assertThat(H2LocalUpgrader.getClasspathH2Version()).isEqualTo(224);
    }
}
