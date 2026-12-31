package com.example.anytools;

/** Все виды предметов и их схемы крафта. M = материал, S = палка. */
public enum ToolKind {
    SWORD("sword", 3.0, -2.4, "M", "M", "S"),
    PICKAXE("pickaxe", 1.0, -2.8, "MMM", " S ", " S "),
    AXE("axe", 6.0, -3.1, "MM", "MS", " S"),
    SHOVEL("shovel", 1.5, -3.0, "M", "S", "S"),
    HOE("hoe", 0.0, -1.0, "MM", " S", " S"),
    DAGGER("dagger", 1.5, -1.6, "M", "S"),
    HAMMER("hammer", 6.0, -3.4, "MMM", "MSM", " S "),
    SPEAR("spear", 2.5, -2.9, "  M", " S ", "S  ");

    public final String id;
    public final double damage, speed;
    public final String[] pattern;

    ToolKind(String id, double damage, double speed, String... pattern) {
        this.id = id;
        this.damage = damage;
        this.speed = speed;
        this.pattern = pattern;
    }
}
