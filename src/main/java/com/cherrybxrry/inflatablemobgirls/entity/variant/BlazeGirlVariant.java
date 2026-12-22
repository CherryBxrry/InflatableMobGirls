package com.cherrybxrry.inflatablemobgirls.entity.variant;

import java.util.Arrays;
import java.util.Comparator;

public enum BlazeGirlVariant {
    DEFAULT(0),
    SOUL_FIRE(1);

    private static final BlazeGirlVariant[] BY_ID = Arrays.stream(values()).sorted(Comparator.
            comparingInt(BlazeGirlVariant::getId)).toArray(BlazeGirlVariant[]::new);
    private final int id;

    BlazeGirlVariant(int id) {
        this.id = id;
    }

    public int getId() {
        return this.id;
    }

    public static BlazeGirlVariant byId(int id) {
        return BY_ID[id % BY_ID.length];
    }
}