package com.qorix.taskmanager.domain;

import org.junit.Test;

import java.util.Calendar;

import static org.junit.Assert.assertEquals;
import static org.junit.Assert.assertFalse;
import static org.junit.Assert.assertTrue;

public class TaskValidatorTest {

    @Test
    public void validate_returnsErrorsForEmptyFields() {
        Calendar future = Calendar.getInstance();
        future.add(Calendar.DAY_OF_MONTH, 1);

        TaskValidator.Result result = TaskValidator.validate(
                "", "", -1, -1, 0, 0, future);

        assertFalse(result.isValid());
        assertEquals("Введите название задачи", result.getTitleError());
        assertEquals("Выберите услугу", result.getServiceError());
        assertEquals("Выберите исполнителя", result.getEmployeeError());
        assertEquals("Выберите клиента", result.getClientError());
    }

    @Test
    public void validate_acceptsValidInput() {
        Calendar future = Calendar.getInstance();
        future.add(Calendar.DAY_OF_MONTH, 3);

        TaskValidator.Result result = TaskValidator.validate(
                "Task", "Service", 0, 0, 2, 2, future);

        assertTrue(result.isValid());
    }

    @Test
    public void validate_rejectsPastDeadline() {
        Calendar past = Calendar.getInstance();
        past.add(Calendar.DAY_OF_MONTH, -2);

        TaskValidator.Result result = TaskValidator.validate(
                "Task", "Service", 0, 0, 2, 2, past);

        assertFalse(result.isValid());
        assertEquals("Выберите корректную дату", result.getDeadlineError());
    }
}
