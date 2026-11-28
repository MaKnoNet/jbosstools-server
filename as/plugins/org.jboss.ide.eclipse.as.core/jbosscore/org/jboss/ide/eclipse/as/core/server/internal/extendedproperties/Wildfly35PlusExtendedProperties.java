/*******************************************************************************
 * Copyright (c) 2026 MaKno and others.
 * This program is made available under the terms of the
 * Eclipse Public License v1.0 which accompanies this distribution,
 * and is available at http://www.eclipse.org/legal/epl-v10.html
 ******************************************************************************/
package org.jboss.ide.eclipse.as.core.server.internal.extendedproperties;

import org.eclipse.core.runtime.IAdaptable;
import org.eclipse.jdt.launching.JavaRuntime;
import org.eclipse.jdt.launching.environments.IExecutionEnvironment;
import org.jboss.ide.eclipse.as.core.server.IDefaultLaunchArguments;

/**
 * Server properties of the WildFly 35+ and 38+ adapters. They behave like WildFly 27+, but require
 * Java 17 and open additional JDK packages on startup.
 */
public class Wildfly35PlusExtendedProperties extends JBossEAP80ExtendedProperties {
    private static final String MINIMUM_EXECUTION_ENVIRONMENT = "JavaSE-17"; // $NON-NLS-1$

    public Wildfly35PlusExtendedProperties(IAdaptable adaptable, String runtimeTypeVersion) {
        super(adaptable, runtimeTypeVersion);
    }

    @Override
    public IExecutionEnvironment getDefaultExecutionEnvironment() {
        return JavaRuntime.getExecutionEnvironmentsManager().getEnvironment(MINIMUM_EXECUTION_ENVIRONMENT);
    }

    @Override
    public IDefaultLaunchArguments getDefaultLaunchArguments() {
        if (server != null) {
            return new Wildfly35PlusDefaultLaunchArguments(server);
        }
        return new Wildfly35PlusDefaultLaunchArguments(runtime);
    }
}
