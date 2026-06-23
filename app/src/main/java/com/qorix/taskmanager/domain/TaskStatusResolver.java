package com.qorix.taskmanager.domain;

import java.util.Calendar;
import java.util.Objects;

public final class TaskStatusResolver {

    public static final String STATUS_NEW = "new";
    public static final String STATUS_IN_PROGRESS = "in_progress";
    public static final String STATUS_DONE = "done";
    public static final String STATUS_OVERDUE = "overdue";

    private TaskStatusResolver() {
    }

    public static String resolve(int progress, long deadlineMillis, long nowMillis) {
        if (progress >= 100) {
            return STATUS_DONE;
        }
        if (deadlineMillis < startOfDay(nowMillis)) {
            return STATUS_OVERDUE;
        }
        if (progress > 0) {
            return STATUS_IN_PROGRESS;
        }
        return STATUS_NEW;
    }

    public static String resolve(int progress, long deadlineMillis) {
        return resolve(progress, deadlineMillis, System.currentTimeMillis());
    }

    public static boolean isDeadlineValid(long deadlineMillis, long nowMillis) {
        return deadlineMillis >= startOfDay(nowMillis);
    }

    public static long startOfDay(long timeMillis) {
        Calendar calendar = Calendar.getInstance();
        calendar.setTimeInMillis(timeMillis);
        calendar.set(Calendar.HOUR_OF_DAY, 0);
        calendar.set(Calendar.MINUTE, 0);
        calendar.set(Calendar.SECOND, 0);
        calendar.set(Calendar.MILLISECOND, 0);
        return calendar.getTimeInMillis();
    }

    public static boolean fieldsEqual(Object first, Object second) {
        return Objects.equals(first, second);
    }
}
