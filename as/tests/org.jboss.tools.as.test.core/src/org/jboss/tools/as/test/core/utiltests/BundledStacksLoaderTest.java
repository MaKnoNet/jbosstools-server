/*******************************************************************************
 * Copyright (c) 2026 jbosstools-server fork contributors
 * This program is made available under the terms of the
 * Eclipse Public License v1.0 which accompanies this distribution,
 * and is available at http://www.eclipse.org/legal/epl-v10.html
 ******************************************************************************/
package org.jboss.tools.as.test.core.utiltests;

import static org.junit.Assert.assertNotNull;
import static org.junit.Assert.assertNull;
import static org.junit.Assert.assertTrue;

import java.io.File;
import java.io.IOException;
import java.nio.charset.StandardCharsets;
import java.nio.file.Files;
import java.util.Arrays;
import java.util.List;
import java.util.stream.Collectors;
import org.jboss.jdf.stacks.model.Stacks;
import org.jboss.tools.as.runtimes.integration.internal.BundledStacksLoader;
import org.junit.Rule;
import org.junit.Test;
import org.junit.rules.TemporaryFolder;

public class BundledStacksLoaderTest {
    @Rule
    public final TemporaryFolder folder = new TemporaryFolder();

    @Test
    public void shippedFileProvidesTheRuntimesAddedByThisFork() {
        Stacks stacks = new BundledStacksLoader().load();

        assertNotNull(stacks);
        List<String> versions = stacks.getAvailableRuntimes().stream()
                .map(runtime -> runtime.getVersion())
                .collect(Collectors.toList());
        assertTrue(versions.toString(), versions.containsAll(Arrays.asList("36.0.1.Final", "37.0.1.Final", "42.0.0.Final")));
    }

    @Test
    public void malformedFileYieldsNoStacksInsteadOfAnException() throws IOException {
        File broken = folder.newFile("broken-stacks.yaml");
        Files.write(broken.toPath(), "availableRuntimes: [ - id: unclosed".getBytes(StandardCharsets.UTF_8));

        assertNull(new BundledStacksLoader().load(broken));
    }
}
