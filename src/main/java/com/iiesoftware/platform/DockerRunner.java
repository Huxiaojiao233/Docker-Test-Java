package com.iiesoftware.platform;

import com.github.dockerjava.api.DockerClient;
import com.github.dockerjava.api.model.Frame;
import com.github.dockerjava.core.DockerClientBuilder;
import com.github.dockerjava.api.command.CreateContainerResponse;
import com.github.dockerjava.api.model.Bind;
import com.github.dockerjava.api.model.Volume;
import com.github.dockerjava.api.model.AccessMode;
import com.github.dockerjava.core.command.LogContainerResultCallback;

import java.util.concurrent.TimeUnit;

public class DockerRunner {

    private DockerClient docker;

    public DockerRunner() {
        docker = DockerClientBuilder.getInstance("unix:///var/run/docker.sock").build();
    }

    public int runTask(String imageName, String algoPath, String inputPath, String outputPath, String entryPoint) throws InterruptedException {
        Volume algoVol = new Volume("/workspace");
        Volume inputVol = new Volume("/data/input");
        Volume outputVol = new Volume("/data/output");

        CreateContainerResponse container = docker.createContainerCmd(imageName)
                .withBinds(
                        new Bind(algoPath, algoVol, AccessMode.ro),
                        new Bind(inputPath, inputVol, AccessMode.ro),
                        new Bind(outputPath, outputVol, AccessMode.rw)
                )
                .withCmd(entryPoint)
                .exec();

        String containerId = container.getId();

        docker.startContainerCmd(containerId).exec();

        // 等待容器结束
        Integer exitCode = docker.waitContainerCmd(containerId)
                .start()
                .awaitStatusCode(10, TimeUnit.MINUTES);

        docker.logContainerCmd(containerId)
                .withStdOut(true)
                .withStdErr(true)
                .exec(new LogContainerResultCallback() {
                    @Override
                    public void onNext(Frame frame) {
                        System.out.print(new String(frame.getPayload()));
                    }
                }).awaitCompletion();

        // 删除容器
        docker.removeContainerCmd(containerId).withForce(true).exec();

        System.out.println("ExitCode = " + exitCode);

        return (exitCode != null && exitCode == 0) ? 0 : 1;

    }
}