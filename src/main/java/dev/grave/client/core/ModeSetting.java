package dev.grave.client.core;
import java.util.List;
public final class ModeSetting extends Setting<String> {
 private final List<String> modes;
 public ModeSetting(String name,String initial,String... modes){super(name,initial);this.modes=List.of(modes);if(!this.modes.contains(initial))throw new IllegalArgumentException("Unknown mode");}
 public List<String> modes(){return modes;} public void cycle(){set(modes.get((modes.indexOf(get())+1)%modes.size()));}
 protected String validate(String value){return modes.contains(value)?value:get();}
 public String serialize(){return get();} public void deserialize(String value){set(value);}
}