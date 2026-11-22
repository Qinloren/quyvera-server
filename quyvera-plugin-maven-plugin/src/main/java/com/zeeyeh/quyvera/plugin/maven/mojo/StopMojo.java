package com.zeeyeh.quyvera.plugin.maven.mojo;

import org.apache.maven.plugin.AbstractMojo;
import org.apache.maven.plugin.MojoExecutionException;
import org.apache.maven.plugins.annotations.Mojo;
import org.apache.maven.plugins.annotations.Parameter;

import java.nio.file.Files;
import java.nio.file.Path;
import java.time.Duration;
import java.util.concurrent.TimeUnit;

/**
 * @author Qinloren
 * @date 2026/11/18 11:18
 */
@Mojo(name = "stop", threadSafe = true)
public class StopMojo extends AbstractMojo {

    @Parameter(
            defaultValue = "${project}",
            readonly = true,
            required = true
    )
    private org.apache.maven.project.MavenProject project;

    @Override
    public void execute() throws MojoExecutionException {
        Path pidFile = project.getBasedir()
                .toPath()
                .resolve("target")
                .resolve("quyvera")
                .resolve("runtime.pid");

        if (!Files.isRegularFile(pidFile)) {
            getLog().info("Development runtime is not running.");
            return;
        }

        try {
            String value = Files.readString(pidFile).trim();

            if (value.isEmpty()) {
                Files.deleteIfExists(pidFile);
                return;
            }

            long pid = Long.parseLong(value);

            ProcessHandle process = ProcessHandle.of(pid).orElse(null);

            if (process == null || !process.isAlive()) {
                Files.deleteIfExists(pidFile);
                getLog().info("Development runtime is already stopped.");
                return;
            }

            getLog().info("Stopping development runtime. PID: " + pid);

            process.destroy();

            boolean stopped = process.onExit()
                    .get(Duration.ofSeconds(10).toMillis(),
                            TimeUnit.MILLISECONDS) != null;

            if (!stopped && process.isAlive()) {
                process.destroyForcibly();
            }

            getLog().info("Development runtime stopped.");

        } catch (Exception e) {
            throw new MojoExecutionException(
                    "Failed to stop development runtime",
                    e
            );
        }
    }
}