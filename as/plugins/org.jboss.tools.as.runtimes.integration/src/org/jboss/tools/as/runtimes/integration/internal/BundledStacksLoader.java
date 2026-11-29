/*******************************************************************************
 * Copyright (c) 2026 MaKno and others.
 * This program is made available under the terms of the
 * Eclipse Public License v1.0 which accompanies this distribution,
 * and is available at http://www.eclipse.org/legal/epl-v10.html
 ******************************************************************************/
package org.jboss.tools.as.runtimes.integration.internal;

import java.io.File;
import java.io.IOException;
import java.net.URL;
import org.eclipse.core.runtime.FileLocator;
import org.eclipse.core.runtime.IPath;
import org.eclipse.core.runtime.IStatus;
import org.eclipse.core.runtime.Path;
import org.eclipse.core.runtime.Platform;
import org.eclipse.core.runtime.Status;
import org.jboss.jdf.stacks.model.Stacks;
import org.jboss.tools.stacks.core.model.StacksManager;
import org.osgi.framework.Bundle;
import org.osgi.framework.FrameworkUtil;

/**
 * Reads the stacks file shipped with this bundle. It adds downloadable runtimes which the public
 * stacks files lack, and replaces public entries having the same id.
 *
 * <p>Stateless and therefore thread safe.
 */
public class BundledStacksLoader extends StacksManager {
    private static final IPath BUNDLED_STACKS = new Path("stacks/additional-stacks.yaml"); //$NON-NLS-1$

    /**
     * @return the bundled stacks, or {@code null} if they cannot be read. The reason is logged.
     */
    public Stacks load() {
        Bundle bundle = FrameworkUtil.getBundle(BundledStacksLoader.class);
        URL entry = FileLocator.find(bundle, BUNDLED_STACKS, null);
        if (entry == null) {
            log("Missing bundled file " + BUNDLED_STACKS, null); //$NON-NLS-1$
            return null;
        }
        try {
            return load(new File(FileLocator.toFileURL(entry).getPath()));
        } catch (IOException e) {
            log("Cannot locate bundled file " + BUNDLED_STACKS, e); //$NON-NLS-1$
            return null;
        }
    }

    /**
     * @return the stacks of the given file, or {@code null}. Nothing is logged if the argument is
     *     {@code null} or the file does not exist. If an existing file cannot be read or parsed, the
     *     reason is logged.
     */
    public Stacks load(File stacksFile) {
        try {
            return getStacksFromFile(stacksFile);
        } catch (IOException | RuntimeException e) {
            // The YAML parser reports malformed content with unchecked exceptions. Letting them
            // pass would also hide the runtimes of the public stacks files.
            log("Cannot read stacks file " + stacksFile, e); //$NON-NLS-1$
            return null;
        }
    }

    private static void log(String message, Exception cause) {
        Bundle bundle = FrameworkUtil.getBundle(BundledStacksLoader.class);
        Platform.getLog(bundle).log(new Status(IStatus.ERROR, bundle.getSymbolicName(), message, cause));
    }
}
