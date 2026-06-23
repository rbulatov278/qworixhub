package com.qorix.taskmanager.domain;

import com.qorix.taskmanager.models.Task;

import org.junit.Test;

import java.util.Arrays;
import java.util.Collections;
import java.util.List;

import static org.junit.Assert.assertEquals;
import static org.junit.Assert.assertFalse;
import static org.junit.Assert.assertTrue;

public class TaskFilterTest {

    @Test
    public void forUser_includesCreatedAndAssignedTasks() {
        Task created = new Task("1", "A", "S", 0);
        created.setCreatedBy("user1");
        Task assigned = new Task("2", "B", "S", 0);
        assigned.setEmployeeId("user1");
        Task other = new Task("3", "C", "S", 0);
        other.setCreatedBy("user2");
        other.setEmployeeId("user3");

        List<Task> filtered = TaskFilter.forUser(
                Arrays.asList(created, assigned, other), "user1");

        assertEquals(2, filtered.size());
        assertTrue(TaskFilter.belongsToUser(created, "user1"));
        assertTrue(TaskFilter.belongsToUser(assigned, "user1"));
        assertFalse(TaskFilter.belongsToUser(other, "user1"));
    }

    @Test
    public void forUser_returnsEmptyForMissingUserId() {
        Task task = new Task("1", "A", "S", 0);
        assertTrue(TaskFilter.forUser(Collections.singletonList(task), null).isEmpty());
        assertTrue(TaskFilter.forUser(Collections.singletonList(task), "").isEmpty());
    }
}
