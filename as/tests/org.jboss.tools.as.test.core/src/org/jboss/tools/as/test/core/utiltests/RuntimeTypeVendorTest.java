/*******************************************************************************
 * Copyright (c) 2026 jbosstools-server fork contributors
 * This program is made available under the terms of the
 * Eclipse Public License v1.0 which accompanies this distribution,
 * and is available at http://www.eclipse.org/legal/epl-v10.html
 ******************************************************************************/
package org.jboss.tools.as.test.core.utiltests;

import static org.junit.Assert.assertEquals;
import static org.junit.Assert.assertFalse;

import java.util.ArrayList;
import java.util.List;
import org.eclipse.wst.server.core.IRuntimeType;
import org.eclipse.wst.server.core.ServerCore;
import org.junit.Test;

/**
 * The vendor of a runtime type is the category under which the server wizards list it. It describes
 * the server, not the provider of this plug-in. The UI test framework selects types by it.
 */
public class RuntimeTypeVendorTest {
    private static final String WILDFLY_RUNTIME_TYPE_PREFIX = "org.jboss.ide.eclipse.as.runtime.wildfly.";
    private static final String WILDFLY_VENDOR = "JBoss Community";

    @Test
    public void wildflyRuntimeTypesKeepTheVendorOfTheServer() {
        List<IRuntimeType> wildflyTypes = wildflyRuntimeTypes();

        assertFalse(wildflyTypes.isEmpty());
        for (IRuntimeType type : wildflyTypes) {
            assertEquals(type.getId(), WILDFLY_VENDOR, type.getVendor());
        }
    }

    private static List<IRuntimeType> wildflyRuntimeTypes() {
        List<IRuntimeType> result = new ArrayList<>();
        for (IRuntimeType type : ServerCore.getRuntimeTypes()) {
            if (type.getId().startsWith(WILDFLY_RUNTIME_TYPE_PREFIX)) {
                result.add(type);
            }
        }
        return result;
    }
}
