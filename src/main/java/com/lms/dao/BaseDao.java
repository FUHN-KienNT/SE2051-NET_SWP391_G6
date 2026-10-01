package com.lms.dao;

import java.util.List;
import java.util.Optional;

public interface BaseDao<T, ID> {
    Optional<T> findById(ID id);
    List<T> findAll();

    default Optional<T> findUser(String email, String password) {
        return Optional.empty();
    }
}
