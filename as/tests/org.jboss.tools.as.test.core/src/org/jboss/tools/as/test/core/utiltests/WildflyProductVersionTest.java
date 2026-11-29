/*******************************************************************************
 * Copyright (c) 2026 jbosstools-server fork contributors
 * This program is made available under the terms of the
 * Eclipse Public License v1.0 which accompanies this distribution,
 * and is available at http://www.eclipse.org/legal/epl-v10.html
 ******************************************************************************/
package org.jboss.tools.as.test.core.utiltests;

import static org.junit.Assert.assertEquals;
import static org.junit.Assert.assertNull;
import static org.junit.Assert.assertTrue;

import java.io.File;
import java.io.IOException;
import java.io.OutputStream;
import java.nio.file.Files;
import java.nio.file.Path;
import java.nio.file.StandardCopyOption;
import java.util.jar.Attributes;
import java.util.jar.JarOutputStream;
import java.util.jar.Manifest;
import java.util.stream.Stream;
import org.jboss.ide.eclipse.as.core.server.bean.JBossServerType;
import org.jboss.ide.eclipse.as.core.server.bean.ServerBeanLoader;
import org.jboss.ide.eclipse.as.core.server.bean.ServerBeanTypeWildfly10Plus.ServerBeanTypeWildfly10PlusCondition;
import org.jboss.ide.eclipse.as.core.util.IJBossToolingConstants;
import org.jboss.tools.as.test.core.internal.utils.ServerCreationTestUtils;
import org.junit.Rule;
import org.junit.Test;
import org.junit.rules.TemporaryFolder;

public class WildflyProductVersionTest {
    private static final String PRODUCT_SLOT = "modules/system/layers/base/org/jboss/as/product/main";
    private static final String RELEASE_VERSION_KEY = "JBoss-Product-Release-Version";

    @Rule
    public final TemporaryFolder temporaryFolder = new TemporaryFolder();

    @Test
    public void versionWithOneDigitMajorIsRejected() {
        assertNull(matchAgainstWildfly10("8.1.0.GA"));
    }

    @Test
    public void tooShortOrUnreadableVersionIsRejected() {
        assertNull(matchAgainstWildfly10(""));
        assertNull(matchAgainstWildfly10("10"));
        assertNull(matchAgainstWildfly10("unknown"));
    }

    @Test
    public void twoDigitVersionStillMatchesItsServerType() {
        assertEquals("10.1.0.Final", matchAgainstWildfly10("10.1.0.Final"));
    }

    @Test
    public void productVersionIsReadFromModuleJarWithoutUnpackedManifest() throws IOException {
        File server = copyOfMockServer(IJBossToolingConstants.SERVER_WILDFLY_380);
        File slot = new File(server, PRODUCT_SLOT);
        File unpackedManifest = new File(slot, "dir/META-INF/manifest.mf");
        assertTrue(unpackedManifest.delete());
        writeProductJar(new File(slot, "product-conf.jar"), "38.0.1.Final");

        ServerBeanLoader loader = new ServerBeanLoader(server);

        assertEquals(JBossServerType.WILDFLY380, loader.getServerType());
        assertEquals("38.0.1.Final", loader.getFullServerVersion());
    }

    /** The mock layouts are shared between tests, so a test which changes one works on a copy. */
    private File copyOfMockServer(String serverType) throws IOException {
        Path source = ServerCreationTestUtils.createMockServerLayout(serverType).toPath();
        Path target = temporaryFolder.newFolder(serverType).toPath();
        try (Stream<Path> paths = Files.walk(source)) {
            for (Path path : (Iterable<Path>) paths::iterator) {
                Files.copy(path, target.resolve(source.relativize(path)), StandardCopyOption.REPLACE_EXISTING);
            }
        }
        return target.toFile();
    }

    private static String matchAgainstWildfly10(String version) {
        return ServerBeanTypeWildfly10PlusCondition.getFullVersionWildFly10Impl(
                version, "10.0", IJBossToolingConstants.SERVER_WILDFLY_100);
    }

    private static void writeProductJar(File jar, String version) throws IOException {
        Manifest manifest = new Manifest();
        manifest.getMainAttributes().put(Attributes.Name.MANIFEST_VERSION, "1.0");
        manifest.getMainAttributes().putValue(RELEASE_VERSION_KEY, version);
        try (OutputStream file = Files.newOutputStream(jar.toPath());
                JarOutputStream content = new JarOutputStream(file, manifest)) {
            content.finish();
        }
    }
}
