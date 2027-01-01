package vn.edu.hcmute.englishweb.service;

/** A committed operation may need a later retry of private-file housekeeping. */
public record LessonMutationResult(boolean cleanupPending) { }
