package dev.grave.client.core;
public final class NumberSetting extends Setting<Double> {
 private final double min,max,step;
 public NumberSetting(String name,double initial,double min,double max,double step){super(name,initial);this.min=min;this.max=max;this.step=step;set(initial);}
 protected Double validate(Double value){double v=Math.max(min,Math.min(max,value));return min+Math.round((v-min)/step)*step;}
 public double min(){return min;} public double max(){return max;} public double step(){return step;}
 public void increase(){set(get()+step);} public void decrease(){set(get()-step);}
 public String serialize(){return Double.toString(get());}
 public void deserialize(String value){try{set(Double.parseDouble(value));}catch(NumberFormatException ignored){}}
}