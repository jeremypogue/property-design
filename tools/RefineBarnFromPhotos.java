import com.eteks.sweethome3d.io.*;
import com.eteks.sweethome3d.model.*;
import com.eteks.sweethome3d.j3d.*;
import java.io.*;
import java.util.*;

/** Finishes supported by the owner's photographs; retains the starting layout. */
public class RefineBarnFromPhotos {
 static Home h; static Home source; static ArrayList<String> changed=new ArrayList<>();
 static final int RED=0x8D343F, WHITE=0xD7D7CF, BLUE=0x304876, BROWN=0x987650, METAL=0x999EA2;
 static String sid(HomeObject o){return o.getProperty("propertyDesign.sourceObjectId");}
 static void evidence(HomeObject o,String refs,String note){
  o.setProperty("propertyDesign.photoReferences",refs);
  o.setProperty("propertyDesign.photoRefinement",note);
  changed.add(o.getId()+"\t"+refs+"\t"+note);
 }
 static Wall wall(int index){String id=new ArrayList<Wall>(source.getWalls()).get(index).getId();for(Wall w:h.getWalls())if(id.equals(sid(w)))return w;throw new IllegalArgumentException("Missing wall "+index);}
 static Room room(int index){String id=source.getRooms().get(index).getId();for(Room r:h.getRooms())if(id.equals(sid(r)))return r;throw new IllegalArgumentException("Missing room "+index);}
 static void left(Wall w,int color){w.setLeftSideTexture(null);w.setLeftSideColor(color);w.setLeftSideShininess(0f);}
 static void right(Wall w,int color){w.setRightSideTexture(null);w.setRightSideColor(color);w.setRightSideShininess(0f);}
 static void woodRight(Wall w,HomeTexture wood){w.setRightSideTexture(wood);w.setRightSideColor(null);}
 static Wall split(Wall w,float t){
  // Keep the original start-to-end center line and thickness; only subdivide for finishes.
  Wall next=w.getWallAtEnd();float ex=w.getXEnd(),ey=w.getYEnd();
  float x=w.getXStart()+(ex-w.getXStart())*t,y=w.getYStart()+(ey-w.getYStart())*t;
  Wall tail=(Wall)Home.duplicate(Collections.singletonList(w)).get(0);
  tail.setXStart(x);tail.setYStart(y);tail.setXEnd(ex);tail.setYEnd(ey);
  h.addWall(tail);tail.setLevel(w.getLevel());
  w.setXEnd(x);w.setYEnd(y);w.setWallAtEnd(tail);tail.setWallAtStart(w);tail.setWallAtEnd(next);
  if(next!=null){if(next.getWallAtStart()==w)next.setWallAtStart(tail);if(next.getWallAtEnd()==w)next.setWallAtEnd(tail);}
  tail.setProperty("propertyDesign.originalSegmentId",w.getId());
  evidence(w,"191,217,275,282,284","Original wall divided at the existing room boundary for different finishes; center-line geometry and total extent retained.");
  evidence(tail,"191,217,275,282,284","Continuation of original wall; subdivided for finish zoning only.");
  return tail;
 }
 static void floor(Room r,String name,int color,float shininess,String refs){
  r.setName(name);r.setNameStyle(new TextStyle(24));r.setAreaVisible(false);
  r.setFloorTexture(null);r.setFloorColor(color);r.setFloorShininess(shininess);
  evidence(r,refs,"Photo-based representative color and sheen. Exact coating, marbling and color calibration are not reproduced; v8 footprint retained.");
 }
 public static void main(String[] a)throws Exception{
  h=new HomeFileRecorder().readHome(a[0]);source=new HomeFileRecorder().readHome(a[1]);
  // Preserve the terrain export flag, which this recorder normalizes on read.
  for(HomePieceOfFurniture f:h.getFurniture())if("registered_terrain".equals(f.getProperty("propertyDesign.role")))f.setModelCenteredAtOrigin(false);
  HomeTexture pine=new ArrayList<Wall>(source.getWalls()).get(2).getRightSideTexture();
  floor(room(1),"Stable aisle - v8 footprint",0xA59B86,0f,"191,204,225");
  floor(room(2),"Lounge / tack / kitchen - v8 footprint",BROWN,.35f,"139,153,216,217,218");
  floor(room(4),"Workshop - v8 footprint",BLUE,.65f,"210,211,212,222,223,224");
  // Wall 0 crosses the stable area and lounge. Split at the retained lounge partition.
  Wall longSide=wall(0), loungeSide=split(longSide,24.97f/80.51f);
  left(longSide,WHITE);woodRight(longSide,pine);left(loungeSide,WHITE);right(loungeSide,RED);
  evidence(longSide,"191,282,284","Light exterior cladding and wood stable-side lining; existing catalog pine is a representative wood finish.");
  evidence(loungeSide,"217,282","Red lounge interior and light exterior cladding; representative colors from photographs.");
  Wall parkingSide=wall(1),stallSide=split(parkingSide,(79.84f-24.81f)/(79.84f+.19f));
  left(parkingSide,WHITE);right(parkingSide,WHITE);left(stallSide,WHITE);woodRight(stallSide,pine);
  evidence(parkingSide,"222,275","Light cladding on the workshop/parking side; unchanged openings and dimensions.");
  evidence(stallSide,"191,275","Wood lining inside the retained stall area; light exterior cladding.");
  Wall gable=wall(2);left(gable,WHITE);woodRight(gable,pine);evidence(gable,"191,206,275","Wood stable-end interior and light exterior; openings remain from v8 and need reconciliation.");
  Wall endLounge=wall(21);left(endLounge,WHITE);right(endLounge,RED);evidence(endLounge,"216,217","Red end wall of the retained lounge footprint; exterior light cladding.");
  Wall otherGable=wall(22);left(otherGable,WHITE);evidence(otherGable,"275,284","Light exterior cladding; interior retained where photo-to-room match is unresolved.");
  Wall loungePartition=wall(16);left(loungePartition,RED);right(loungePartition,WHITE);evidence(loungePartition,"191,216,217","Red lounge face; light stable-side face by the glazed connection.");
  for(int index:new int[]{44,45,46,47,19}){
   Wall w=wall(index);left(w,RED);right(w,WHITE);
   evidence(w,"216,217,219,222","Red lounge face and light finish on the opposite face; dimensions and openings retained.");
  }
  Wall shortOverlap=wall(17);left(shortOverlap,WHITE);right(shortOverlap,RED);evidence(shortOverlap,"217,219","Matching finish on the reverse-oriented overlapping source partition; source overlap retained for later geometry reconciliation.");
  for(int index:new int[]{11,18}){Wall w=wall(index);left(w,WHITE);right(w,WHITE);evidence(w,"191,222,223,224","Light workshop/aisle cladding finish from photos; wall geometry unchanged.");}
  for(HomePieceOfFurniture f:h.getFurniture())if(f.getLevel()!=null&&f.getLevel().getName().startsWith("BARN -")){
   if(f.getName().equals("roof_bnl_notxt")){
    f.setColor(METAL);f.setTexture(null);f.setShininess(.25f);
    evidence(f,"275,282","Silver-gray roof appearance from photographs; existing roof dimensions/profile retained pending reconciliation.");
   }
   if(f.getName().equals("simple+stainless+steal+horse+stall")){
    ArrayList<HomeMaterial> materials=new ArrayList<>();
    if(f.getModelMaterials()!=null)materials.addAll(Arrays.asList(f.getModelMaterials()));
    for(HomeMaterial m:ModelManager.getInstance().getMaterials(ModelManager.getInstance().loadModel(f.getModel())))
     if(m.getName().equals("metal_stall_door_rod_front_")||m.getName().equals("Pdm_Lf_Artemide_Stainless")||m.getName().startsWith("__Metal_Aluminum_Anodized")){
      materials.removeIf(old->old.getName().equals(m.getName()));materials.add(new HomeMaterial(m.getName(),0xFF222222,null,.15f));
     }
    f.setModelMaterials(materials.toArray(new HomeMaterial[0]));f.setName("Horse stall - v8 geometry / photo finish");
    evidence(f,"175,191,193,203,257","Black grille/frame finish from construction photos. Generic stall geometry and source dimensions remain provisional.");
   }
  }
  Properties p=new Properties();try(InputStream in=new FileInputStream("output/site-assets/site.properties")){p.load(in);}
  double sourceAngle=.2969200415,rotation=Double.parseDouble(p.getProperty("barnRotation"));
  double sx=Double.parseDouble(p.getProperty("barnSourceX")),sy=Double.parseDouble(p.getProperty("barnSourceY"));
  double tx=Double.parseDouble(p.getProperty("barnX")),ty=Double.parseDouble(p.getProperty("barnY"));
  java.util.function.BiFunction<Double,Double,float[]> point=(u,v)->{
   double px=18195.371+30.48*(Math.cos(sourceAngle)*u-Math.sin(sourceAngle)*v)-sx;
   double py=10293.459+30.48*(Math.sin(sourceAngle)*u+Math.cos(sourceAngle)*v)-sy;
   return new float[]{(float)(tx+Math.cos(rotation)*px-Math.sin(rotation)*py),(float)(ty+Math.sin(rotation)*px+Math.cos(rotation)*py)};
  };
  float z=Float.parseFloat(p.getProperty("barnElevation"));
  float[] eye=point.apply(25.,-115.),target=point.apply(40.,20.);
  Camera view=IntegrateTerrain.camera("Barn - photo finish review",eye[0],eye[1],z+2100,target[0],target[1],z+180);
  ArrayList<Camera> cameras=new ArrayList<>(h.getStoredCameras());cameras.add(view);h.setStoredCameras(cameras);
  h.setName("Pogue property - barn photo finish revision");
  h.setProperty("propertyDesign.photoArchive","Three Oaks-1-001.zip; 356 images and 7 videos. Construction photos, historical maps and design renders are indexed separately in output/construction-photo-review.");
  h.setProperty("propertyDesign.photoReviewStatus","VISIBLE_FINISH_REFINEMENT_ONLY_LAYOUT_INCOMPLETE");
  h.setProperty("propertyDesign.photoReviewPending","Photo-documented porch, vaulted ceilings, stall count and partitions, gable openings, later solar arrays/storage and grading still require geometry reconciliation. Older source design renderings are not as-built evidence.");
  h.setSelectedItems(Collections.emptyList());
  try(DefaultHomeOutputStream out=new DefaultHomeOutputStream(new FileOutputStream(a[2]),9,ContentRecording.INCLUDE_ALL_CONTENT,true,new HomeXMLExporter())){out.writeHome(h);}
  Home check=new HomeFileRecorder().readHome(a[2]);
  if(check.getWalls().size()!=h.getWalls().size()||check.getFurniture().size()!=h.getFurniture().size())throw new IOException("Native reread mismatch");
  try(PrintWriter out=new PrintWriter(new FileWriter(a[3]))){out.println("object_id\tphoto_review_ids\tchange");for(String s:changed)out.println(s);}
  System.out.println("PHOTO_FINISH_SAVED walls="+check.getWalls().size()+" rooms="+check.getRooms().size()+" furniture="+check.getFurniture().size()+" changeRecords="+changed.size());
  System.exit(0);
 }
}
