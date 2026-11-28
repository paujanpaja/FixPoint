package com.fixpoint.model;

/**
 * Interface untuk entitas yang mendukung pencarian berdasarkan kata kunci.
 */
public interface Searchable {
    boolean matchesKeyword(String keyword);
}
