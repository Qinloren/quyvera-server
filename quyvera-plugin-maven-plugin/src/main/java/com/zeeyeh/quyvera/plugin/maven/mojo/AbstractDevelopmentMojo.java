package com.zeeyeh.quyvera.plugin.maven.mojo;

import org.apache.maven.plugin.AbstractMojo;
import org.apache.maven.plugin.MojoExecutionException;
import org.apache.maven.project.MavenProject;
import org.apache.maven.plugins.annotations.Parameter;

import java.io.File;
import java.net.URL;
import java.net.URLClassLoader;
import java.nio.file.Files;
import java.nio.file.Path;
import java.util.ArrayList;
import java.util.List;

/**
 * @author Qinloren
 * @date 2026/11/18 11:14
 */
public abstract class AbstractDevelopmentMojo extends AbstractMojo {

    @Parameter(
            defaultValue = "${project}",
            readonly = true,
            required = true
    )
    protected MavenProject project;

    @Parameter(
            property = "quyvera.runtimeDirectory",
            defaultValue = "${user.home}/.quyvera/dev-runtime"
    )
    protected File runtimeDirectory;

    @Parameter(
            property = "quyvera.classesDirectory",
            defaultValue = "${project.build.outputDirectory}"
    )
    protected File classesDirectory;

    @Parameter(
            property = "quyvera.debugPort",
            defaultValue = "5005"
    )
    protected int debugPort;

    @Parameter(
            property = "quyvera.debugSuspend",
            defaultValue = "n"
    )
    protected String debugSuspend;

    protected Path getProjectDirectory() {
        return project.getBasedir().toPath().toAbsolutePath().normalize();
    }

    protected Path getClassesDirectory() {
        if (classesDirectory != null) {
            return classesDirectory.toPath().toAbsolutePath().normalize();
        }

        return getProjectDirectory()
                .resolve("target")
                .resolve("classes");
    }

    protected Path getRuntimeDirectory() {
        return runtimeDirectory.toPath().toAbsolutePath().normalize();
    }

    protected Path getPidFile() {
        return getProjectDirectory()
                .resolve("target")
                .resolve("quyvera")
                .resolve("runtime.pid");
    }

    protected void validateProject() throws MojoExecutionException {
        Path projectDir = getProjectDirectory();
        Path classesDir = getClassesDirectory();

        if (!Files.isDirectory(projectDir)) {
            throw new MojoExecutionException(
                    "Plugin project directory does not exist: " + projectDir
            );
        }

        if (!Files.isDirectory(classesDir)) {
            throw new MojoExecutionException(
                    "Plugin classes directory does not exist. Run compile first: "
                            + classesDir
            );
        }

        Path pluginJson = classesDir.resolve("plugin.json");

        if (!Files.isRegularFile(pluginJson)) {
            throw new MojoExecutionException(
                    "plugin.json not found in: " + classesDir
            );
        }

        if (debugPort < 1 || debugPort > 65535) {
            throw new MojoExecutionException(
                    "Invalid debug port: " + debugPort
            );
        }
    }

    protected List<String> buildRuntimeClasspath()
            throws MojoExecutionException {

        ClassLoader classLoader = getClass().getClassLoader();

        if (!(classLoader instanceof URLClassLoader urlClassLoader)) {
            throw new MojoExecutionException(
                    "Cannot resolve Maven plugin class realm URLs"
            );
        }

        List<String> entries = new ArrayList<>();

        for (URL url : urlClassLoader.getURLs()) {
            try {
                Path path = Path.of(url.toURI());

                if (Files.exists(path)) {
                    entries.add(path.toAbsolutePath().toString());
                }
            } catch (Exception e) {
                throw new MojoExecutionException(
                        "Failed to resolve runtime classpath: " + url,
                        e
                );
            }
        }

        if (entries.isEmpty()) {
            throw new MojoExecutionException(
                    "Development runtime classpath is empty"
            );
        }

        return entries;
    }

    protected void startRuntime(boolean debug)
            throws MojoExecutionException {

        validateProject();

        try {
            Path runtimeDir = getRuntimeDirectory();
            Path pidFile = getPidFile();

            Files.createDirectories(runtimeDir);
            Files.createDirectories(pidFile.getParent());

            if (Files.exists(pidFile)) {
                String oldPid = Files.readString(pidFile).trim();

                if (!oldPid.isEmpty()) {
                    try {
                        long pid = Long.parseLong(oldPid);

                        if (ProcessHandle.of(pid)
                                .map(ProcessHandle::isAlive)
                                .orElse(false)) {
                            throw new MojoExecutionException(
                                    "Development runtime is already running. PID: "
                                            + pid
                            );
                        }
                    } catch (NumberFormatException ignored) {
                        // Invalid stale PID file; overwrite it below.
                    }
                }

                Files.deleteIfExists(pidFile);
            }

            List<String> command = new ArrayList<>();

            command.add(getJavaExecutable());

            if (debug) {
                command.add(
                        "-agentlib:jdwp=transport=dt_socket,server=y,suspend="
                                + normalizeSuspend(debugSuspend)
                                + ",address=*:" + debugPort
                );
            }

            command.add("-Dfile.encoding=UTF-8");
            command.add("-cp");
            command.add(String.join(
                    File.pathSeparator,
                    buildRuntimeClasspath()
            ));

            command.add(
                    "com.zeeyeh.quyvera.plugin.maven.runtime.DevelopmentRuntimeMain"
            );

            command.add(getProjectDirectory().toString());
            command.add(getClassesDirectory().toString());
            command.add(runtimeDir.toString());
            command.add(pidFile.toString());
            command.add(buildPluginClasspath());

            getLog().info("Starting Quyvera Plugin Development Runtime");
            getLog().info("Project: " + getProjectDirectory());
            getLog().info("Classes: " + getClassesDirectory());
            getLog().info("Runtime: " + runtimeDir);

            if (debug) {
                getLog().info("JDWP debug port: " + debugPort);
            }

            ProcessBuilder builder = new ProcessBuilder(command);
            builder.directory(getProjectDirectory().toFile());
            builder.inheritIO();

            Process process = builder.start();

            getLog().info(
                    "Development runtime process started. PID: "
                            + process.pid()
            );

            int exitCode = process.waitFor();

            if (exitCode != 0) {
                throw new MojoExecutionException(
                        "Development runtime exited with code: " + exitCode
                );
            }

        } catch (MojoExecutionException e) {
            throw e;
        } catch (InterruptedException e) {
            Thread.currentThread().interrupt();
            throw new MojoExecutionException(
                    "Interrupted while waiting for development runtime",
                    e
            );
        } catch (Exception e) {
            throw new MojoExecutionException(
                    "Failed to start development runtime",
                    e
            );
        }
    }

    private String getJavaExecutable() {
        String executable = System.getProperty("os.name")
                .toLowerCase()
                .contains("win") ? "java.exe" : "java";

        return Path.of(
                System.getProperty("java.home"),
                "bin",
                executable
        ).toString();
    }

    private String normalizeSuspend(String value) {
        return "y".equalsIgnoreCase(value) ? "y" : "n";
    }

    protected String buildPluginClasspath() {
        return project.getArtifacts().stream()
                .filter(artifact -> artifact.getFile() != null)
                .filter(artifact ->
                        !"test".equals(artifact.getScope())
                                && !"provided".equals(artifact.getScope())
                )
                .map(artifact -> artifact.getFile().getAbsolutePath())
                .distinct()
                .collect(java.util.stream.Collectors.joining(
                        File.pathSeparator
                ));
    }
}