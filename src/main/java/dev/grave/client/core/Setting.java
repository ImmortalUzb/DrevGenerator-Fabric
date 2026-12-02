package dev.grave.client.core;
public abstract class Setting<T> {
 private final String name; private T value;
 protected Setting(String name,T initial){this.name=name;this.value=initial;}
 public String name(){return name;} public T get(){return value;} public void set(T value){this.value=validate(value);}
 protected T validate(T value){return value;}
 public abstract String serialize(); public abstract void deserialize(String value);
}