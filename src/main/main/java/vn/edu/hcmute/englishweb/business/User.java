package vn.edu.hcmute.englishweb.business;

import jakarta.persistence.Column;
import jakarta.persistence.Entity;
import jakarta.persistence.Id;
import jakarta.persistence.Table;
import java.io.Serializable;
import java.util.UUID;
import org.hibernate.annotations.Check;

@Entity
@Table(name = "users")
@Check(constraints = "coins >= 0 AND role IN ('USER', 'ADMIN')")
public class User implements Serializable {
    private static final long serialVersionUID = 1L;

    @Id
    private UUID id = UUID.randomUUID();
    @Column(name = "full_name", columnDefinition = "text", nullable = false)
    private String fullName;
    @Column(name = "email", columnDefinition = "text", nullable = false)
    private String email;
    @Column(name = "password_hash", columnDefinition = "text", nullable = false)
    private String passwordHash;
    @Column(name = "role", columnDefinition = "text", nullable = false)
    private String role = "USER";
    @Column(name = "coins", nullable = false)
    private int coins;

    public User() {
    }

    public String getId() {
        return id == null ? null : id.toString();
    }

    public void setId(String id) {
        this.id = id == null ? null : UUID.fromString(id);
    }

    public String getFullName() {
        return fullName;
    }

    public void setFullName(String fullName) {
        this.fullName = fullName;
    }

    public String getEmail() {
        return email;
    }

    public void setEmail(String email) {
        this.email = email;
    }

    public String getPasswordHash() {
        return passwordHash;
    }

    public void setPasswordHash(String passwordHash) {
        this.passwordHash = passwordHash;
    }

    public String getRole() {
        return role;
    }

    public void setRole(String role) {
        this.role = role;
    }

    public int getCoins() {
        return coins;
    }

    public void setCoins(int coins) {
        this.coins = coins;
    }

}
