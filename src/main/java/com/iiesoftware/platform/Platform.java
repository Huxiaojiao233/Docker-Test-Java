package com.iiesoftware.platform;

import java.io.IOException;
import java.io.File;


public class Platform {

    public static void main(String[] args) throws InterruptedException, IOException {
        if (args.length < 1) {
            printUsage();
            return;
        }

        String cmd = args[0];
        TaskManager taskManager = new TaskManager();

        switch (cmd) {
            case "run":
                if (args.length < 3) {
                    System.out.println("Usage: run <algorithm> <dataset>");
                    return;
                }
                String algo = args[1];
                String data = args[2];

                String taskId = taskManager.createTask();
                DockerRunner runner = new DockerRunner();

                String algoPath = new File("algorithms/" + algo).getAbsolutePath();
                String inputPath = new File("datasets/" + data).getAbsolutePath();
                String outputPath = new File("tasks/" + taskId + "/result").getAbsolutePath();

                int code = runner.runTask("algo-runner:1.0", algoPath, inputPath, outputPath, "main.py");

                if (code == 0) {
                    taskManager.writeStatus(taskId, "SUCCESS");
                } else {
                    taskManager.writeStatus(taskId, "FAILED");
                }

                System.out.println("Task finished: " + taskId);
                break;

            case "list":
                taskManager.listTasks();
                break;

            default:
                printUsage();
        }
    }

    private static void printUsage() {
        System.out.println("Usage:");
        System.out.println("java Platform run <algorithm> <dataset>");
        System.out.println("java Platform list");
    }
}