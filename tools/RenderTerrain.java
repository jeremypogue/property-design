import com.eteks.sweethome3d.io.*;
import com.eteks.sweethome3d.model.*;
import com.eteks.sweethome3d.swing.*;
import javax.imageio.ImageIO;
import java.io.*;

/** Native 3D render of the saved terrain model and embedded assets. */
public class RenderTerrain {
  static void preload(HomePieceOfFurniture f)throws Exception {
    if(f instanceof HomeFurnitureGroup){for(HomePieceOfFurniture child:((HomeFurnitureGroup)f).getFurniture())preload(child);}
    else com.eteks.sweethome3d.j3d.ModelManager.getInstance().loadModel(f.getModel());
  }
  public static void main(String[] a)throws Exception{
    Home h=new HomeFileRecorder().readHome(a[0]);
    for(Level l:h.getLevels())if(l.getName().startsWith("CHECK -"))l.setViewable(false);
    if(a.length>2){
      for(Camera c:h.getStoredCameras())if(c.getName().equals(a[2])){h.getTopCamera().setCamera(c);break;}
    }
    if(a.length>3 && a[3].equals("barn-cutaway")){
      for(Level l:h.getLevels())if(!l.getName().equals("BARN - main floor")&&!l.getName().equals("BARN - supporting floor reference"))l.setViewable(false);
      Camera c=IntegrateTerrain.camera("Barn interior inspection",-3900,1800,8900,-1850,-1540,3536);
      h.getTopCamera().setCamera(c);
    }
    h.setCamera(h.getTopCamera());h.getEnvironment().setAllLevelsVisible(true);
    for(HomePieceOfFurniture f:h.getFurniture())if(f.getName().startsWith("Site terrain")||f.getProperty("propertyDesign.componentKey")!=null||"solar_array".equals(f.getProperty("propertyDesign.role")))
      preload(f);
    HomeComponent3D view=new HomeComponent3D(h);view.startOffscreenImagesCreation();
    view.getOffScreenImage(400,300);
    Thread.sleep(3000);
    ImageIO.write(view.getOffScreenImage(1800,1200),"png",new File(a[1]));
    view.endOffscreenImagesCreation();System.out.println("NATIVE_TERRAIN_RENDER "+a[1]);System.exit(0);
  }
}
