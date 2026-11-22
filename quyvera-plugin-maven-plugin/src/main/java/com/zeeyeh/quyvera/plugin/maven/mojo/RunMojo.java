package com.zeeyeh.quyvera.plugin.maven.mojo;

import org.apache.maven.plugin.MojoExecutionException;
import org.apache.maven.plugins.annotations.Execute;
import org.apache.maven.plugins.annotations.LifecyclePhase;
import org.apache.maven.plugins.annotations.Mojo;

/**
 * @author Qinloren
 * @date 2026/11/17 22:01
 */
@Mojo(name = "run", threadSafe = false)
@Execute(phase = LifecyclePhase.COMPILE)
public class RunMojo extends AbstractDevelopmentMojo {

    @Override
    public void execute() throws MojoExecutionException {
        startRuntime(false);
    }
}
