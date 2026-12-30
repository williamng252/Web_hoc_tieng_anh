package vn.edu.hcmute.englishweb.service;

/** Read-only JavaBean containing only the account fields shown on the profile page. */
public final class ProfileView {
    private final String fullName;
    private final String email;
    private final String role;
    private final int coins;

    public ProfileView(String fullName, String email, String role, int coins) {
        this.fullName = fullName;
        this.email = email;
        this.role = role;
        this.coins = coins;
    }

    public String getFullName() { return fullName; }
    public String getAvatarText() {
        return fullName == null || fullName.isEmpty() ? "?"
                : fullName.substring(0, fullName.offsetByCodePoints(0, 1));
    }
    public String getEmail() { return email; }
    public String getRole() { return role; }
    public int getCoins() { return coins; }
}
