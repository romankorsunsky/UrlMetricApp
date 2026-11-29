package dev.kors.roma.urlservice.repositories;

import java.util.UUID;

import org.springframework.data.repository.CrudRepository;
import org.springframework.stereotype.Repository;

import dev.kors.roma.urlservice.models.User;

@Repository
public interface UserRepository extends CrudRepository<User,UUID>{

}
    