package fakestar;

import net.fabricmc.loader.api.FabricLoader;
import net.minecraft.client.Minecraft; // Minecraft
import net.minecraft.unmapped.C_91543234; // ServerListEntry
import net.minecraft.unmapped.C_69136080; // LiteralText
import net.minecraft.unmapped.C_51094326; // ChatGui
import java.util.Locale;

public final class FakeStar {
    private static final Settings settings = new Settings(FabricLoader.getInstance().getConfigDir().resolve("fakestar.properties"));
    private static Display display;

    private static String address;
    private static boolean hypixel;

    private static String title, lastLevel, lastOutput;
    private static boolean bedWars;
    private static long seen;

    public static String row(String raw, String heading) {
        if (heading==null || raw==null || raw.length()>512) return raw;
        if (!heading.equals(title)) {
            title=heading;
            bedWars=Sidebar.bedWars(title);
            lastLevel=lastOutput=null;
        }
        seen=System.nanoTime();
        if (raw.indexOf(':')<0 && raw.indexOf('：')<0) return raw;
        if (raw.equals(lastLevel) && lastOutput!=null) return lastOutput;
        String plain=Sidebar.clean(raw,null).toLowerCase(Locale.ROOT);
        if (!plain.contains("level") && !plain.contains("star")) return raw;
        lastLevel=raw;
        lastOutput=null;
        if (!settings.enabled || !bedWars || client()==null) return raw;
        return lastOutput=Sidebar.replace(raw,settings.level);
    }

    private static String diagnostics() {
        if (title==null || System.nanoTime()-seen>5000000000L) return "§eNo recent scoreboard rows. Open a Bed Wars lobby and try again.";
        return "§7Enabled="+settings.enabled+" Hypixel="+(client()!=null)+" Bed Wars="+bedWars+
            " Changed="+(lastOutput!=null && !lastOutput.equals(lastLevel))+
            "\n§7Title: "+title.replace('§','&')+"\n§7Level row: "+(lastLevel==null?"not found":lastLevel.replace('§','&'));
    }

    private static Minecraft client() {
        Minecraft mc = Minecraft.m_20213497();
        if (mc == null || mc.m_69521290()==null) return null;
        C_91543234 server = mc.m_73689431();
        if (server == null || server.f_01631523 == null) return null;
        if (!server.f_01631523.equals(address)) {
            address = server.f_01631523;
            String host = address.trim().toLowerCase(Locale.ROOT).replaceFirst("(:[0-9]+)?$","").replaceFirst("\\.$","");
            hypixel = host.equals("hypixel.net") || host.endsWith(".hypixel.net");
        }
        return hypixel ? mc : null;
    }

    private static String activeHeading;
    private static boolean inBedWars;
    private static int lastHotbar=-1, lastTab=-1, lastStats=-1;
    private static Object lastStatsSource, lastStatsCopy;
    private static java.lang.reflect.Method copyStats;
    private static boolean unsupportedStats;
    private static String tabInput, tabResult;

    private static boolean active(Minecraft mc) {
        if (mc==null || mc.f_26407825==null) return false;
        net.minecraft.unmapped.C_30593188 objective=mc.f_26407825.m_63054104().m_63794212(1);
        if (objective==null) return bedWars && System.nanoTime()-seen<500000000L;
        String name=objective.m_42112106();
        if (name==null) return false;
        if (!name.equals(activeHeading)) {
            activeHeading=name;
            inBedWars=Sidebar.bedWars(name);
        }
        return inBedWars;
    }

    public static int hotbar(int real, boolean visibility) {
        if (!settings.enabled || !active(client())) return real;
        lastHotbar=settings.level;
        return Overlay.hotbar(real,settings.level,true,visibility);
    }

    public static String tab(String raw, net.minecraft.unmapped.C_97147141 info) {
        if (!settings.enabled || info==null || raw==null) return raw;
        Minecraft mc=client();
        if (mc==null) return raw;
        com.mojang.authlib.GameProfile profile=info.m_15269411();
        if (profile==null) return raw;
        String id=mc.m_69521290().m_27174212();
        if (profile.getId()!=null && id!=null && !id.isEmpty()) {
            if (!Overlay.sameId(id,profile.getId().toString())) return raw;
        } else if (!mc.m_69521290().m_46001946().equalsIgnoreCase(profile.getName())) return raw;
        if (!active(mc)) return raw;
        lastTab=settings.level;
        if (raw.equals(tabInput)) return tabResult;
        tabInput=raw;
        return tabResult=Overlay.tab(raw,settings.level);
    }

    // HyInfo 3.3.2 exposes a Kotlin data class. Copy just its Bed Wars text,
    // leaving the shared cache and the other game modes untouched.
    public static Object stats(String id, Object source) {
        if (source==null || unsupportedStats || !settings.enabled) return source;
        Minecraft mc=client();
        if (mc==null || !Overlay.sameId(id,mc.m_69521290().m_27174212()) || !active(mc)) return source;
        if (source==lastStatsSource && lastStats==settings.level) return lastStatsCopy;
        try {
            if (copyStats==null) {
                for (java.lang.reflect.Method method:source.getClass().getDeclaredMethods()) {
                    if (method.getName().equals("copy$default") && method.getParameterCount()==8) {
                        copyStats=method;
                        break;
                    }
                }
                if (copyStats==null) throw new NoSuchMethodException("HyInfo CachedStats.copy");
            }
            C_69136080 component=new C_69136080(Prestige.format(settings.level,true)+"§r");
            // Default bits 1,4,8,16 preserve level, Sky Wars, Duels and Duels mode.
            Object result=copyStats.invoke(null,source,null,component,null,null,null,29,null);
            lastStatsCopy=result;
            lastStatsSource=source;
            lastStats=settings.level;
            return result;
        } catch (ReflectiveOperationException | RuntimeException | LinkageError ex) {
            unsupportedStats=true;
            System.err.println("[FakeStar] HyInfo integration unavailable: "+ex);
            return source;
        }
    }

    public static String render(String raw) {
        if (!settings.enabled || !Display.candidate(raw,false)) return raw;
        Minecraft mc=client();
        if (mc==null) return raw;
        String user = mc.m_69521290().m_46001946();
        if (user==null || user.isEmpty()) return raw;
        if (display==null || !user.equals(display.user)) display = new Display(user,settings.level);
        return display.change(raw,false);
    }

    public static boolean command(String line, boolean history) {
        if (line == null || !line.trim().regionMatches(true,0,"/fakestar",0,9)) return false;
        String result = line.trim().equalsIgnoreCase("/fakestar debug") ? diagnostics()+"\n§7Hotbar="+lastHotbar+" Tab="+lastTab+" HyInfo="+lastStats+" (-1 = unseen)" : settings.command(line);
        if (result==null) return false;
        display = null;
        lastOutput=null;
        tabInput=tabResult=null;
        lastStatsSource=lastStatsCopy=null;
        lastTab=lastStats=lastHotbar=-1;
        C_51094326 chat = Minecraft.m_20213497().f_28235293.m_20387035();
        if (history) chat.m_23422763(line);
        for (String message : result.split("\n")) chat.m_01836522(new C_69136080("§b[FakeStar] §r"+message));
        return true;
    }
}
