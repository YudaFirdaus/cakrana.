package com.cakrana.core;

import java.text.NumberFormat;
import java.util.Locale;

/** Pembantu kecil: mengubah angka 1250000 menjadi tulisan "Rp 1.250.000". */
public final class Rupiah {

    private Rupiah() { }

    public static String format(long jumlah) {
        NumberFormat nf = NumberFormat.getIntegerInstance(Locale.forLanguageTag("id-ID"));
        return "Rp " + nf.format(jumlah);
    }
}
