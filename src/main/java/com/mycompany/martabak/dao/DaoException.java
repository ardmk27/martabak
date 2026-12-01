package com.mycompany.martabak.dao;

import java.sql.SQLException;

/**
 * Runtime exception untuk membungkus kesalahan akses database dengan pesan ramah pengguna.
 */
public class DaoException extends RuntimeException {

    private static final int MYSQL_FK_CONSTRAINT_FAIL = 1451;
    private final int errorCode;

    public DaoException(String message, Throwable cause) {
        super(message, cause);
        this.errorCode = (cause instanceof SQLException sqlEx) ? sqlEx.getErrorCode() : 0;
    }

    public DaoException(String message, SQLException cause) {
        super(message, cause);
        this.errorCode = cause != null ? cause.getErrorCode() : 0;
    }

    public int getErrorCode() {
        return errorCode;
    }

    /**
     * Mengembalikan {@code true} apabila kegagalan disebabkan oleh constraint foreign key MySQL (kode 1451).
     */
    public boolean isForeignKeyDipakai() {
        return errorCode == MYSQL_FK_CONSTRAINT_FAIL;
    }
}
