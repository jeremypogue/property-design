import com.eteks.sweethome3d.io.*;
import com.eteks.sweethome3d.model.*;
import java.io.*;
import java.util.*;

/** Bounded finish revision; does not infer dimensions from the perspective photo. */
public class RefinePoolFromPhoto {
  static final String SOURCE="20260623_204242.jpg; original EXIF 2026-06-23 20:42:42";
  static final List<String> changes=new ArrayList<>();
  static void evidence(HomeObject o,String note){
    o.setProperty("propertyDesign.poolPhotoReference",SOURCE);
    o.setProperty("propertyDesign.poolPhotoChange",note);
    changes.add(o.getId()+"\t"+note);
  }
  public static void main(String[] a)throws Exception{
    Home h=new HomeFileRecorder().readHome(a[0]);
    for(Room r:h.getRooms()){
      if(r.getId().equals("room-d5b05a3c-e89c-4b7b-96a5-0609edf58efa") || r.getId().equals("room-f4c73865-77ca-411f-9271-5e7c6989e037")){
        r.setFloorColor(0x197B9B);r.setFloorTexture(null);r.setFloorShininess(.6f);
        if(r.getId().equals("room-f4c73865-77ca-411f-9271-5e7c6989e037"))r.setName("Spa - surface elevation unresolved");
        evidence(r,"Representative blue water display color replaces violet. Dimensions and surface elevation retained; night lighting is not a calibrated daytime color reference.");
      }
    }
    Set<String> pavilion=new HashSet<>(Arrays.asList("pieceOfFurniture-901cb085-12e6-4d8b-a6d5-809d18d8e5ee","pieceOfFurniture-2fba56b3-5ef6-4789-8626-3c43d37bea9e","pieceOfFurniture-8715653a-c126-42d5-932c-3467a93bbe15"));
    for(HomePieceOfFurniture f:h.getFurniture()){
      if("registered_terrain".equals(f.getProperty("propertyDesign.role")))f.setModelCenteredAtOrigin(false);
      if(pavilion.contains(f.getId())){
        f.setColor(0x78685E);f.setTexture(null);f.setShininess(0f);
        evidence(f,"Representative weathered wood color. Original framing retained; solid shingled roof, curved braces and stone column bases visible in the finished photo still require reconstruction.");
      }
    }
    Set<String> fences=new HashSet<>(Arrays.asList("wall-b1ea067f-07c6-46c6-99d3-9a16dc7b2ca6","wall-1abce046-e73a-4699-bed9-d2bea58493f6","wall-ea63ef36-23e2-4a31-b1a0-d9e89d413434"));
    for(Wall w:h.getWalls())if(fences.contains(w.getId())){
      w.setLeftSideColor(0x695344);w.setRightSideColor(0x695344);
      w.setLeftSideTexture(null);w.setRightSideTexture(null);
      evidence(w,"Representative brown wood privacy-fence color. Original wall geometry retained; scalloped picket tops and boards are not modeled by this solid-wall representation.");
    }
    ArrayList<Camera> cameras=new ArrayList<>(h.getStoredCameras());
    Camera close=IntegrateTerrain.camera("Pool - finished photo comparison",2750,2400,4380,3910,1100,3410);
    cameras.add(close);h.setStoredCameras(cameras);h.getTopCamera().setCamera(close);h.setCamera(h.getTopCamera());
    h.setName("Pogue property - pool photo finish revision");
    h.setProperty("propertyDesign.poolPhotoStatus","FINISH_REFERENCE_ONLY_GEOMETRY_INCOMPLETE");
    h.setProperty("propertyDesign.poolPhotoPending","Photo confirms roofed timber pavilions, stone column bases, raised spillover spa, light paving and kitchen/bar. Roofs, braces, column bases, spa water elevation/spillway and measured pool/spa dimensions remain unfinished. Current water/wood colors are representative only.");
    h.setSelectedItems(Collections.emptyList());
    try(DefaultHomeOutputStream out=new DefaultHomeOutputStream(new FileOutputStream(a[1]),9,ContentRecording.INCLUDE_ALL_CONTENT,true,new HomeXMLExporter())){out.writeHome(h);}
    Home check=new HomeFileRecorder().readHome(a[1]);
    if(check.getWalls().size()!=h.getWalls().size() || check.getRooms().size()!=h.getRooms().size() || check.getFurniture().size()!=h.getFurniture().size())throw new IOException("Native reopen mismatch");
    try(PrintWriter out=new PrintWriter(a[2])){out.println("object_id\tchange");for(String s:changes)out.println(s);}
    System.out.println("Saved and natively reopened pool finish revision; "+changes.size()+" objects annotated; geometry incomplete.");
    System.exit(0);
  }
}
