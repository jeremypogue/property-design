package propertydesign;

import com.eteks.sweethome3d.model.*;
import com.eteks.sweethome3d.model.Label;
import com.eteks.sweethome3d.plugin.*;
import com.eteks.sweethome3d.j3d.ModelManager;
import com.eteks.sweethome3d.j3d.HomePieceOfFurniture3D;
import java.awt.*;
import java.awt.event.*;
import java.awt.geom.*;
import java.util.*;
import java.util.List;
import javax.swing.*;
import javax.swing.undo.*;

/** A live projection of the current Home. No copies or flattened model levels. */
public class WholePropertyPlan extends Plugin {
  private JFrame window;
  private SitePanel panel;
  public PluginAction[] getActions() {
    return new PluginAction[]{new PluginAction(){
      {putPropertyValue(Property.NAME,"Whole property 2D");putPropertyValue(Property.MENU,"Tools");putPropertyValue(Property.SHORT_DESCRIPTION,"Live site plan: move buildings and solar without changing their elevations");setEnabled(true);}
      public void execute(){showPlan();}
    }};
  }
  private void showPlan() {
    if(window!=null){window.setVisible(true);window.toFront();return;}
    window=new JFrame("Whole property 2D - "+(getHome().getName()==null?"current model":new java.io.File(getHome().getName()).getName()));
    panel=new SitePanel(getHome(),getUndoableEditSupport(),()->getHomeController().undo(),()->getHomeController().redo(),()->getHomeController().save());
    window.setContentPane(panel);window.setSize(1250,900);window.setLocationByPlatform(true);window.setDefaultCloseOperation(WindowConstants.DISPOSE_ON_CLOSE);
    window.addWindowListener(new WindowAdapter(){public void windowClosed(WindowEvent e){panel.stop();panel=null;window=null;}});
    window.setVisible(true);
  }
  public void destroy(){if(window!=null)window.dispose();}

  public static boolean visible(Selectable item) {
    if(item instanceof Elevatable){Level l=((Elevatable)item).getLevel();if(l!=null&&(!l.isViewable()||l.getName().startsWith("CHECK -")||l.getName().startsWith("ARCHIVE -")))return false;}
    if(item instanceof HomePieceOfFurniture){HomePieceOfFurniture f=(HomePieceOfFurniture)item;return f.isVisible()&&!"registered_terrain".equals(f.getProperty("propertyDesign.role"));}
    return true;
  }
  public static List<Selectable> all(Home h){List<Selectable> r=new ArrayList<>();r.addAll(h.getFurniture());r.addAll(h.getWalls());r.addAll(h.getRooms());r.addAll(h.getPolylines());r.addAll(h.getDimensionLines());r.addAll(h.getLabels());return r;}
  public static Shape shape(Selectable s){Path2D.Float p=new Path2D.Float();float[][] points=s.getPoints();for(int i=0;i<points.length;i++){if(i==0)p.moveTo(points[i][0],points[i][1]);else p.lineTo(points[i][0],points[i][1]);}if(!(s instanceof Polyline)||((Polyline)s).isClosedPath())p.closePath();return p;}
  public static class Entity {
    public final String name;public final List<Selectable> members;
    Entity(String name,List<Selectable> members){this.name=name;this.members=members;}
    public String toString(){return name;}
    public Rectangle2D bounds(){Rectangle2D b=null;for(Selectable s:members)if(visible(s)){Rectangle2D q=shape(s).getBounds2D();if(b==null)b=(Rectangle2D)q.clone();else b.add(q);}return b==null?new Rectangle2D.Double():b;}
    public boolean contains(float x,float y,float margin){for(Selectable s:members)if(visible(s)&&s.containsPoint(x,y,margin))return true;return false;}
  }
  static String levelName(Selectable s){return s instanceof Elevatable&&((Elevatable)s).getLevel()!=null?((Elevatable)s).getLevel().getName():"";}
  public static List<Entity> entities(Home h){
    List<Entity> out=new ArrayList<>();List<Selectable> all=all(h);
    for(String prefix:new String[]{"BARN -","SHED -"}){List<Selectable> m=new ArrayList<>();for(Selectable s:all)if(levelName(s).startsWith(prefix))m.add(s);if(!m.isEmpty())out.add(new Entity(prefix.startsWith("BARN")?"Barn - whole building":"Shed - whole building",m));}
    String[][] storageReferences={
      {"polyline-89a08548-c531-4ce7-a036-697c967869d6","dimensionLine-3e76033a-ad40-4b84-b84a-0632b2237088","dimensionLine-1cb3c506-ed8c-4ae3-ad54-207d558bc30e","label-1bcf4657-7795-47f8-a5f3-59c47d777544"},
      {"polyline-98197cac-a891-4809-a5f6-fd2137b18356","dimensionLine-d792ab2a-548b-4d69-950b-830747615385","dimensionLine-b37c4561-7489-483b-a4b3-383a53b1964a","label-f6a5b949-72d1-4fb4-9df4-50ee35efbc5b"}};
    for(HomePieceOfFurniture f:h.getFurniture()){
      String role=f.getProperty("propertyDesign.role"),key=f.getProperty("propertyDesign.componentKey");String name=null;int storage=-1;
      if("proposed_movable_building".equals(role))name="Proposed building - 25 x 100 ft";
      else if("solar_array".equals(role))name="Solar section "+f.getProperty("propertyDesign.section")+" - 42 panels";
      else if("storage-0".equals(key)){name="Hay storage - 25 x 50 ft";storage=0;}
      else if("storage-1".equals(key)){name="Bedding storage - 30 x 40 ft";storage=1;}
      else if((levelName(f).startsWith("PLANNING -")||levelName(f).startsWith("PROPOSED -"))&&f.isMovable())name=f.getName().replace('+',' ');
      if(name!=null){List<Selectable> m=new ArrayList<>();m.add(f);if(storage>=0)for(Selectable s:all)if(s instanceof HomeObject&&Arrays.asList(storageReferences[storage]).contains(((HomeObject)s).getId()))m.add(s);out.add(new Entity(name,m));}
    }
    return out;
  }
  /** Snapshot geometry only. All level, elevation, size and content fields stay intact. */
  public static class Position {
    final Selectable s;final float[][] points;final float x,y,angle,nx,ny;final List<Position> children=new ArrayList<>();
    Position(Selectable s){this.s=s;points=s.getPoints();float xx=0,yy=0,aa=0,nnx=0,nny=0;
      if(s instanceof HomePieceOfFurniture){HomePieceOfFurniture f=(HomePieceOfFurniture)s;xx=f.getX();yy=f.getY();aa=f.getAngle();if(f instanceof HomeFurnitureGroup)for(HomePieceOfFurniture c:((HomeFurnitureGroup)f).getFurniture())children.add(new Position(c));}
      else if(s instanceof Label){Label l=(Label)s;xx=l.getX();yy=l.getY();aa=l.getAngle();}
      else if(s instanceof Room){nnx=((Room)s).getNameXOffset();nny=((Room)s).getNameYOffset();}
      x=xx;y=yy;angle=aa;nx=nnx;ny=nny;
    }
    float[] transform(float x,float y,double cx,double cy,double a,float dx,float dy){return new float[]{(float)(cx+Math.cos(a)*(x-cx)-Math.sin(a)*(y-cy)+dx),(float)(cy+Math.sin(a)*(x-cx)+Math.cos(a)*(y-cy)+dy)};}
    public void apply(double cx,double cy,double a,float dx,float dy){
      if(s instanceof HomePieceOfFurniture){HomePieceOfFurniture f=(HomePieceOfFurniture)s;float[] q=transform(x,y,cx,cy,a,dx,dy);f.setAngle(angle+(float)a);f.setX(q[0]);f.setY(q[1]);for(Position c:children)c.apply(cx,cy,a,dx,dy);}
      else if(s instanceof Wall)throw new IllegalStateException("Wall requires WallPosition");
      else if(s instanceof Room){Room r=(Room)s;r.setPoints(transformed(cx,cy,a,dx,dy));r.setNameXOffset((float)(Math.cos(a)*nx-Math.sin(a)*ny));r.setNameYOffset((float)(Math.sin(a)*nx+Math.cos(a)*ny));}
      else if(s instanceof Polyline)((Polyline)s).setPoints(transformed(cx,cy,a,dx,dy));
      else if(s instanceof Label){Label l=(Label)s;float[] q=transform(x,y,cx,cy,a,dx,dy);l.setX(q[0]);l.setY(q[1]);l.setAngle(angle+(float)a);}
      else throw new IllegalStateException("Unsupported movable item: "+s.getClass().getSimpleName());
    }
    float[][] transformed(double cx,double cy,double a,float dx,float dy){float[][] q=new float[points.length][];for(int i=0;i<q.length;i++)q[i]=transform(points[i][0],points[i][1],cx,cy,a,dx,dy);return q;}
  }
  public static Position capture(Selectable s){
    if(s instanceof Wall){Wall w=(Wall)s;final float x1=w.getXStart(),y1=w.getYStart(),x2=w.getXEnd(),y2=w.getYEnd();return new Position(s){public void apply(double cx,double cy,double a,float dx,float dy){float[] p=transform(x1,y1,cx,cy,a,dx,dy),q=transform(x2,y2,cx,cy,a,dx,dy);w.setXStart(p[0]);w.setYStart(p[1]);w.setXEnd(q[0]);w.setYEnd(q[1]);}};}
    if(s instanceof DimensionLine){DimensionLine d=(DimensionLine)s;final float x1=d.getXStart(),y1=d.getYStart(),x2=d.getXEnd(),y2=d.getYEnd();return new Position(s){public void apply(double cx,double cy,double a,float dx,float dy){float[] p=transform(x1,y1,cx,cy,a,dx,dy),q=transform(x2,y2,cx,cy,a,dx,dy);d.setXStart(p[0]);d.setYStart(p[1]);d.setXEnd(q[0]);d.setYEnd(q[1]);}};}
    return new Position(s);
  }
  public static class Change extends AbstractUndoableEdit {
    final Entity entity;final List<Position> before=new ArrayList<>();final double cx,cy,angle;final float dx,dy;
    public Change(Entity e,float dx,float dy,double angle){entity=e;Rectangle2D b=e.bounds();cx=b.getCenterX();cy=b.getCenterY();this.dx=dx;this.dy=dy;this.angle=angle;for(Selectable s:e.members)before.add(capture(s));}
    public void apply(){try{for(Position p:before)p.apply(cx,cy,angle,dx,dy);}catch(RuntimeException e){restore();throw e;}}
    public void restore(){for(Position p:before)p.apply(cx,cy,0,0,0);}
    public void undo(){super.undo();restore();}
    public void redo(){super.redo();apply();}
    public String getPresentationName(){return (angle==0?"Move ":"Rotate ")+entity.name;}
  }

  public static class SitePanel extends JPanel {
    final Home home;final UndoableEditSupport undo;final Canvas canvas=new Canvas();final JLabel status=new JLabel("Drag a building or solar section. Mouse wheel zooms; drag empty space to pan. Escape cancels a drag.");
    final JComboBox<Entity> choice=new JComboBox<>();final JCheckBox contours=new JCheckBox("Contours",false),details=new JCheckBox("Interior detail",false),snap=new JCheckBox("Snap 1 ft",true);
    final javax.swing.Timer timer;List<Entity> entities;Entity selected;Change drag;Point press;Point2D worldPress;double panX,panY,scale=.065;boolean fitted;
    final Map<String,Shape> footprintCache=Collections.synchronizedMap(new HashMap<String,Shape>());
    final Set<String> failedFootprints=Collections.synchronizedSet(new HashSet<String>());
    javax.swing.SwingWorker<Void,Void> footprintWorker;
    public SitePanel(Home h,UndoableEditSupport undo,Runnable undoAction,Runnable redoAction){this(h,undo,undoAction,redoAction,()->{});}
    public SitePanel(Home h,UndoableEditSupport undo,Runnable undoAction,Runnable redoAction,Runnable saveAction){
      super(new BorderLayout());home=h;this.undo=undo;entities=entities(h);for(Entity e:entities)choice.addItem(e);choice.setSelectedIndex(-1);
      JPanel bar=new JPanel(new FlowLayout(FlowLayout.LEFT));bar.add(new JLabel("Move:"));bar.add(choice);
      addButton(bar,"Fit buildings",()->{fitted=false;canvas.repaint();});addButton(bar,"-",()->zoom(.8,null));addButton(bar,"+",()->zoom(1.25,null));
      addButton(bar,"Rotate -5°",()->rotate(-5));addButton(bar,"Rotate +5°",()->rotate(5));addButton(bar,"Undo",undoAction);addButton(bar,"Redo",redoAction);addButton(bar,"Save model",saveAction);
      JPanel options=new JPanel(new FlowLayout(FlowLayout.LEFT));options.add(snap);options.add(contours);options.add(details);options.add(new JLabel("  Levels and elevations stay unchanged. Terrain does not regrade when objects move."));
      JPanel bars=new JPanel(new GridLayout(0,1));bars.add(bar);bars.add(options);add(bars,BorderLayout.NORTH);add(canvas,BorderLayout.CENTER);status.setBorder(BorderFactory.createEmptyBorder(7,10,7,10));add(status,BorderLayout.SOUTH);
      choice.addActionListener(e->{selected=(Entity)choice.getSelectedItem();home.setSelectedItems(selected==null?Collections.<Selectable>emptyList():selected.members);canvas.repaint();});contours.addActionListener(e->canvas.repaint());details.addActionListener(e->canvas.repaint());
      canvas.setFocusable(true);canvas.getInputMap(JComponent.WHEN_FOCUSED).put(KeyStroke.getKeyStroke("ESCAPE"),"cancel");canvas.getActionMap().put("cancel",new AbstractAction(){public void actionPerformed(ActionEvent e){cancelDrag();}});
      bind("control Z","undo",undoAction);bind("control Y","redo",redoAction);bind("control S","save",saveAction);
      MouseAdapter mouse=new MouseAdapter(){
        public void mousePressed(MouseEvent e){if(!SwingUtilities.isLeftMouseButton(e))return;canvas.requestFocusInWindow();press=e.getPoint();worldPress=world(press);selected=pick((float)worldPress.getX(),(float)worldPress.getY());choice.setSelectedItem(selected);if(selected!=null){drag=new Change(selected,0,0,0);home.setSelectedItems(selected.members);status.setText("Moving "+selected.name+". Height and level stay unchanged; adjust elevation separately for sloping ground.");}canvas.repaint();}
        public void mouseDragged(MouseEvent e){if(press==null)return;if(drag!=null){Point2D q=world(e.getPoint());float dx=(float)(q.getX()-worldPress.getX()),dy=(float)(q.getY()-worldPress.getY());if(snap.isSelected()){dx=Math.round(dx/30.48f)*30.48f;dy=Math.round(dy/30.48f)*30.48f;}for(Position p:drag.before)p.apply(drag.cx,drag.cy,0,dx,dy);}else{panX+=e.getX()-press.x;panY+=e.getY()-press.y;press=e.getPoint();}canvas.repaint();}
        public void mouseReleased(MouseEvent e){if(drag!=null){Rectangle2D current=drag.entity.bounds();float dx=(float)(current.getCenterX()-drag.cx),dy=(float)(current.getCenterY()-drag.cy);drag.restore();if(Math.abs(dx)+Math.abs(dy)>.001){Change done=new Change(drag.entity,dx,dy,0);done.apply();undo.postEdit(done);status.setText("Moved "+done.entity.name+". The same objects changed in 3D. Save from the main Sweet Home 3D window.");}drag=null;}press=null;canvas.repaint();}
        public void mouseWheelMoved(MouseWheelEvent e){zoom(Math.pow(1.13,-e.getPreciseWheelRotation()),e.getPoint());}
      };canvas.addMouseListener(mouse);canvas.addMouseMotionListener(mouse);canvas.addMouseWheelListener(mouse);
      refreshFootprints();
      timer=new javax.swing.Timer(350,e->{if(isShowing()){refreshEntities();canvas.repaint();}});timer.start();
    }
    public void stop(){cancelDrag();timer.stop();footprintWorker.cancel(true);}
    void bind(String key,String name,Runnable action){getInputMap(JComponent.WHEN_IN_FOCUSED_WINDOW).put(KeyStroke.getKeyStroke(key),name);getActionMap().put(name,new AbstractAction(){public void actionPerformed(ActionEvent e){try{action.run();}catch(CannotUndoException|CannotRedoException unavailable){status.setText("Nothing to "+name+".");}}});}
    void addButton(JPanel p,String label,Runnable action){JButton b=new JButton(label);b.addActionListener(e->{try{action.run();}catch(CannotUndoException|CannotRedoException noEdit){status.setText("Nothing to "+label.toLowerCase()+".");}catch(RuntimeException failed){status.setText("Action failed: "+failed.getMessage());JOptionPane.showMessageDialog(this,failed.toString(),"Site-plan action failed",JOptionPane.ERROR_MESSAGE);}});p.add(b);}
    String entitySignature(List<Entity> list){StringBuilder b=new StringBuilder();for(Entity e:list){b.append(e.name);for(Selectable s:e.members)b.append(((HomeObject)s).getId());}return b.toString();}
    void refreshEntities(){if(drag!=null)return;List<Entity> current=entities(home);if(!entitySignature(current).equals(entitySignature(entities))){String name=selected==null?null:selected.name;entities=current;choice.removeAllItems();for(Entity e:entities)choice.addItem(e);choice.setSelectedIndex(-1);if(name!=null)for(Entity e:entities)if(e.name.equals(name))choice.setSelectedItem(e);refreshFootprints();}}
    void refreshFootprints(){if(footprintWorker!=null&&!footprintWorker.isDone())return;footprintWorker=new javax.swing.SwingWorker<Void,Void>(){protected Void doInBackground(){loadFootprints();return null;}protected void done(){try{get();if(!failedFootprints.isEmpty())status.setText("Some model outlines could not load; bounding outlines are shown. Geometry is unchanged.");}catch(java.util.concurrent.CancellationException canceled){}catch(Exception failed){status.setText("Model outlines could not finish loading; bounding outlines are shown. "+failed.getMessage());}canvas.repaint();}};footprintWorker.execute();}
    void cancelDrag(){if(drag!=null)drag.restore();drag=null;press=null;canvas.repaint();status.setText("Drag canceled; original position restored.");}
    void rotate(int degrees){if(selected==null)return;Change c=new Change(selected,0,0,Math.toRadians(degrees));c.apply();undo.postEdit(c);canvas.repaint();}
    void zoom(double factor,Point at){if(at==null)at=new Point(canvas.getWidth()/2,canvas.getHeight()/2);Point2D w=world(at);scale=Math.max(.005,Math.min(1.0,scale*factor));panX=at.x-w.getX()*scale;panY=at.y-w.getY()*scale;canvas.repaint();}
    Point2D world(Point p){return new Point2D.Double((p.x-panX)/scale,(p.y-panY)/scale);}
    Entity pick(float x,float y){for(int i=entities.size()-1;i>=0;i--)if(entities.get(i).contains(x,y,(float)(5/scale)))return entities.get(i);return null;}
    Rectangle2D focusBounds(){Rectangle2D b=null;for(Selectable s:all(home))if(visible(s)&&!(s instanceof Polyline)&&!(s instanceof Label)&&!(s instanceof DimensionLine)){Rectangle2D q=shape(s).getBounds2D();if(q.getWidth()>20000||q.getHeight()>20000)continue;if(b==null)b=(Rectangle2D)q.clone();else b.add(q);}return b==null?new Rectangle2D.Double(-5000,-5000,10000,10000):b;}
    Color color(HomePieceOfFurniture f){String role=f.getProperty("propertyDesign.role"),key=f.getProperty("propertyDesign.componentKey");if("solar_module".equals(role)||"solar_array".equals(role))return new Color(46,85,117);if("proposed_movable_building".equals(role))return new Color(72,148,170);if(key!=null&&key.startsWith("storage-"))return new Color(168,153,130);if(f.getColor()!=null)return new Color(f.getColor());if(levelName(f).startsWith("BARN"))return new Color(165,153,129);if(levelName(f).startsWith("SHED"))return new Color(142,146,145);return new Color(188,191,181);}
    String footprintKey(HomePieceOfFurniture f){return f.getModel().toString()+":"+f.getWidth()+":"+f.getDepth()+":"+f.getHeight()+":"+Arrays.deepHashCode(f.getModelRotation())+":"+f.isModelMirrored();}
    void loadFootprints(){List<HomePieceOfFurniture> pieces=new ArrayList<>();for(HomePieceOfFurniture f:home.getFurniture())if(f instanceof HomeFurnitureGroup)pieces.addAll(((HomeFurnitureGroup)f).getAllFurniture());else pieces.add(f);
      for(HomePieceOfFurniture f:pieces){if(Thread.currentThread().isInterrupted())return;if(!visible(f)||f instanceof HomeFurnitureGroup||f.getWidth()*f.getDepth()<80000)continue;String key=footprintKey(f);if(footprintCache.containsKey(key)||failedFootprints.contains(key))continue;
        try{HomePieceOfFurniture c=f.clone();c.setLevel(null);c.setX(0);c.setY(0);c.setElevation(0);c.setAngle(0);ModelManager.getInstance().loadModel(c.getModel());Shape area=ModelManager.getInstance().getAreaOnFloor(new HomePieceOfFurniture3D(c,new Home(),false,true));footprintCache.put(key,area);}catch(Exception ex){failedFootprints.add(key);System.err.println("Whole property 2D: using bounding outline for "+f.getName()+": "+ex);}
      }
    }
    Shape footprint(HomePieceOfFurniture f){String key=footprintKey(f);Shape local=footprintCache.get(key);if(local==null){if(f.getWidth()*f.getDepth()>=80000&&!failedFootprints.contains(key))refreshFootprints();return shape(f);}AffineTransform t=AffineTransform.getTranslateInstance(f.getX(),f.getY());t.rotate(f.getAngle());return t.createTransformedShape(local);}
    void furniture(Graphics2D g,HomePieceOfFurniture f){if(!visible(f)||"solar_supports".equals(f.getProperty("propertyDesign.role")))return;if(f instanceof HomeFurnitureGroup){List<HomePieceOfFurniture> children=new ArrayList<>(((HomeFurnitureGroup)f).getFurniture());Collections.sort(children,Comparator.comparingDouble(q->q.getGroundElevation()+q.getHeight()));for(HomePieceOfFurniture c:children)furniture(g,c);return;}String ln=levelName(f),key=f.getProperty("propertyDesign.componentKey");if(details.isSelected()&&(ln.equals("roof")||ln.equals("gables")||ln.contains(" - roof")||ln.contains("photo-built roof")||(key!=null&&key.contains("roof"))))return;if(!details.isSelected()&&f.getWidth()*f.getDepth()<80000&&!("solar_module".equals(f.getProperty("propertyDesign.role"))))return;Shape s=footprint(f);g.setColor(color(f));g.fill(s);g.setColor(new Color(70,76,73));g.setStroke(new BasicStroke((float)(.8/scale)));g.draw(s);}
    class Canvas extends JPanel {
      Canvas(){setBackground(new Color(244,243,237));}
      protected void paintComponent(Graphics gg){super.paintComponent(gg);Graphics2D g=(Graphics2D)gg.create();g.setRenderingHint(RenderingHints.KEY_ANTIALIASING,RenderingHints.VALUE_ANTIALIAS_ON);
        if(!fitted&&getWidth()>0){Rectangle2D b=focusBounds();scale=Math.min((getWidth()-160)/b.getWidth(),(getHeight()-150)/b.getHeight());scale=Math.max(.005,Math.min(.3,scale));panX=getWidth()/2-b.getCenterX()*scale;panY=getHeight()/2-b.getCenterY()*scale;fitted=true;}
        g.translate(panX,panY);g.scale(scale,scale);Rectangle2D area=new Rectangle2D.Double(-panX/scale,-panY/scale,getWidth()/scale,getHeight()/scale);g.setStroke(new BasicStroke((float)(.5/scale)));g.setColor(new Color(218,221,210));double spacing=1524;
        for(double x=Math.floor(area.getMinX()/spacing)*spacing;x<area.getMaxX();x+=spacing)g.draw(new Line2D.Double(x,area.getMinY(),x,area.getMaxY()));for(double y=Math.floor(area.getMinY()/spacing)*spacing;y<area.getMaxY();y+=spacing)g.draw(new Line2D.Double(area.getMinX(),y,area.getMaxX(),y));
        for(Polyline p:home.getPolylines())if(visible(p)&&(contours.isSelected()||!levelName(p).contains("contours"))){g.setColor(levelName(p).contains("pond")?new Color(111,154,177):new Color(183,180,156));g.setStroke(new BasicStroke((float)(1/scale)));g.draw(shape(p));}
        for(Room r:home.getRooms())if(visible(r)&&r.isFloorVisible()){g.setColor(r.getFloorColor()==null?new Color(215,212,198):new Color(r.getFloorColor()));g.fill(shape(r));g.setColor(new Color(170,169,156));g.draw(shape(r));}
        for(Wall w:home.getWalls())if(visible(w)){g.setColor(new Color(128,126,116));g.fill(shape(w));}
        List<HomePieceOfFurniture> sorted=new ArrayList<>(home.getFurniture());Collections.sort(sorted,Comparator.comparingDouble(f->f.getGroundElevation()+f.getHeight()));for(HomePieceOfFurniture f:sorted)furniture(g,f);
        if(selected!=null){g.setStroke(new BasicStroke((float)(3/scale)));g.setColor(new Color(222,116,32));for(Selectable s:selected.members)if(visible(s))g.draw(shape(s));}
        g.dispose();Graphics2D label=(Graphics2D)gg.create();label.setRenderingHint(RenderingHints.KEY_ANTIALIASING,RenderingHints.VALUE_ANTIALIAS_ON);label.setFont(new Font("SansSerif",Font.BOLD,12));
        for(Entity e:entities){Rectangle2D b=e.bounds();int x=(int)(panX+b.getCenterX()*scale),y=(int)(panY+b.getMaxY()*scale+18);String name=e.name;int w=label.getFontMetrics().stringWidth(name);label.setColor(new Color(255,255,255,215));label.fillRoundRect(x-w/2-5,y-13,w+10,19,5,5);label.setColor(new Color(42,55,55));label.drawString(name,x-w/2,y);}
        Rectangle2D house=null;for(Wall w:home.getWalls())if(levelName(w).equals("main floor")){if(house==null)house=shape(w).getBounds2D();else house.add(shape(w).getBounds2D());}if(house!=null){label.setColor(new Color(42,55,55));label.drawString("House",(int)(panX+house.getCenterX()*scale-18),(int)(panY+house.getMaxY()*scale+18));}
        label.setFont(new Font("SansSerif",Font.PLAIN,12));label.setColor(new Color(65,75,70));int length=(int)(1524*scale);label.drawLine(25,getHeight()-35,25+length,getHeight()-35);label.drawLine(25,getHeight()-40,25,getHeight()-30);label.drawLine(25+length,getHeight()-40,25+length,getHeight()-30);label.drawString("50 ft  |  Live model positions",25,getHeight()-13);
        double north=home.getCompass().getNorthDirection();int xx=getWidth()-48,yy=58;double dx=Math.sin(north)*28,dy=-Math.cos(north)*28;label.setStroke(new BasicStroke(2));label.drawLine(xx,yy,xx+(int)dx,yy+(int)dy);label.fillOval(xx+(int)dx-3,yy+(int)dy-3,6,6);label.drawString("N",xx+(int)dx-4,yy+(int)dy-8);label.dispose();
      }
    }
  }
}
