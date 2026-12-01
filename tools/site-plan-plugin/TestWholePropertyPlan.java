package propertydesign;
import com.eteks.sweethome3d.io.*;
import com.eteks.sweethome3d.model.*;
import com.eteks.sweethome3d.swing.HomeComponent3D;
import java.awt.*;
import java.awt.event.*;
import java.awt.geom.*;
import java.awt.image.BufferedImage;
import java.io.*;
import java.util.*;
import java.util.List;
import javax.imageio.ImageIO;
import javax.swing.*;
import javax.swing.undo.*;

/** Tests operate on a loaded copy; the source file is never written. */
public class TestWholePropertyPlan {
  static void layout(Container c){c.doLayout();for(Component x:c.getComponents())if(x instanceof Container)layout((Container)x);}
  static void require(boolean ok,String message){if(!ok)throw new AssertionError(message);}
  static List<Selectable> deep(Home h){List<Selectable> s=WholePropertyPlan.all(h);List<Selectable> more=new ArrayList<>();for(Selectable i:s)if(i instanceof HomeFurnitureGroup)more.addAll(((HomeFurnitureGroup)i).getAllFurniture());s.addAll(more);return s;}
  static Map<String,double[]> state(Home h){Map<String,double[]> out=new LinkedHashMap<>();for(Selectable s:deep(h)){if(!(s instanceof HomeObject))continue;List<Double> n=new ArrayList<>();for(float[] p:s.getPoints()){n.add((double)p[0]);n.add((double)p[1]);}if(s instanceof Elevatable){Level l=((Elevatable)s).getLevel();n.add(l==null?-1d:(double)l.getElevation());}if(s instanceof HomePieceOfFurniture){HomePieceOfFurniture f=(HomePieceOfFurniture)s;for(double v:new double[]{f.getX(),f.getY(),f.getAngle(),f.getElevation(),f.getWidth(),f.getDepth(),f.getHeight()})n.add(v);}else if(s instanceof Wall)n.add((double)((Wall)s).getHeight());double[] v=new double[n.size()];for(int i=0;i<v.length;i++)v[i]=n.get(i);out.put(((HomeObject)s).getId(),v);}return out;}
  static void same(Map<String,double[]> a,Map<String,double[]> b,String label){require(a.keySet().equals(b.keySet()),label+" object IDs changed");double max=0;for(String id:a.keySet()){double[] x=a.get(id),y=b.get(id);require(x.length==y.length,label+" geometry length");for(int i=0;i<x.length;i++){double d=Math.abs(x[i]-y[i]);max=Math.max(d,max);require(d<.025,label+" geometry changed "+id+" index "+i+" "+x[i]+" -> "+y[i]);}}System.out.println(label+" passed; max float difference cm/rad "+max);}
  public static void main(String[] args)throws Exception{
    Home h=new HomeFileRecorder().readHome(args[0]);File out=new File("output/site-plan");out.mkdirs();Map<String,double[]> original=state(h);List<WholePropertyPlan.Entity> entities=WholePropertyPlan.entities(h);System.out.println("LIVE ENTITIES "+entities);
    for(WholePropertyPlan.Entity e:entities){WholePropertyPlan.Change c=new WholePropertyPlan.Change(e,304.8f,-152.4f,Math.toRadians(10));c.apply();for(Selectable s:e.members)if(s instanceof HomePieceOfFurniture){HomePieceOfFurniture f=(HomePieceOfFurniture)s;double[] before=original.get(f.getId());require(Math.abs(f.getElevation()-before[before.length-4])<.001,"elevation changed");}c.undo();same(original,state(h),"Move/rotate/undo "+e.name);c.redo();c.undo();same(original,state(h),"Redo/undo "+e.name);}
    UndoableEditSupport support=new UndoableEditSupport();UndoManager manager=new UndoManager();support.addUndoableEditListener(manager);
    WholePropertyPlan.SitePanel[] panel={null};BufferedImage im=new BufferedImage(1400,950,BufferedImage.TYPE_INT_RGB);
    SwingUtilities.invokeAndWait(()->{panel[0]=new WholePropertyPlan.SitePanel(h,support,()->manager.undo(),()->manager.redo());panel[0].setSize(1400,950);layout(panel[0]);});
    panel[0].footprintWorker.get(90,java.util.concurrent.TimeUnit.SECONDS);
    SwingUtilities.invokeAndWait(()->{Graphics2D g=im.createGraphics();panel[0].printAll(g);g.dispose();});ImageIO.write(im,"png",new File(out,"whole-property-2d-preview.png"));
    System.out.println("Projected model footprints: "+panel[0].footprintCache.size()+"; fallbacks: "+panel[0].failedFootprints.size());
    if(args.length>1&&args[1].equals("preview-only")){SwingUtilities.invokeAndWait(()->panel[0].stop());System.exit(0);}
    WholePropertyPlan.Entity proposed=entities.stream().filter(e->e.name.startsWith("Proposed")).findFirst().get();HomePieceOfFurniture piece=(HomePieceOfFurniture)proposed.members.get(0);float px=piece.getX(),py=piece.getY(),z=piece.getGroundElevation();
    HomeComponent3D view=new HomeComponent3D(h);view.startOffscreenImagesCreation();view.getOffScreenImage(300,200);Thread.sleep(1500);ImageIO.write(view.getOffScreenImage(1000,700),"png",new File(out,"live-drag-before-3d.png"));
    SwingUtilities.invokeAndWait(()->{WholePropertyPlan.SitePanel p=panel[0];int x=(int)Math.round(p.panX+px*p.scale),y=(int)Math.round(p.panY+py*p.scale);long now=System.currentTimeMillis();p.canvas.dispatchEvent(new MouseEvent(p.canvas,MouseEvent.MOUSE_PRESSED,now,InputEvent.BUTTON1_DOWN_MASK,x,y,1,false,MouseEvent.BUTTON1));p.canvas.dispatchEvent(new MouseEvent(p.canvas,MouseEvent.MOUSE_DRAGGED,now+20,InputEvent.BUTTON1_DOWN_MASK,x+90,y-35,0,false,MouseEvent.NOBUTTON));p.canvas.dispatchEvent(new MouseEvent(p.canvas,MouseEvent.MOUSE_RELEASED,now+40,0,x+90,y-35,1,false,MouseEvent.BUTTON1));});
    require(Math.hypot(piece.getX()-px,piece.getY()-py)>30,"Mouse drag did not move actual 3D object");require(Math.abs(piece.getGroundElevation()-z)<.001,"Mouse drag changed height");require(manager.canUndo(),"Mouse drag missing shared undo");Thread.sleep(1000);ImageIO.write(view.getOffScreenImage(1000,700),"png",new File(out,"live-drag-after-3d.png"));
    for(HomePieceOfFurniture f:h.getFurniture())if("registered_terrain".equals(f.getProperty("propertyDesign.role")))f.setModelCenteredAtOrigin(false);
    File moved=new File(out,"verification-moved-copy.sh3d");try(DefaultHomeOutputStream stream=new DefaultHomeOutputStream(new FileOutputStream(moved),9,ContentRecording.INCLUDE_ALL_CONTENT,true,new HomeXMLExporter())){stream.writeHome(h);}
    Home reopened=new HomeFileRecorder().readHome(moved.toString());same(state(h),state(reopened),"Save/reopen moved model");
    SwingUtilities.invokeAndWait(()->manager.undo());same(original,state(h),"Mouse drag and shared undo");
    SwingUtilities.invokeAndWait(()->{WholePropertyPlan.SitePanel p=panel[0];int x=(int)Math.round(p.panX+px*p.scale),y=(int)Math.round(p.panY+py*p.scale);long now=System.currentTimeMillis();p.canvas.dispatchEvent(new MouseEvent(p.canvas,MouseEvent.MOUSE_PRESSED,now,InputEvent.BUTTON1_DOWN_MASK,x,y,1,false,MouseEvent.BUTTON1));p.canvas.dispatchEvent(new MouseEvent(p.canvas,MouseEvent.MOUSE_DRAGGED,now+10,InputEvent.BUTTON1_DOWN_MASK,x+40,y,0,false,MouseEvent.NOBUTTON));p.cancelDrag();});same(original,state(h),"Cancel interrupted drag");
    SwingUtilities.invokeAndWait(()->panel[0].stop());view.endOffscreenImagesCreation();System.out.println("PASS: Combined view, actual mouse-event drag to same 3D Home, stable elevations, shared undo/redo, cancel, native save/reopen.");System.exit(0);
  }
}
