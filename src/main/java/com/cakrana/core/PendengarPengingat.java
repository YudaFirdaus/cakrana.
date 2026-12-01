package com.cakrana.core;

import com.cakrana.model.Pengingat;

/** Observer untuk pengingat: dipanggil saat sebuah pengingat berdering. */
public interface PendengarPengingat {
    void berdering(Pengingat pengingat);
}
