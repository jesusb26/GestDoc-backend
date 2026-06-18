package com.ufps.gestdoc.util;

import java.util.Random;

public class CodigoVerificacionUtil {

    private static final Random random = new Random();

    public static String generarCodigo() {
        return String.format("%06d", random.nextInt(1000000));
    }

    public static String generarTokenFirma() {
        return java.util.UUID.randomUUID().toString();
    }
}
