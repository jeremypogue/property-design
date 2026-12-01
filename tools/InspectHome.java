import com.eteks.sweethome3d.io.HomeFileRecorder;
import com.eteks.sweethome3d.model.*;
import java.awt.*;
import java.awt.geom.*;
import java.awt.image.BufferedImage;
import javax.imageio.ImageIO;
import java.io.*;
import java.util.*;

public class InspectHome {
  static Path2D path(float[][] pts) {
    Path2D p=new Path2D.Float(); p.moveTo(pts[0][0],pts[0][1]);
    for(int i=1;i<pts.length;i++) p.lineTo(pts[i][0],pts[i][1]);
    p.closePath(); return p;
  }
  public static void main(String[] args) throws Exception {
    HomeFileRecorder recorder=new HomeFileRecorder(9);
    Home home=recorder.readHome(args[0]);
    System.out.printf("NATIVE_READ version=%d walls=%d rooms=%d levels=%d furniture_top_level=%d%n",
      home.getVersion(),home.getWalls().size(),home.getRooms().size(),home.getLevels().size(),home.getFurniture().size());
    File dir=new File(args[1]);dir.mkdirs();
    for(Level l:home.getLevels()) {
      if(!l.getName().equals("main floor")&&!l.getName().equals("basement")) continue;
      Rectangle2D bounds=null;
      for(Wall w:home.getWalls()) if(w.getLevel()==l) {
        Rectangle2D b=path(w.getPoints()).getBounds2D();if(bounds==null) bounds=b;else bounds.add(b);
      }
      double s=Math.min(1500/bounds.getWidth(),950/bounds.getHeight());
      BufferedImage im=new BufferedImage(1660,1120,BufferedImage.TYPE_INT_RGB);
      Graphics2D g=im.createGraphics();g.setColor(Color.WHITE);g.fillRect(0,0,im.getWidth(),im.getHeight());
      g.setRenderingHint(RenderingHints.KEY_ANTIALIASING,RenderingHints.VALUE_ANTIALIAS_ON);
      g.setColor(new Color(22,41,57));g.setFont(new Font("Arial",Font.BOLD,26));
      g.drawString("Original model: "+l.getName(),60,40);
      g.setFont(new Font("Arial",Font.PLAIN,17));g.drawString("Native geometry inspection; dimensions and as-built status unverified",60,72);
      g.translate(70,120);g.scale(s,s);g.translate(-bounds.getX(),-bounds.getY());
      for(Room room:home.getRooms()) if(room.getLevel()==l) {g.setColor(new Color(224,234,239));g.fill(path(room.getPoints()));}
      for(HomePieceOfFurniture f:home.getFurniture()) if(f.getLevel()==l&&f.isVisible()) {
        g.setColor(new Color(151,164,174));g.setStroke(new BasicStroke((float)(.7/s)));g.draw(path(f.getPoints()));
      }
      for(Wall w:home.getWalls()) if(w.getLevel()==l) {g.setColor(new Color(25,47,64));g.fill(path(w.getPoints()));}
      for(HomePieceOfFurniture f:home.getFurniture()) if(f.getLevel()==l&&f.isVisible()&&f.isDoorOrWindow()) {
        g.setColor(new Color(30,137,159));g.fill(path(f.getPoints()));
      }
      g.dispose();ImageIO.write(im,"png",new File(dir,l.getName().replace(' ','-')+"-native.png"));
      System.out.printf("LEVEL %s bounds_cm=%.3f,%.3f,%.3f,%.3f elevation=%.3f height=%.3f%n",
        l.getName(),bounds.getX(),bounds.getY(),bounds.getWidth(),bounds.getHeight(),l.getElevation(),l.getHeight());
    }
    File roundtrip=new File(dir,"native-roundtrip-test.sh3d");
    recorder.writeHome(home,roundtrip.getAbsolutePath());
    Home reopened=recorder.readHome(roundtrip.getAbsolutePath());
    if(reopened.getWalls().size()!=home.getWalls().size() || reopened.getRooms().size()!=home.getRooms().size() || reopened.getLevels().size()!=home.getLevels().size() || reopened.getFurniture().size()!=home.getFurniture().size()) throw new IOException("Round-trip object count mismatch");
    System.out.printf("NATIVE_ROUNDTRIP_READ version=%d walls=%d rooms=%d levels=%d furniture_top_level=%d%n",
      reopened.getVersion(),reopened.getWalls().size(),reopened.getRooms().size(),reopened.getLevels().size(),reopened.getFurniture().size());
  }
}
