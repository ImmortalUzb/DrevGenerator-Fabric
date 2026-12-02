package dev.grave.client.core;
public final class BoolSetting extends Setting<Boolean> {
 public BoolSetting(String name,boolean initial){super(name,initial);}
 public String serialize(){return Boolean.toString(get());}
 public void deserialize(String value){set(Boolean.parseBoolean(value));}
}