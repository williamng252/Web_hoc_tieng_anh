package vn.edu.hcmute.englishweb.service;

import java.io.Serializable;

/** Only the non-sensitive fields needed to establish a login session. */
public record AuthenticatedUser(String id, String fullName, String email, String role) implements Serializable {
    private static final long serialVersionUID = 1L;
}
