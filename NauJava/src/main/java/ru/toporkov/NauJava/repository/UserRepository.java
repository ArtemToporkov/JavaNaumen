package ru.toporkov.NauJava.repository;

import org.springframework.data.repository.CrudRepository;
import ru.toporkov.NauJava.entity.User;

public interface UserRepository extends CrudRepository<User, Long> {
}