package com.qorix.taskmanager.domain;

import com.qorix.taskmanager.models.Task;

import java.io.IOException;
import java.io.OutputStream;
import java.io.OutputStreamWriter;
import java.text.SimpleDateFormat;
import java.util.List;
import java.util.Locale;

public final class CsvExporter {

    private static final String HEADER =
            "ID,Название,Описание,Услуга,Исполнитель,Клиент,Срок,Прогресс,Статус\n";

    private CsvExporter() {
    }

    public static String escapeField(String value) {
        if (value == null) {
            return "";
        }
        if (value.contains(",") || value.contains("\"") || value.contains("\n")) {
            return "\"" + value.replace("\"", "\"\"") + "\"";
        }
        return value;
    }

    public static void writeTasks(OutputStream outputStream, List<Task> tasks) throws IOException {
        SimpleDateFormat dateFormat = new SimpleDateFormat("dd.MM.yyyy", Locale.getDefault());
        OutputStreamWriter writer = new OutputStreamWriter(outputStream, "UTF-8");
        writer.append(HEADER);
        for (Task task : tasks) {
            writer.append(escapeField(task.getId())).append(",")
                    .append(escapeField(task.getTitle())).append(",")
                    .append(escapeField(task.getDescription())).append(",")
                    .append(escapeField(task.getService())).append(",")
                    .append(escapeField(task.getEmployeeName())).append(",")
                    .append(escapeField(task.getClientName())).append(",")
                    .append(dateFormat.format(task.getDeadline())).append(",")
                    .append(String.valueOf(task.getProgress())).append(",")
                    .append(escapeField(task.getStatus()))
                    .append("\n");
        }
        writer.flush();
    }
}
