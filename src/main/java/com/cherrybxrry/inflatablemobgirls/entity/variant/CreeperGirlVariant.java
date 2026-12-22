package com.cherrybxrry.inflatablemobgirls.entity.variant;

import java.util.Arrays;
import java.util.Comparator;

public enum CreeperGirlVariant {
    DEFAULT(0),
    CHARGED(1),
    KOPIA(2),
    KOPIA_CHARGED(3);

    private static final CreeperGirlVariant[] BY_ID = Arrays.stream(values()).sorted(Comparator.
            comparingInt(CreeperGirlVariant::getId)).toArray(CreeperGirlVariant[]::new);
    private final int id;

    CreeperGirlVariant(int id) {
        this.id = id;
    }

    public int getId() {
        return this.id;
    }

    public static CreeperGirlVariant byId(int id) {
        return BY_ID[id % BY_ID.length];
    }
}
