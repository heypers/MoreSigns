package org.heypers.moresigns;

import java.io.*;
import java.lang.reflect.*;
import java.nio.charset.StandardCharsets;
import java.util.*;
import java.util.function.Predicate;

public final class CatalogueAddon {
    private static final String DL = "de.mrjulsen.mcdragonlib.";
    private static final String TC = "de.mrjulsen.trafficcraft.";
    private static final String COMPONENT = "net.minecraft.network.chat.Component";
    private static final String RESOURCE = "net.minecraft.resources.ResourceLocation";
    private static final String BUTTON = DL+"client.gui.widgets.components.DLToggleButton";
    private static final String TOOLTIP = DL+"client.gui.widgets.components.DLTooltip";
    private static final String TEXTURE = DL+"client.util.DLTexture";
    private static final String SPRITE = DL+"client.util.DLSprite";
    private static final String CLICK = DL+"client.gui.events.DLGuiStandardEvents$ClickEvent";
    private static final String SHAPE = TC+"block.data.TrafficSignShape";
    private static final String REF = TC+"data.NamedTrafficSignTextureReference";
    private static final String CODEC = REF+"$BuildInTrafficSignCodec";
    private static final System.Logger LOG = System.getLogger("MoreSigns/TrafficCraft");
    private record Sign(int group, String shape, int id, int width, int height, String number, String name, String key) {
        String path() { return "textures/block/sign/"+shape+"/"+shape+id+".png"; }
    }
    private final Object screen;
    private final Object inner;
    private final Object scrollbar;
    private final Object left;
    private final Object right;
    private final Object stack;
    private final Object item;
    private final List<Sign> signs;
    private final Map<Integer,Object> tabs = new LinkedHashMap<>();
    private CatalogueAddon(Object screen) throws Exception {
        this.screen=screen;
        inner=get(screen,"innerPanel"); scrollbar=get(screen,"scrollbar");
        left=get(screen,"leftBookmarksPanel"); right=get(screen,"rightBookmarksPanel");
        stack=get(screen,"stack"); item=get(screen,"item");
        signs=readSigns();
    }

    public static CatalogueAddon attach(Object screen) {
        try {
            if (!Boolean.TRUE.equals(get(screen,"creative"))) return null;
            CatalogueAddon addon=new CatalogueAddon(screen);
            addon.addTabs();
            return addon;
        } catch(Exception ex) {
            LOG.log(System.Logger.Level.ERROR,"Unable to add catalogue categories", ex);
            return null;
        }
    }
    private static List<Sign> readSigns() throws IOException {
        List<Sign> signs=new ArrayList<>();
        try(InputStream in=CatalogueAddon.class.getResourceAsStream("/assets/moresigns/signs.tsv")) {
            if(in==null) throw new FileNotFoundException("signs.tsv");
            try(BufferedReader br=new BufferedReader(new InputStreamReader(in,StandardCharsets.UTF_8))) {
                for(String line;(line=br.readLine())!=null;) {
                    if(line.isBlank()) continue;
                    String[] a=line.split("\\t",-1);
                    if(a.length!=8) throw new IOException("Invalid catalogue row");
                    signs.add(new Sign(Integer.parseInt(a[0]),a[1],Integer.parseInt(a[2]),Integer.parseInt(a[3]),Integer.parseInt(a[4]),a[5],a[6],a[7]));
                }
            }
        }
        return List.copyOf(signs);
    }
    private void addTabs() throws Exception {
        for(int group=1; group<=8; group++) {
            final int category=group;
            Sign sample=signs.stream().filter(s->s.group==category).findFirst().orElse(null);
            if(sample==null) continue;
            Object button=makeButton(44,14);
            property(button,"text",literal("RU "+group));
            property(button,"icon",sprite(sample,12));
            property(button,"tooltip",tooltip(translatable("gui.moresigns.category."+group)));
            click(button,()->showSafely(category));
            tabs.put(category,button);
            invoke(right,"addComponent",button);
        }
    }
    public void reset() {
        for(Object tab:tabs.values()) {
            try {property(tab,"checked",false);} catch(Exception e) {LOG.log(System.Logger.Level.WARNING,"Unable to reset category",e);}
        }
    }
    private void showSafely(int category) {
        try {show(category);} catch(Exception ex) {
            LOG.log(System.Logger.Level.ERROR,"Unable to open sign category "+category,ex);
            try {invoke(screen,"loadTextures");} catch(Exception e) {LOG.log(System.Logger.Level.WARNING,"Unable to restore catalogue",e);}
        }
    }
    private void show(int category) throws Exception {
        Class<?> bookmark=type(TC+"client.screen.TrafficSignPatternSelectionScreen$Bookmark");
        for(Object panel:List.of(left,right)) {
            Object marks=invoke(panel,"getComponentsOfType",bookmark,true);
            if(marks instanceof Iterable<?> all) for(Object mark:all) put(mark,"selected",false);
        }
        for(var entry:tabs.entrySet()) property(entry.getValue(),"checked",entry.getKey()==category);
        invoke(inner,"clearComponents");
        List<Sign> group=signs.stream().filter(s->s.group==category).toList();
        for(Sign sign:group) {
            Object button=makeButton(18,18);
            property(button,"text",literal(""));
            property(button,"icon",sprite(sign,16));
            property(button,"iconAlignment",enumValue(DL+"data.ETextAlignment","CENTER"));
            property(button,"inputConsumptionPolicy",(Predicate<Object>)c->!"SCROLL".equals(String.valueOf(c)));
            property(button,"tooltip",tooltip(literal(sign.number+" — "+sign.name)));
            click(button,()->selectSafely(sign));
            invoke(inner,"addComponent",button);
        }
        property(scrollbar,"screenSize",108);
        property(scrollbar,"max",((group.size()+5)/6)*18);
        property(scrollbar,"value",0D);
    }
    private void selectSafely(Sign sign) {
        try {
            Object shape=enumValue(SHAPE,sign.shape.toUpperCase(Locale.ROOT));
            Object codec=construct(CODEC,shape,sign.id,(short)sign.width,(short)sign.height);
            Object reference=callStatic(REF,"ofBuildIn",sign.number+" — "+sign.name,codec);
            invoke(item,"setCustomImage",stack,reference);
            put(screen,"selectedShape",shape);
        } catch(Exception ex) {LOG.log(System.Logger.Level.ERROR,"Unable to select "+sign.key,ex);}
    }
    private static Object makeButton(int width,int height) throws Exception {
        Object b=construct(BUTTON,0,0,width,height);
        property(b,"componentRenderer",staticField(DL+"client.gui.widgets.render.VanillaSimpleButtonRenderer","VANILLA_BUTTON_BROWN"));
        property(b,"radioButtonMode",true);
        return b;
    }
    private static Object sprite(Sign sign,int size) throws Exception {
        Object resource=callStatic(RESOURCE,"fromNamespaceAndPath","trafficcraft",sign.path());
        Object texture=construct(TEXTURE,resource,sign.width,sign.height);
        return construct(SPRITE,texture,size,size,0,0,sign.width,sign.height);
    }
    private static Object literal(String s) throws Exception {return callStatic(COMPONENT,"literal",s);}
    private static Object translatable(String s) throws Exception {return callStatic(COMPONENT,"translatable",s);}
    private static Object tooltip(Object component) throws Exception {return construct(TOOLTIP,List.of(component),200);}
    private static void click(Object button,Runnable action) throws Exception {
        Class<?> click=type(CLICK);
        for(Method m:button.getClass().getMethods()) {
            if(!m.getName().equals("addEventListener")||m.getParameterCount()!=2) continue;
            Class<?>[] p=m.getParameterTypes();
            if(p[0]!=Class.class||!p[1].isInterface()) continue;
            Object proxy=Proxy.newProxyInstance(p[1].getClassLoader(),new Class<?>[]{p[1]},(obj,method,args)-> {
                if(method.getDeclaringClass()==Object.class) return switch(method.getName()) {
                    case "hashCode" -> System.identityHashCode(obj);
                    case "equals" -> obj==args[0];
                    case "toString" -> "MoreSignsClickListener";
                    default -> null;
                };
                if(method.isDefault()) return InvocationHandler.invokeDefault(obj,method,args==null?new Object[0]:args);
                action.run();
                return method.getReturnType()==boolean.class||method.getReturnType()==Boolean.class?Boolean.FALSE:null;
            });
            m.setAccessible(true); m.invoke(button,click,proxy); return;
        }
        throw new NoSuchMethodException("addEventListener(Class,listener)");
    }
    private static Class<?> type(String name) throws ClassNotFoundException {return Class.forName(name,true,CatalogueAddon.class.getClassLoader());}
    @SuppressWarnings({"rawtypes","unchecked"}) private static Object enumValue(String type,String value) throws Exception {return Enum.valueOf((Class)type(type),value);}
    private static Field field(Class<?> c,String name) throws NoSuchFieldException {
        for(Class<?> x=c;x!=null;x=x.getSuperclass()) try {Field f=x.getDeclaredField(name);f.setAccessible(true);return f;} catch(NoSuchFieldException ignored){}
        throw new NoSuchFieldException(c.getName()+"."+name);
    }
    private static Object get(Object o,String name) throws Exception {return field(o.getClass(),name).get(o);}
    private static void put(Object o,String name,Object value) throws Exception {field(o.getClass(),name).set(o,value);}
    private static Object staticField(String c,String name) throws Exception {return field(type(c),name).get(null);}
    private static void property(Object o,String name,Object value) throws Exception {invoke(get(o,name),"set",value);}
    private static Object construct(String c,Object... args) throws Exception {
        Class<?> cls=type(c);
        for(Constructor<?> ctor:cls.getConstructors()) if(match(ctor.getParameterTypes(),args)) return ctor.newInstance(args);
        throw new NoSuchMethodException(c+" constructor "+Arrays.toString(args));
    }
    private static Object callStatic(String c,String name,Object...args) throws Exception {return call(type(c),null,name,args);}
    private static Object invoke(Object o,String name,Object...args) throws Exception {return call(o.getClass(),o,name,args);}
    private static Object call(Class<?> c,Object o,String name,Object[]args) throws Exception {
        Method best=null; int score=-1;
        for(Method m:c.getMethods()) {
            if(!m.getName().equals(name)||Modifier.isStatic(m.getModifiers())!=(o==null)||!match(m.getParameterTypes(),args)) continue;
            int s=specificity(m.getParameterTypes(),args); if(s>score){best=m;score=s;}
        }
        if(best==null) for(Class<?> x=c;x!=null;x=x.getSuperclass()) for(Method m:x.getDeclaredMethods()) {
            if(!m.getName().equals(name)||Modifier.isStatic(m.getModifiers())!=(o==null)||!match(m.getParameterTypes(),args)) continue;
            int s=specificity(m.getParameterTypes(),args); if(s>score){best=m;score=s;}
        }
        if(best==null) throw new NoSuchMethodException(c.getName()+"."+name+" "+Arrays.toString(args));
        best.setAccessible(true); return best.invoke(o,args);
    }
    private static int specificity(Class<?>[] p,Object[] a) {int s=0;for(int i=0;i<p.length;i++) if(a[i]!=null&&box(p[i])==a[i].getClass())s+=2;else if(p[i]!=Object.class)s++;return s;}
    private static boolean match(Class<?>[] p,Object[] a) {if(p.length!=a.length)return false;for(int i=0;i<p.length;i++)if(a[i]==null?p[i].isPrimitive():!box(p[i]).isAssignableFrom(a[i].getClass()))return false;return true;}
    private static Class<?> box(Class<?> t) {
        if(!t.isPrimitive())return t;
        if(t==int.class)return Integer.class;if(t==short.class)return Short.class;if(t==boolean.class)return Boolean.class;
        if(t==double.class)return Double.class;if(t==float.class)return Float.class;if(t==long.class)return Long.class;
        if(t==byte.class)return Byte.class;if(t==char.class)return Character.class;return t;
    }
}
