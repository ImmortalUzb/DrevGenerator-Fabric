package dev.grave.client.config;
import com.google.gson.*;
import dev.grave.client.GraveClient;
import dev.grave.client.core.*;
import dev.grave.client.core.Module;
import net.fabricmc.loader.api.FabricLoader;
import java.io.*;
import java.nio.file.*;
public final class ConfigManager {
 private static final Path FILE=FabricLoader.getInstance().getConfigDir().resolve("grave.json");
 private static final Gson GSON=new GsonBuilder().setPrettyPrinting().create();
 private ConfigManager(){}
 public static void save(){
  JsonObject root=new JsonObject();
  for(Module m:GraveClient.MODULES.all()){
   JsonObject e=new JsonObject(),s=new JsonObject();
   e.addProperty("enabled",m.enabled());e.addProperty("key",m.keyCode());
   for(Setting<?> v:m.settings())s.addProperty(v.name(),v.serialize());
   e.add("settings",s);root.add(m.name(),e);
  }
  try{Files.createDirectories(FILE.getParent());try(Writer w=Files.newBufferedWriter(FILE)){GSON.toJson(root,w);}}
  catch(Exception ex){GraveClient.LOGGER.error("Could not save GRAVE config",ex);}
 }
 public static void load(){
  if(!Files.exists(FILE))return;
  try(Reader r=Files.newBufferedReader(FILE)){
   JsonObject root=JsonParser.parseReader(r).getAsJsonObject();
   for(Module m:GraveClient.MODULES.all()){
    if(!root.has(m.name()))continue;JsonObject e=root.getAsJsonObject(m.name());
    if(e.has("key"))m.keyCode(e.get("key").getAsInt());
    if(e.has("settings")){
     JsonObject s=e.getAsJsonObject("settings");
     for(Setting<?> v:m.settings())if(s.has(v.name()))v.deserialize(s.get(v.name()).getAsString());
    }
    if(e.has("enabled"))m.setEnabled(e.get("enabled").getAsBoolean());
   }
  }catch(Exception ex){GraveClient.LOGGER.error("Could not load GRAVE config",ex);}
 }
}