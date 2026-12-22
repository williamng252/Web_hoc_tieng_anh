package vn.edu.hcmute.englishweb.business;

import jakarta.persistence.Column;
import jakarta.persistence.Entity;
import jakarta.persistence.FetchType;
import jakarta.persistence.ForeignKey;
import jakarta.persistence.Id;
import jakarta.persistence.JoinColumn;
import jakarta.persistence.OneToOne;
import jakarta.persistence.Table;
import java.io.Serializable;
import java.util.UUID;
import org.hibernate.annotations.Check;

@Entity
@Table(name = "pets")
@Check(constraints = "level >= 1 AND xp >= 0 AND evolution_stage >= 0")
public class Pet implements Serializable {
    private static final long serialVersionUID = 1L;

    @Id
    private UUID id = UUID.randomUUID();
    @Column(name = "user_id", nullable = false, unique = true)
    private UUID userId;

    @OneToOne(fetch = FetchType.LAZY)
    @JoinColumn(name = "user_id", insertable = false, updatable = false,
            foreignKey = @ForeignKey(name = "pets_user_fk"))
    private User owner;
    @Column(name = "name", columnDefinition = "text", nullable = false)
    private String name;
    @Column(name = "level", nullable = false)
    private int level = 1;
    @Column(name = "xp", nullable = false)
    private int xp;
    @Column(name = "evolution_stage", nullable = false)
    private int evolutionStage;

    public Pet() {
    }

    public String getId() {
        return id == null ? null : id.toString();
    }

    public void setId(String id) {
        this.id = id == null ? null : UUID.fromString(id);
    }

    public String getUserId() {
        return userId == null ? null : userId.toString();
    }

    public void setUserId(String userId) {
        this.userId = userId == null ? null : UUID.fromString(userId);
    }

    public String getName() {
        return name;
    }

    public void setName(String name) {
        this.name = name;
    }

    public int getLevel() {
        return level;
    }

    public void setLevel(int level) {
        this.level = level;
    }

    public int getXp() {
        return xp;
    }

    public void setXp(int xp) {
        this.xp = xp;
    }

    public int getEvolutionStage() {
        return evolutionStage;
    }

    public void setEvolutionStage(int evolutionStage) {
        this.evolutionStage = evolutionStage;
    }

}
