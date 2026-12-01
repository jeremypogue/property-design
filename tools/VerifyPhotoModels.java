import com.eteks.sweethome3d.io.*;
import com.eteks.sweethome3d.model.*;
import com.eteks.sweethome3d.j3d.*;
import javax.media.j3d.*;
import java.io.*;

/** Validate each reconstructed mesh with the same loader used by the native viewer. */
public class VerifyPhotoModels {
  public static void main(String[] args)throws Exception{
    Home h=new HomeFileRecorder().readHome(args[0]);int count=0,errors=0;
    for(HomePieceOfFurniture f:h.getFurniture()) {
      String key=f.getProperty("propertyDesign.componentKey");if(key==null)continue;
      try {
        BranchGroup model=ModelManager.getInstance().loadModel(f.getModel());
        if(model.numChildren()==0)throw new IOException("Empty model");
        System.out.println("LOADED "+key+" "+ModelManager.getInstance().getSize(model));count++;
      }catch(Exception e){System.out.println("FAILED "+key);e.printStackTrace(System.out);errors++;
        try {new OBJLoader().load(((com.eteks.sweethome3d.tools.URLContent)f.getModel()).getURL());}
        catch(Exception direct){System.out.println("Direct OBJ parser:");direct.printStackTrace(System.out);}
        break;
      }
    }
    System.out.println("Native meshes loaded: "+count+"; errors: "+errors);
    System.exit(errors==0&&count==26?0:1);
  }
}
