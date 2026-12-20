package com.goldengate.dao;

import com.goldengate.exception.DatabaseException;
import com.goldengate.exception.DuplicateNicknameException;
import com.goldengate.exception.InvalidNicknameException;

import java.util.List;

/** CRUD profil pemain. */
public interface PlayerDao {

    List<PlayerProfile> findAll() throws DatabaseException;

    PlayerProfile create(String nickname) throws InvalidNicknameException, DuplicateNicknameException, DatabaseException;

    void rename(int id, String newNickname) throws InvalidNicknameException, DuplicateNicknameException, DatabaseException;

    /** Menghapus profil beserta seluruh catatan skornya. */
    void delete(int id) throws DatabaseException;
}
