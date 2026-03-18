package ru.toporkov.NauJava.repository;

import org.springframework.data.repository.CrudRepository;
import ru.toporkov.NauJava.entity.Category;

public interface CategoryRepository extends CrudRepository<Category, Long> {
}