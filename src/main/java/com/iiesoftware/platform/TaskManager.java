package com.iiesoftware.platform;

import java.io.File;
import java.io.FileWriter;
import java.io.IOException;
import java.text.SimpleDateFormat;
import java.util.Date;

public class TaskManager {

    private final String TASK_DIR = "tasks";

    public String createTask() {
        String taskId = new SimpleDateFormat("yyyyMMdd-HHmmss").format(new Date());
        File taskPath = new File(TASK_DIR, taskId + "/result");
        taskPath.mkdirs();

        try {
            writeStatus(taskId, "RUNNING");
        } catch (IOException e) {
            e.printStackTrace();
        }

        return taskId;
    }

    public void writeStatus(String taskId, String status) throws IOException {
        File statusFile = new File(TASK_DIR + "/" + taskId + "/status.txt");
        try (FileWriter fw = new FileWriter(statusFile)) {
            fw.write(status);
        }
    }

    public void writeLog(String taskId, String log) throws IOException {
        File logFile = new File(TASK_DIR + "/" + taskId + "/logs.txt");
        try (FileWriter fw = new FileWriter(logFile)) {
            fw.write(log);
        }
    }

    public void listTasks() {
        File dir = new File(TASK_DIR);
        for (String task : dir.list()) {
            System.out.println(task);
        }
    }
}