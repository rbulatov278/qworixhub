package com.qorix.taskmanager.domain;

import org.junit.Test;

import java.util.Calendar;

import static org.junit.Assert.assertEquals;
import static org.junit.Assert.assertFalse;
import static org.junit.Assert.assertTrue;

public class TaskStatusResolverTest {

    @Test
    public void resolve_marksDoneAt100Progress() {
        long deadline = System.currentTimeMillis() + 86_400_000L;
        assertEquals(TaskStatusResolver.STATUS_DONE, TaskStatusResolver.resolve(100, deadline));
    }

    @Test
    public void resolve_marksOverdueWhenDeadlinePassed() {
        long yesterday = System.currentTimeMillis() - 86_400_000L;
        assertEquals(TaskStatusResolver.STATUS_OVERDUE,
                TaskStatusResolver.resolve(10, yesterday, System.currentTimeMillis()));
    }

    @Test
    public void resolve_marksInProgressWhenStarted() {
        long deadline = System.currentTimeMillis() + 86_400_000L;
        assertEquals(TaskStatusResolver.STATUS_IN_PROGRESS,
                TaskStatusResolver.resolve(25, deadline));
    }

    @Test
    public void isDeadlineValid_allowsToday() {
        long todayStart = TaskStatusResolver.startOfDay(System.currentTimeMillis());
        assertTrue(TaskStatusResolver.isDeadlineValid(todayStart, System.currentTimeMillis()));
    }

    @Test
    public void isDeadlineValid_rejectsYesterday() {
        Calendar calendar = Calendar.getInstance();
        calendar.add(Calendar.DAY_OF_MONTH, -1);
        assertFalse(TaskStatusResolver.isDeadlineValid(
                calendar.getTimeInMillis(), System.currentTimeMillis()));
    }
}
