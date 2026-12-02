package dev.grave.client.core;
public enum Category {
 COMBAT("Combat"), VISUALS("Visuals"), MOVEMENT("Movement"), PLAYER("Player"), WORLD("World"), MISC("Misc");
 private final String title; Category(String title){this.title=title;} public String title(){return title;}
}