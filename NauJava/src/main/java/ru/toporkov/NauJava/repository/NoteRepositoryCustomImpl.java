package ru.toporkov.NauJava.repository;

import jakarta.persistence.EntityManager;
import jakarta.persistence.criteria.CriteriaBuilder;
import jakarta.persistence.criteria.CriteriaQuery;
import jakarta.persistence.criteria.Join;
import jakarta.persistence.criteria.JoinType;
import jakarta.persistence.criteria.Predicate;
import jakarta.persistence.criteria.Root;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Repository;
import ru.toporkov.NauJava.entity.Category;
import ru.toporkov.NauJava.entity.Note;
import java.util.List;

@Repository
public class NoteRepositoryCustomImpl implements NoteRepositoryCustom {

    private final EntityManager entityManager;

    @Autowired
    public NoteRepositoryCustomImpl(EntityManager entityManager) {
        this.entityManager = entityManager;
    }

    @Override
    public List<Note> findByTitleAndContentCriteria(String title, String contentPart) {
        CriteriaBuilder cb = entityManager.getCriteriaBuilder();
        CriteriaQuery<Note> query = cb.createQuery(Note.class);
        Root<Note> root = query.from(Note.class);

        Predicate titlePred = cb.equal(root.get("title"), title);
        Predicate contentPred = cb.like(root.get("content"), "%" + contentPart + "%");

        query.select(root).where(cb.and(titlePred, contentPred));
        return entityManager.createQuery(query).getResultList();
    }

    @Override
    public List<Note> findByCategoryNameCriteria(String categoryName) {
        CriteriaBuilder cb = entityManager.getCriteriaBuilder();
        CriteriaQuery<Note> query = cb.createQuery(Note.class);
        Root<Note> root = query.from(Note.class);

        Join<Note, Category> categoryJoin = root.join("category", JoinType.INNER);
        Predicate categoryPred = cb.equal(categoryJoin.get("name"), categoryName);

        query.select(root).where(categoryPred);
        return entityManager.createQuery(query).getResultList();
    }
}