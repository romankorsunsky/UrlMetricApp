package dev.kors.roma.urlservice.models;

import java.util.Set;
import java.util.UUID;

import org.jspecify.annotations.Nullable;
import org.springframework.data.domain.Persistable;

import jakarta.persistence.Column;
import jakarta.persistence.Entity;
import jakarta.persistence.FetchType;
import jakarta.persistence.GeneratedValue;
import jakarta.persistence.GenerationType;
import jakarta.persistence.Id;
import jakarta.persistence.JoinColumn;
import jakarta.persistence.JoinTable;
import jakarta.persistence.ManyToMany;
import jakarta.persistence.OneToMany;
import jakarta.persistence.PostLoad;
import jakarta.persistence.PrePersist;
import jakarta.persistence.Table;
import jakarta.persistence.Transient;
import lombok.Getter;
import lombok.NoArgsConstructor;
import lombok.Setter;

@Entity
@Table(name="users")
@NoArgsConstructor
@Getter
@Setter
public class User implements Persistable<UUID>{
    
    @Id
    @Column(name="id")
    private UUID uid;

    @Transient
    private boolean isNew = true;
    
    public User(UUID id)
    {
        this.uid = id;
    }
    @OneToMany(mappedBy="user",fetch=FetchType.LAZY)
    private Set<Link> links;

    @ManyToMany(fetch=FetchType.LAZY)
    @JoinTable(
        name="users_roles",
        joinColumns=@JoinColumn(name="user_id"),
        inverseJoinColumns=@JoinColumn(name="role_id")
    )
    private Set<Role> roles;

    @Override
    public boolean isNew() {
        return isNew;
    }

    @PrePersist
    @PostLoad
    void makeNotNew(){
        this.isNew = false;
    }

    @Override
    public @Nullable UUID getId() {
        return this.uid;
    }
}
