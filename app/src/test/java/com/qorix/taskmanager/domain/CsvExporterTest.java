package com.qorix.taskmanager.domain;

import org.junit.Test;

import java.io.ByteArrayOutputStream;
import java.nio.charset.StandardCharsets;
import java.util.Arrays;
import java.util.Collections;

import static org.junit.Assert.assertEquals;
import static org.junit.Assert.assertFalse;
import static org.junit.Assert.assertTrue;

public class CsvExporterTest {

    @Test
    public void escapeField_handlesCommasAndQuotes() {
        assertEquals("", CsvExporter.escapeField(null));
        assertEquals("simple", CsvExporter.escapeField("simple"));
        assertEquals("\"a,b\"", CsvExporter.escapeField("a,b"));
        assertEquals("\"say \"\"hi\"\"\"", CsvExporter.escapeField("say \"hi\""));
        assertEquals("\"line1\nline2\"", CsvExporter.escapeField("line1\nline2"));
    }

    @Test
    public void writeTasks_includesHeaderAndRow() throws Exception {
        com.qorix.taskmanager.models.Task task = new com.qorix.taskmanager.models.Task(
                "t1", "Title", "Service", 1_700_000_000_000L);
        task.setDescription("Desc");
        task.setEmployeeName("Ivan");
        task.setClientName("Client");
        task.setProgress(50);
        task.setStatus("in_progress");

        ByteArrayOutputStream outputStream = new ByteArrayOutputStream();
        CsvExporter.writeTasks(outputStream, Collections.singletonList(task));
        String csv = outputStream.toString(StandardCharsets.UTF_8.name());

        assertTrue(csv.startsWith("ID,Название,Описание,Услуга,Исполнитель,Клиент,Срок,Прогресс,Статус"));
        assertTrue(csv.contains("t1"));
        assertTrue(csv.contains("Title"));
        assertTrue(csv.contains("in_progress"));
    }
}
