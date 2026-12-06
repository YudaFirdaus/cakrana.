package com.cakrana.model;

import java.time.LocalDateTime;
import java.time.LocalTime;
import java.util.List;

public class TanpaPengingat implements AturanPengingat {

    @Override
    public List<LocalDateTime> hitungWaktuBunyi(LocalDateTime waktuAcuan, LocalTime jamPagiBawaan) {
        return List.of();
    }

    @Override
    public String jenisAturan() {
        return "TANPA_PENGINGAT";
    }

    @Override
    public String deskripsi() {
        return "Tanpa pengingat";
    }

    @Override
    public boolean equals(Object o) {
        return this == o || (o != null && getClass() == o.getClass());
    }

    @Override
    public int hashCode() {
        return TanpaPengingat.class.hashCode();
    }
}
