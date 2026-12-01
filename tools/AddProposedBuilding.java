import com.eteks.sweethome3d.io.*;
import com.eteks.sweethome3d.model.*;
import com.eteks.sweethome3d.tools.URLContent;
import com.eteks.sweethome3d.j3d.ModelManager;
import java.io.*;
import java.net.URL;
import java.util.*;

/** Add a single movable planning building while retaining the owner's saved edits. */
public class AddProposedBuilding {
  static Properties p=new Properties();
  static float v(String key){return Float.parseFloat(p.getProperty(key));}
  static float[] transform(float x,float y,HomePieceOfFurniture f,float ox,float oy){
    float dx=x-ox,dy=y-oy;double a=f.getAngle();
    return new float[]{f.getX()+(float)(Math.cos(a)*dx-Math.sin(a)*dy),f.getY()+(float)(Math.sin(a)*dx+Math.cos(a)*dy)};
  }
  public static void main(String[] a)throws Exception{
    File target=new File(a[1]);if(target.exists())throw new IOException("Refusing to overwrite an existing model: "+target);
    Home h=new HomeFileRecorder().readHome(a[0]);int before=h.getFurniture().size();
    File dir=new File("output/proposed-building-assets");try(InputStream in=new FileInputStream(new File(dir,"proposal.properties"))){p.load(in);}
    HomePieceOfFurniture[] storage=new HomePieceOfFurniture[2];
    for(HomePieceOfFurniture f:h.getFurniture()){
      if("registered_terrain".equals(f.getProperty("propertyDesign.role")))f.setModelCenteredAtOrigin(false);
      String key=f.getProperty("propertyDesign.componentKey");
      if("storage-0".equals(key))storage[0]=f;if("storage-1".equals(key))storage[1]=f;
    }
    // Align static storage references with the owner's saved shell positions.
    String[] outlineIds={"polyline-89a08548-c531-4ce7-a036-697c967869d6","polyline-98197cac-a891-4809-a5f6-fd2137b18356"};
    String[][] dimIds={{"dimensionLine-3e76033a-ad40-4b84-b84a-0632b2237088","dimensionLine-1cb3c506-ed8c-4ae3-ad54-207d558bc30e"},{"dimensionLine-d792ab2a-548b-4d69-950b-830747615385","dimensionLine-b37c4561-7489-483b-a4b3-383a53b1964a"}};
    String[] labelIds={"label-1bcf4657-7795-47f8-a5f3-59c47d777544","label-f6a5b949-72d1-4fb4-9df4-50ee35efbc5b"};
    float[] ox={-3337.8945f,-5123.369f},oy={-5143.1805f,-4913.965f};
    for(int i=0;i<2;i++){
      HomePieceOfFurniture f=storage[i];if(f==null)throw new IOException("Missing owner storage building "+i);
      for(Polyline q:h.getPolylines())if(q.getId().equals(outlineIds[i])){float[][] pts=q.getPoints();for(int j=0;j<pts.length;j++)pts[j]=transform(pts[j][0],pts[j][1],f,ox[i],oy[i]);q.setPoints(pts);}
      for(DimensionLine d:h.getDimensionLines())if(Arrays.asList(dimIds[i]).contains(d.getId())){
        float[] s=transform(d.getXStart(),d.getYStart(),f,ox[i],oy[i]),e=transform(d.getXEnd(),d.getYEnd(),f,ox[i],oy[i]);d.setXStart(s[0]);d.setYStart(s[1]);d.setXEnd(e[0]);d.setYEnd(e[1]);
      }
      for(Label l:h.getLabels())if(l.getId().equals(labelIds[i])){l.setX(f.getX());l.setY(f.getY());l.setText(i==0?"HAY 25 x 50 ft - owner placement":"BEDDING 30 x 40 ft - owner placement");}
    }
    for(Level l:h.getLevels())if(l.getName().equals("LOCATION CHECK - hay and bedding (confirmed sizes)"))l.setName("Storage footprints - owner-confirmed locations");
    Level planning=new Level("PROPOSED - movable 25 x 100 ft building",v("level_elevation_cm"),0,0);h.addLevel(planning);
    HomePieceOfFurniture f=new HomePieceOfFurniture(new CatalogPieceOfFurniture("PROPOSED - 25 x 100 ft - MOVE ME",new URLContent(new File(dir,"icon.png").toURI().toURL()),new URLContent(new URL("jar:"+new File(dir,"proposed-25x100.zip").toURI().toURL()+"!/building.obj")),v("length_cm"),v("width_cm"),v("ridge_height_cm"),true,false));
    f.setX(v("x"));f.setY(v("y"));f.setAngle(v("angle"));f.setElevation(0);f.setMovable(true);f.setNameVisible(true);f.setNameStyle(new TextStyle(48));f.setBackFaceShown(false);
    f.setDescription("Proposed building: user-confirmed 25 x 100 ft footprint. Single movable object for siting. Placeholder 12-ft eaves / 3:12 gable roof; no openings or construction design specified. Center 125 ft south of barn initially, long side parallel. Starting elevation matches existing terrain at center; adjust elevation when moving over slopes.");
    f.setProperty("propertyDesign.role","proposed_movable_building");f.setProperty("propertyDesign.confirmedFootprintFt","25 x 100");f.setProperty("propertyDesign.verticalGeometry","PROVISIONAL_12_FT_EAVES_3_12_GABLE");
    h.addPieceOfFurniture(f);f.setLevel(planning);h.setSelectedLevel(planning);h.setSelectedItems(Collections.singletonList(f));
    h.getEnvironment().setAllLevelsVisible(true);
    ArrayList<Camera> cameras=new ArrayList<>(h.getStoredCameras());
    Camera view=IntegrateTerrain.camera("PLANNING - proposed 25 x 100 south of barn",-10000,-11500,9300,-2700,-3500,3550);cameras.add(view);h.setStoredCameras(cameras);h.getTopCamera().setCamera(view);h.setCamera(h.getTopCamera());
    h.setName("Pogue property - proposed 25 x 100 building");
    h.setProperty("propertyDesign.currentRevision","Owner storage placements preserved; one movable proposed 25x100-foot building added south of barn; old storage plan references aligned.");
    // Test native movement on a clone; the saved building remains at its start position.
    HomePieceOfFurniture moved=f.clone();moved.move(100,200);moved.setAngle(moved.getAngle()+.2f);
    if(!f.isMovable()||Math.abs(moved.getWidth()-3048)>0.001||Math.abs(moved.getDepth()-762)>0.001||Math.abs(moved.getX()-f.getX()-100)>.01||Math.abs(moved.getY()-f.getY()-200)>.01)throw new IOException("Move/rotation/size check failed");
    System.out.println("Proposed model size cm: "+ModelManager.getInstance().getSize(ModelManager.getInstance().loadModel(f.getModel())));
    try(DefaultHomeOutputStream out=new DefaultHomeOutputStream(new FileOutputStream(target),9,ContentRecording.INCLUDE_ALL_CONTENT,true,new HomeXMLExporter())){out.writeHome(h);}
    Home check=new HomeFileRecorder().readHome(target.toString());
    if(check.getFurniture().size()!=before+1)throw new IOException("Unexpected furniture count after native reopen");
    HomePieceOfFurniture saved=check.getFurniture().stream().filter(q->"proposed_movable_building".equals(q.getProperty("propertyDesign.role"))).findFirst().get();
    ModelManager.getInstance().loadModel(saved.getModel());
    if(!saved.isMovable()||Math.abs(saved.getWidth()-3048)>.001||Math.abs(saved.getDepth()-762)>.001)throw new IOException("Saved building dimension or movement mismatch");
    System.out.println("Saved and natively reopened one movable 25 x 100-ft building. Owner storage geometry retained; plan annotations aligned.");System.exit(0);
  }
}
