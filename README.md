# Unofficial fork: Server Tools with WildFly 35+ and 38+

> This is an **unofficial** community fork of
> [jbosstools/jbosstools-server](https://github.com/jbosstools/jbosstools-server).
> It is not provided, endorsed or supported by Red Hat or the JBoss Tools project.
> JBoss and WildFly are names of their respective owners.

## What this fork adds

- Server types **WildFly 35+** (project facets up to Java 21) and **WildFly 38+** (up to Java 25);
  both need Java 17 or newer
- WildFly 36.0.1, 37.0.1 and 42.0.0 for the *Download Runtimes* dialog (bundled list
  `stacks/additional-stacks.yaml`, in addition to the external JBoss stacks list)
- Version detection for installations that ship the product manifest only inside a jar (e.g. WildFly 42)
- All features of the update site are versioned **3.100.x** (server adapter, archives) or
  **1.100.x** (JMX, Tomcat runtimes, launch bar) to tell them apart from the original
- Because the server types WildFly 35+ and 38+ exist now, entries of the external JBoss stacks
  list for these types can appear in *Download Runtimes* as well

Tried by hand with Eclipse 4.41 (2026-09) and WildFly 42.0.0 on Windows: create, start, deploy, debug.

Automated tests (Windows, Java 21, 2026-11-28), compared with the original project:

- Unit tests and the integration tests `as.itests` and `management.itests`: no test case that
  passes in the original fails in this fork. Both projects have failing cases in this setup.
- Some of the failing cases exist only in this fork. In the unit tests these are the
  `ServerDefaultLaunchArgsTest` cases for WildFly 35+ and 38+. On Windows this test also fails
  for WildFly 24 and 27, in the original too: it expects `/` in a path of the remote start
  command, which contains `\` there. The integration tests add cases for WildFly 35+ and 38+
  which fail here, for example because these servers are not installed in the expected place.
- WildFly 38+ adapter against a copy of WildFly 42.0.0: the tests for version detection and server
  setup pass. The tests that need a running server fail in this setup (Java 8 is missing, no
  connection to the server), so start and deployment are **not** covered by automated tests.
- The integration tests have not run against a WildFly 35+ server.
- The Tomcat tests and the UI tests have not been run.

## Prerequisites

This update site replaces the Server Tools only (server adapter, archives, JMX, Tomcat runtimes
and launch bar). They require parts of
[JBoss Tools](https://github.com/jbosstools) that this site does **not** contain (Foundation,
Runtime, Stacks, Common and Usage bundles). Install the original JBoss Tools server adapter first,
so that these parts are already present. Installing into an Eclipse without them has not been tried.

## Install from the update site

In Eclipse choose *Help > Install New Software... > Add...* and enter
`https://maknonet.github.io/jbosstools-server/`.
**Uncheck "Contact all update sites during install to find required software"** and review the
*Install Details* page before finishing; otherwise Eclipse may update unrelated platform parts.
Back up your Eclipse installation first.

The features of this fork show the provider *Unofficial fork (not Red Hat)* and the version
**3.100.x** or **1.100.x**.

## Return to the original project

Because these versions are higher than the version numbers of the original, Eclipse does not offer an
original release as an update while its version is lower. To switch back:

1. Open *Help > About Eclipse > Installation Details*, select the features of the provider
   *Unofficial fork (not Red Hat)*
   and choose *Uninstall...*.
2. Restart Eclipse and install the original server adapter again.

Servers of the types WildFly 35+ and 38+ only work afterwards if the installed original provides
the same server types. This way back has not been tried.

## Build and publish

Requires Java 21 and Maven 3.9:

    mvn clean verify -DskipTests -DskipITests

The integration tests (`-DskipITests=false`) need paths without spaces. They download WildFly 24,
26 and 27, but not 35+ or 38+. To test those, point the build at **copies** of installations
(the tests start the server and deploy into it). Use two different directories: a WildFly 35, 36
or 37 for the 35+ server type and a WildFly 38 or newer for the 38+ server type. If both
properties name the same directory, only one of the two types is tested.

    -Djbosstools.test.jboss.home.35.0=<path of 35 to 37> -Djbosstools.test.jboss.home.38.0=<path of 38 or newer>

The update site is created in `site/target/repository`. A push to `main` builds it without running
tests and publishes it to GitHub Pages (`.github/workflows/publish_update_site.yml`). Pushes that
change only `.github/` or Markdown files do not publish.

## Changes of the original project

Every Monday `.github/workflows/check_upstream.yml` looks for new commits in the original project
and reports them in an issue of this fork. It does not merge or publish anything. GitHub pauses
scheduled workflows after 60 days without repository activity.

## License

The sources keep the license stated in their headers: mostly the Eclipse Public License,
some files the LGPL or the Apache License.

---

The following is the README of the original project.

# The Server Tools project

## Summary

Server Tools provide the JBoss Server Adapter for Eclipse WTP, project archive tooling and JMX views.

## Install

_Server Tools_ is part of [JBoss Tools](http://jboss.org/tools) from
which it can be [downloaded and installed](http://jboss.org/tools/download)
on its own or together with the full JBoss Tools distribution.

## Get the code

The easiest way to get started with the code is to [create your own fork](http://help.github.com/forking/), 
and then clone your fork:

    $ git clone git@github.com:<you>/jbosstools-server.git
    $ cd jbosstools-server
    $ git remote add upstream git://github.com/jbosstools/jbosstools-server.git
	
At any time, you can pull changes from the upstream and merge them onto your master:

    $ git checkout master               # switches to the 'master' branch
    $ git pull upstream master          # fetches all 'upstream' changes and merges 'upstream/master' onto your 'master' branch
    $ git push origin                   # pushes all the updates to your fork, which should be in-sync with 'upstream'

The general idea is to keep your 'master' branch in-sync with the
'upstream/master'.

## Building Server Tools

To build _Server Tools_ requires specific versions of Java (1.8) and
+Maven (3.1+). See this [link](https://github.com/jbosstools/jbosstools-devdoc/blob/master/building/build_from_commandline.adoc) for more information on how to setup, run and configure build.

Unit and integration tests for Server Tools (such as org.jboss.tools.as.management.itests) require the following path to Java 7 Home folder be defined via commandline:

	mvn verify -Djbosstools.test.jre.8=/path/to/jre8

If not defined, you'll get this error:

	junit.framework.AssertionFailedError: Java Home 
	provided by the jbosstools.test.jre.8 system property does not exist.

This command will run the build, including tests and integration tests:

    $ mvn clean verify -Djbosstools.test.jre.8=/path/to/jre8

If you want to run the build and run unit tests, but not integration tests, you can run:

    $ mvn clean verify -DskipITests -Djbosstools.test.jre.8=/path/to/jre8

If you just want to check if things compile/build, and run no tests at all, you can run:

	$ mvn clean verify -DskipTests

But *do not* push changes without having the new and existing unit tests pass!
 
## Contribute fixes and features

_Server Tools_ is open source, and we welcome anybody that wants to
participate and contribute!

If you want to fix a bug or make any changes, please log an issue in
the [JBoss Tools JIRA](https://issues.redhat.com/browse/JBIDE)
describing the bug or new feature and give it a component type of
`JBossAS/server`. Then we highly recommend making the changes on a
topic branch named with the JIRA issue number. For example, this
command creates a branch for the JBIDE-1234 issue:

	$ git checkout -b jbide-1234

After you're happy with your changes and a full build (with unit
tests) runs successfully, commit your changes on your topic branch
(with good comments). Then it's time to check for any recent changes
that were made in the official repository:

	$ git checkout master               # switches to the 'master' branch
	$ git pull upstream master          # fetches all 'upstream' changes and merges 'upstream/master' onto your 'master' branch
	$ git checkout jbide-1234           # switches to your topic branch
	$ git rebase master                 # reapplies your changes on top of the latest in master
	                                      (i.e., the latest from master will be the new base for your changes)

If the pull grabbed a lot of changes, you should rerun your build with
tests enabled to make sure your changes are still good.

You can then push your topic branch and its changes into your public fork repository:

	$ git push origin jbide-1234         # pushes your topic branch into your public fork of Server Tools

And then [generate a pull-request](http://help.github.com/pull-requests/) where we can
review the proposed changes, comment on them, discuss them with you,
and if everything is good merge the changes right into the official
repository.
