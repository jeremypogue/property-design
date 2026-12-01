import com.eteks.sweethome3d.io.*;
import com.eteks.sweethome3d.model.*;
import com.eteks.sweethome3d.j3d.*;
public class InspectBarnMaterials {
 public static void main(String[] a)throws Exception{
  Home h=new HomeFileRecorder().readHome(a[0]);
  for(HomePieceOfFurniture f:h.getFurniture())if(f.getName().equals("simple+stainless+steal+horse+stall")){
   System.out.println(f.getName());
   for(HomeMaterial m:ModelManager.getInstance().getMaterials(ModelManager.getInstance().loadModel(f.getModel())))System.out.println(m.getName()+" | color="+m.getColor()+" | texture="+(m.getTexture()==null?null:m.getTexture().getName()));
   break;
  }
  System.exit(0);
 }
}
