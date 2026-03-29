package ru.toporkov.NauJava.repository;

import org.springframework.data.rest.core.annotation.RepositoryRestResource;
import org.springframework.data.repository.CrudRepository;
import ru.toporkov.NauJava.entity.Category;
import java.util.Optional;

@RepositoryRestResource(path = "categories")
public interface CategoryRepository extends CrudRepository<Category, Long> {
	Optional<Category> findByName(String name);
}