import com.eteks.sweethome3d.io.*;
import com.eteks.sweethome3d.model.*;
import com.eteks.sweethome3d.swing.*;
import java.awt.*;
import java.awt.image.BufferedImage;
import java.io.*;
import javax.imageio.ImageIO;

/** Read-only native preview. Visibility and camera changes exist only in memory. */
public class RenderProperty {
  public static void main(String[] a) throws Exception {
    Home h=new HomeFileRecorder().readHome(a[0]);
    String mode=a.length>2?a[2]:"full";
    boolean plan=mode.startsWith("plan");
    for(Level l:h.getLevels()) {
      if(l.getName().startsWith("CHECK -")) l.setViewable(false);
      else if(mode.equals("cutaway")) {
        if(l.getName().contains("roof")||l.getName().contains("gables")) l.setViewable(false);
      } else if(mode.equals("basement")) {
        if(l.getElevation()>31) l.setViewable(false);
      }
      if(plan && l.getName().equals(a[3])) {h.setSelectedLevel(l);l.setViewable(true);}
    }
    h.getCompass().setVisible(false);
    h.setSelectedItems(java.util.Collections.emptyList());
    if(plan) {
      h.getEnvironment().setAllLevelsVisible(false);
      DefaultUserPreferences prefs=new DefaultUserPreferences();prefs.setGridVisible(false);prefs.setUnit(LengthUnit.INCH);
      PlanComponent p=new PlanComponent(h,prefs,null);p.setScale(Float.parseFloat(a[4]));
      p.setBackground(Color.WHITE);p.setForeground(new Color(27,43,50));
      Dimension d=p.getPreferredSize();p.setSize(d);
      BufferedImage im=new BufferedImage(d.width,d.height,BufferedImage.TYPE_INT_RGB);
      javax.swing.SwingUtilities.invokeAndWait(()->{Graphics2D g=im.createGraphics();g.setColor(Color.WHITE);g.fillRect(0,0,d.width,d.height);p.paint(g);g.dispose();});
      Thread.sleep(2000);
      javax.swing.SwingUtilities.invokeAndWait(()->{Graphics2D g=im.createGraphics();g.setColor(Color.WHITE);g.fillRect(0,0,d.width,d.height);p.paint(g);g.dispose();});
      ImageIO.write(im,"png",new File(a[1]));System.out.printf("PLAN %dx%d%n",d.width,d.height);
    } else {
      h.getEnvironment().setAllLevelsVisible(true);
      h.getEnvironment().setGroundColor(0xC6C7AC);h.getEnvironment().setSkyColor(0xE1EDF4);h.getEnvironment().setLightColor(0xB0B0B0);
      Camera c=h.getTopCamera();
      float tx=2650,ty=850,tz=100;
      c.setX(7200);c.setY(-4500);c.setZ(4100);
      if(mode.equals("basement")){c.setX(5400);c.setY(-3200);c.setZ(4800);tx=2600;ty=900;}
      if(a.length>3&&a[3].equals("front")){c.setX(6300);c.setY(6200);c.setZ(4600);}
      float dx=tx-c.getX(),dy=ty-c.getY();
      c.setYaw((float)Math.atan2(-dx,dy));c.setPitch((float)Math.atan2(c.getZ()-tz,Math.hypot(dx,dy)));c.setFieldOfView((float)Math.toRadians(51));
      h.setCamera(c);
      HomeComponent3D v=new HomeComponent3D(h);v.startOffscreenImagesCreation();
      ImageIO.write(v.getOffScreenImage(1600,1100),"png",new File(a[1]));v.endOffscreenImagesCreation();
      System.out.println("NATIVE_VIEW_RENDER "+mode);
    }
    System.exit(0);
  }
}
