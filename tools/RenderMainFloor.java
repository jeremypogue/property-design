import com.eteks.sweethome3d.io.*;
import com.eteks.sweethome3d.model.*;
import com.eteks.sweethome3d.swing.PlanComponent;
import com.eteks.sweethome3d.swing.HomeComponent3D;
import com.eteks.sweethome3d.j3d.PhotoRenderer;
import com.eteks.sweethome3d.j3d.AbstractPhotoRenderer;
import java.awt.*;
import java.awt.image.BufferedImage;
import java.io.*;
import javax.imageio.ImageIO;

public class RenderMainFloor {
  public static void main(String[] args) throws Exception {
    Home h=new HomeFileRecorder().readHome(args[0]);
    File dir=new File(args[1]);dir.mkdirs();
    if(args.length>2 && args[2].equals("view3d")) {
      HomeComponent3D view=new HomeComponent3D(h);
      view.startOffscreenImagesCreation();
      BufferedImage im=view.getOffScreenImage(1300,1000);
      ImageIO.write(im,"png",new File(dir,"house-main-floor-3d.png"));
      view.endOffscreenImagesCreation();
      System.out.println("NATIVE_3D_VIEW_RENDER_FINISHED");
    } else if(args.length>2 && args[2].equals("photo")) {
      System.out.println("NATIVE_PHOTO_RENDER_STARTED");
      BufferedImage im=new BufferedImage(1300,1000,BufferedImage.TYPE_INT_RGB);
      PhotoRenderer renderer=new PhotoRenderer(h,AbstractPhotoRenderer.Quality.HIGH);
      renderer.render(im,h.getCamera(),null);renderer.dispose();
      ImageIO.write(im,"png",new File(dir,"house-main-floor-3d.png"));
      System.out.println("NATIVE_PHOTO_RENDER_FINISHED");
    } else {
      DefaultUserPreferences prefs=new DefaultUserPreferences();prefs.setUnit(LengthUnit.INCH);prefs.setGridVisible(false);
      PlanComponent plan=new PlanComponent(h,prefs,null);plan.setScale(.56f);
      plan.setBackground(Color.WHITE);plan.setForeground(new Color(30,43,50));plan.setSelectedItemsOutlinePainted(false);
      Dimension d=plan.getPreferredSize();plan.setSize(d);
      BufferedImage im=new BufferedImage(d.width,d.height,BufferedImage.TYPE_INT_RGB);
      Graphics2D g=im.createGraphics();g.setColor(Color.WHITE);g.fillRect(0,0,d.width,d.height);plan.paint(g);g.dispose();
      ImageIO.write(im,"png",new File(dir,"house-main-floor-plan.png"));
      try(FileOutputStream out=new FileOutputStream(new File(dir,"house-main-floor-plan.svg"))) {plan.exportToSVG(out);}
      System.out.printf("NATIVE_PLAN_RENDER %dx%d%n",d.width,d.height);
    }
    System.exit(0);
  }
}
