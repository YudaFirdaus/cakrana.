package com.cakrana.exception;

/** Dilempar bila login gagal (username tidak ada atau password salah). */
public class LoginGagalException extends RuntimeException {

    public LoginGagalException(String pesan) {
        super(pesan);
    }
}
