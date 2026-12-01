import com.eteks.sweethome3d.io.*;
import com.eteks.sweethome3d.model.*;
import com.eteks.sweethome3d.j3d.*;
import javax.media.j3d.*;
import java.util.*;
public class InspectTerrain {
 static void visit(Node n){
  if(n instanceof Shape3D){Shape3D s=(Shape3D)n;Appearance a=s.getAppearance();System.out.println("SHAPE "+s.getBounds()+" texture="+(a==null?null:a.getTexture())+" geometry="+s.numGeometries());}
  if(n instanceof Group){Enumeration e=((Group)n).getAllChildren();while(e.hasMoreElements())visit((Node)e.nextElement());}
 }
 public static void main(String[] a)throws Exception{
  Home h=new HomeFileRecorder().readHome(a[0]);
  for(HomePieceOfFurniture f:h.getFurniture())if(f.getName().startsWith("Site terrain")){
   System.out.println("visible="+f.isVisible()+" levelvisible="+f.getLevel().isViewable()+" ground="+f.getGroundElevation());
   BranchGroup b=ModelManager.getInstance().loadModel(f.getModel());
   System.out.println("RAW BOUNDS "+ModelManager.getInstance().getBounds(b));visit(b);
   HomePieceOfFurniture3D piece=new HomePieceOfFurniture3D(f,h,true,true);System.out.println("PLACED BOUNDS "+ModelManager.getInstance().getBounds(piece));
  }
  System.exit(0);
 }
}
