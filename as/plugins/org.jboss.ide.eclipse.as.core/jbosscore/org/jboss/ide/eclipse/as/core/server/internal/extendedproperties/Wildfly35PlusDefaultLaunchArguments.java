/*******************************************************************************
 * Copyright (c) 2026 MaKno and others.
 * This program is made available under the terms of the
 * Eclipse Public License v1.0 which accompanies this distribution,
 * and is available at http://www.eclipse.org/legal/epl-v10.html
 ******************************************************************************/
package org.jboss.ide.eclipse.as.core.server.internal.extendedproperties;

import org.eclipse.wst.server.core.IRuntime;
import org.eclipse.wst.server.core.IServer;

/**
 * Launch arguments for WildFly 35 and newer. Adds the module options which WildFly's own
 * {@code bin/common.sh} sets but the inherited WildFly 27+ arguments do not contain.
 */
public class Wildfly35PlusDefaultLaunchArguments extends JBossEAP73DefaultLaunchArguments {
    private static final String ADDITIONAL_MODULE_ARGS = " " //$NON-NLS-1$
            + String.join(
                    " ", //$NON-NLS-1$
                    "--add-exports=java.naming/com.sun.jndi.url.ldap=ALL-UNNAMED", //$NON-NLS-1$
                    "--add-exports=java.naming/com.sun.jndi.url.ldaps=ALL-UNNAMED", //$NON-NLS-1$
                    "--add-exports=jdk.naming.dns/com.sun.jndi.dns=ALL-UNNAMED", //$NON-NLS-1$
                    "--add-opens=java.base/java.net=ALL-UNNAMED", //$NON-NLS-1$
                    "--add-opens=java.base/sun.reflect.annotation=ALL-UNNAMED"); //$NON-NLS-1$

    public Wildfly35PlusDefaultLaunchArguments(IServer server) {
        super(server);
    }

    public Wildfly35PlusDefaultLaunchArguments(IRuntime runtime) {
        super(runtime);
    }

    @Override
    public String getStartDefaultVMArgs() {
        String inherited = super.getStartDefaultVMArgs();
        // The options are unknown to Java 8, which would then fail to start at all.
        if (!EapWildflyJavaVersionFlagUtil.isVmJava9(getRuntime())) {
            return inherited;
        }
        return inherited + ADDITIONAL_MODULE_ARGS;
    }
}
