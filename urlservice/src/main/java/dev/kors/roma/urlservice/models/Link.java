package dev.kors.roma.urlservice.models;

import java.util.UUID;

import org.springframework.data.domain.Persistable;

import jakarta.persistence.Column;
import jakarta.persistence.Entity;
import jakarta.persistence.FetchType;
import jakarta.persistence.Id;
import jakarta.persistence.JoinColumn;
import jakarta.persistence.ManyToOne;
import jakarta.persistence.PostLoad;
import jakarta.persistence.PrePersist;
import jakarta.persistence.Table;
import jakarta.persistence.Transient;
import lombok.AccessLevel;
import lombok.Data;
import lombok.NoArgsConstructor;

@Data
@NoArgsConstructor(access=AccessLevel.PROTECTED,force=true)
@Entity
@Table(name="Links")
public class Link implements Persistable<UUID>{

    @Id
    private UUID id;

    @Column(name = "long_link")
    private String longUrl;

    @Column(name = "short_link")
    private String shortUrl;

    public Link(UUID id,String shortUrl, String longUrl,User user){
        this.id = id;
        this.longUrl = longUrl;
        this.shortUrl = shortUrl;
        this.user = user;
    }
    
    @Transient
    private boolean isNew = true;

    @ManyToOne(fetch=FetchType.LAZY)
    @JoinColumn(name="user_id")
    private User user;

    @Override
    public boolean isNew(){
        return isNew;
    }

    @PrePersist
    @PostLoad
    public void makeNotNew(){
        isNew = false;
    }
}
