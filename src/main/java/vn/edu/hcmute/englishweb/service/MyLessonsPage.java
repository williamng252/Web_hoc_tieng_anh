package vn.edu.hcmute.englishweb.service;

import java.util.List;

public final class MyLessonsPage {
    private final List<ManagedLesson> lessons;
    private final int number;
    private final int totalPages;
    private final long totalElements;

    public MyLessonsPage(List<ManagedLesson> lessons, int number, int totalPages, long totalElements) {
        this.lessons = List.copyOf(lessons);
        this.number = number;
        this.totalPages = totalPages;
        this.totalElements = totalElements;
    }

    public List<ManagedLesson> getLessons() { return lessons; }
    public int getNumber() { return number; }
    public int getTotalPages() { return totalPages; }
    public long getTotalElements() { return totalElements; }
    public boolean isHasPrevious() { return number > 1; }
    public boolean isHasNext() { return number < totalPages; }
}
