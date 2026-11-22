package com.zeeyeh.quyvera.plugin.maven.mojo;

import org.apache.maven.plugin.MojoExecutionException;
import org.apache.maven.plugins.annotations.Execute;
import org.apache.maven.plugins.annotations.LifecyclePhase;
import org.apache.maven.plugins.annotations.Mojo;

/**
 * @author Qinloren
 * @date 2026/11/18 11:16
 */
@Mojo(name = "debug", threadSafe = false)
@Execute(phase = LifecyclePhase.COMPILE)
public class DebugMojo extends AbstractDevelopmentMojo {

    @Override
    public void execute() throws MojoExecutionException {
        startRuntime(true);
    }
}