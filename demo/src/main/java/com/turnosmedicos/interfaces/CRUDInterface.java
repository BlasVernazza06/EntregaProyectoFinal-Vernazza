package com.turnosmedicos.interfaces;

import java.util.List;

public interface CRUDInterface<T, ID> {
    List<T> findAll(ID id);
    T findById(ID id);
    T save(T entity);
	T update(ID id, T entity);
	void deleteById(ID id);
}
