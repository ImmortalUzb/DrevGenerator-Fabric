package dev.grave.client.gui;
import dev.grave.client.GraveClient;
import dev.grave.client.core.*;
import dev.grave.client.core.Module;
import dev.grave.client.input.KeybindManager;
import net.minecraft.client.gui.GuiGraphics;
import net.minecraft.client.gui.screens.Screen;
import net.minecraft.network.chat.Component;
import org.lwjgl.glfw.GLFW;
public final class ClickGuiScreen extends Screen {
 private Category category=Category.VISUALS;private Module selected;private static final int W=610,H=360;
 public ClickGuiScreen(){super(Component.literal("GRAVE"));}
 public void render(GuiGraphics g,int mx,int my,float delta){
  g.fill(0,0,width,height,0xB8000000);int x=(width-W)/2,y=(height-H)/2;
  g.fill(x,y,x+W,y+H,0xF0101016);g.fill(x,y,x+W,y+42,0xFF19151F);g.fill(x,y+41,x+W,y+43,0xFF9A58E8);
  g.drawString(font,"GRAVE",x+18,y+15,0xFFF4EFFF,false);g.drawString(font,"CLIENT / 1.21.11",x+W-142,y+16,0xFF9C91A8,false);
  int sy=y+62;for(Category c:Category.values()){boolean a=c==category;if(a)g.fill(x+10,sy-5,x+132,sy+19,0xFF30223E);g.drawString(font,c.title(),x+20,sy+2,a?0xFFD7B5FF:0xFFAAA3B3,false);sy+=31;}
  int lx=x+150,ly=y+62;g.drawString(font,category.title().toUpperCase(),lx,ly-12,0xFFB77BFA,false);int row=0;
  for(Module m:GraveClient.MODULES.byCategory(category)){int ry=ly+12+row*39;g.fill(lx,ry,x+365,ry+32,m==selected?0xFF352541:(m.enabled()?0xFF29212F:0xFF1D1B23));g.drawString(font,m.name(),lx+10,ry+5,0xFFF1ECF7,false);g.drawString(font,m.enabled()?"ON":"OFF",x+328,ry+5,m.enabled()?0xFFB77BFA:0xFF77717F,false);g.drawString(font,m.description(),lx+10,ry+18,0xFF91899B,false);row++;}
  int px=x+390,py=y+62;g.drawString(font,"SETTINGS",px,py-12,0xFFB77BFA,false);
  if(selected==null)g.drawString(font,"Right-click a module to edit",px,py+12,0xFF9991A2,false);
  else{
   g.drawString(font,selected.name(),px,py+8,0xFFF2EAFB,false);g.drawString(font,"Keybind: "+keyName(selected.keyCode()),px,py+27,0xFFC3B8D0,false);
   g.drawString(font,KeybindManager.isBinding()?"Press a key...":"[Click to bind]",px,py+42,0xFF9C75C4,false);int sy2=py+70;
   for(Setting<?> s:selected.settings()){g.fill(px,sy2-4,x+W-16,sy2+25,0xFF201D27);g.drawString(font,s.name(),px+8,sy2+5,0xFFE5DFEC,false);
    String v=s instanceof BoolSetting b?(b.get()?"ON":"OFF"):s instanceof NumberSetting n?String.format("%.1f",n.get()):s instanceof ModeSetting m?m.get():"";
    g.drawString(font,v,x+W-86,sy2+5,0xFFB77BFA,false);sy2+=34;}
  }
  g.drawString(font,"RIGHT SHIFT / ESC  •  CLOSE",x+16,y+H-20,0xFF77717F,false);super.render(g,mx,my,delta);
 }
 private String keyName(int k){if(k==0)return "NONE";String n=GLFW.glfwGetKeyName(k,0);return n==null?"KEY "+k:n.toUpperCase();}
 public boolean mouseClicked(double mx,double my,int button){
  if(button!=0&&button!=1)return super.mouseClicked(mx,my,button);int x=(width-W)/2,y=(height-H)/2,sy=y+62;
  for(Category c:Category.values()){if(mx>=x+10&&mx<=x+132&&my>=sy-5&&my<=sy+19){category=c;selected=null;return true;}sy+=31;}
  int lx=x+150,ly=y+74,row=0;for(Module m:GraveClient.MODULES.byCategory(category)){int ry=ly+row*39;if(mx>=lx&&mx<=x+365&&my>=ry&&my<=ry+32){if(button==1)selected=m;else m.toggle();return true;}row++;}
  if(selected!=null){int px=x+390,py=y+62;if(mx>=px&&mx<=x+W-16&&my>=py+38&&my<=py+58){KeybindManager.beginBinding(selected);return true;}
   int yy=py+66;for(Setting<?> s:selected.settings()){if(my>=yy&&my<=yy+29&&mx>=px&&mx<=x+W-16){if(s instanceof BoolSetting b)b.set(!b.get());else if(s instanceof NumberSetting n){if(mx<x+W-70)n.decrease();else n.increase();}else if(s instanceof ModeSetting m)m.cycle();return true;}yy+=34;}
  }return super.mouseClicked(mx,my,button);
 }
 public boolean keyPressed(int key,int scan,int mods){if(KeybindManager.isBinding()){KeybindManager.acceptBinding(key);return true;}if(key==GLFW.GLFW_KEY_ESCAPE||key==GLFW.GLFW_KEY_RIGHT_SHIFT){onClose();return true;}return super.keyPressed(key,scan,mods);}
 public boolean isPauseScreen(){return false;}
}