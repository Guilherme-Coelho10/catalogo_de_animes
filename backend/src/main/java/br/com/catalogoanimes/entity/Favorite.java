package br.com.catalogoanimes.entity;

import jakarta.persistence.Entity;
import jakarta.persistence.JoinColumn;
import jakarta.persistence.OneToOne;
import jakarta.persistence.Table;
import jakarta.persistence.UniqueConstraint;
import org.hibernate.annotations.CreationTimestamp;

import java.time.Instant;

@Entity
@Table(
    name = "favorites",
    uniqueConstraints = @UniqueConstraint(name = "uk_favorite_anime", columnNames = "anime_id")
)
public class Favorite extends BaseEntity {

    @OneToOne(optional = false)
    @JoinColumn(name = "anime_id", nullable = false)
    private Anime anime;

    @CreationTimestamp
    @jakarta.persistence.Column(name = "created_at", nullable = false, updatable = false)
    private Instant createdAt;

    public Anime getAnime() {
        return anime;
    }

    public void setAnime(Anime anime) {
        this.anime = anime;
    }

    public Instant getCreatedAt() {
        return createdAt;
    }
}
