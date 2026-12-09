package ru.dndmemory.domain.extender;

import javax.persistence.Column;

/** Участие в журнале ревизий и мягком удалении. */
public interface Syncable {
    @Column(nullable = false)
    long getRevision();
    void setRevision(long revision);

    @Column(nullable = false)
    boolean isDeleted();
    void setDeleted(boolean deleted);
}
