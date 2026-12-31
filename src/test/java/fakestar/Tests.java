package fakestar;

import java.nio.file.*;
import java.util.regex.Pattern;

public final class Tests {
    static final Pattern codes = Pattern.compile("§.");
    static String strip(String s) { return codes.matcher(s).replaceAll(""); }
    static void check(boolean ok) { if (!ok) throw new AssertionError(); }
    static void eq(String a,String b) { if (!a.equals(b)) throw new AssertionError(a+" != "+b); }
    public static void main(String[] args) throws Exception {
        eq(Prestige.format(1000,true),"§c[§61§e0§a0§b0§d✫§5]");
        for(int i=0;i<=999999;i++) {
            String glyph=i<1100?"✫":i<2100?"✪":i<3100?"⚝":"✥";
            eq(strip(Prestige.format(i,true)),"["+i+glyph+"]");
        }
        Display d = new Display("Alice",2345);
        eq(strip(d.change("§7[§61§b2✫§7] §b[MVP§c+§b] Alice §2[G]: §fhi",false)),
            "[2345⚝] [MVP+] Alice [G]: hi");
        eq(strip(d.change("[SHOUT] [RED] [1,400✪] [VIP+] Alice: 56",false)),
            "[SHOUT] [RED] [2345⚝] [VIP+] Alice: 56");
        eq(strip(d.change("Alice [99✫]",false)),"Alice [2345⚝]");
        check(d.change("§7[12✫] §aAlice: §ehello",false).endsWith("§7 §aAlice: §ehello"));
        for(String s:new String[]{"[9✫] Alice2","[9✫] Bob: Alice","[12✫] Bob: [1✫] Alice",
            "Bob: Alice [12✫]","Level: 1✫","[17] Alice","Wins: 12","Alice: [12✫] Bob",
            "Alice: 99✫","[1✫] _Alice","[6✫] Bob [TAG] Alice"}) eq(d.change(s,false),s);
        eq(strip(d.change("Alice's Bed Wars Level: 78✫",false)),"Alice's Bed Wars Level: 2345⚝");
        eq(strip(d.change("Bob's Bed Wars Level: 78✫",false)),"Bob's Bed Wars Level: 78✫");
        check(Display.bedWars("§e§lBED WARS"));
        check(!Display.bedWars("SKYWARS"));
        eq(strip(d.change("§fLevel: §72✫",true)),"Level: 2345⚝");
        eq(strip(d.change("Level: 50: 12",true)),"Level: 2345⚝: 12");
        eq(d.change("Level: 50: 12",false),"Level: 50: 12");
        for(String s:new String[]{"Kills: 123","Progress: 5/10","Level: 42/80","Next Level: 90✫"}) eq(d.change(s,true),s);
        check(Sidebar.bedWars("§e§lBED\u00a0WARS"));
        check(Sidebar.bedWars("§6✫ §eBED§r WARS ✫"));
        check(!Sidebar.bedWars("SKYWARS"));
        eq(strip(Sidebar.replace("§fLevel: §712§a3✫§r",1000)),"Level: 1000✫");
        eq(strip(Sidebar.replace("Level: §a[1,200 ✪]",2345)),"Level: [2345⚝]");
        eq(strip(Sidebar.replace("Level: 4\u200b5✫",999999)),"Level: 999999✥");
        eq(strip(Sidebar.replace("Your Level: 1",0)),"Your Level: 0✫");
        for(String row:new String[]{"Level: 12/100","Next Level: 99✫","Coins: 1234","Bob Level: 45✫","Progress: 123/5,000"})
            eq(Sidebar.replace(row,500),row);
        eq(strip(Overlay.tab("§cR §7[99✫] §b[MVP+] Alice §2[G]",1234)), "R [1234✪] [MVP+] Alice [G]");
        eq(strip(Overlay.tab("Alice | 1,234 ✪ | FKDR 4.2",0)), "Alice | 0✫ | FKDR 4.2");
        eq(strip(Overlay.tab("§aG Alice",999999)), "[999999✥] G Alice");
        eq(strip(Overlay.tab("[99] [VIP] Alice",500)), "[99] [VIP] Alice");
        eq(strip(Overlay.tab("[50] [1✫] Alice",300)), "[50] [300✫] Alice");
        check(Overlay.sameId("abcdef01-1234-1234-1234-1234567890ab","ABCDEF011234123412341234567890AB"));
        check(!Overlay.sameId("1234","4321"));
        check(Overlay.hotbar(42,0,true,true)>0 && Overlay.hotbar(42,0,true,false)==0);
        check(Overlay.hotbar(0,999999,true,false)==999999);
        check(Overlay.hotbar(42,999999,false,false)==42);
        Path f = Files.createTempDirectory("fakestar").resolve("settings");
        Settings a=new Settings(f);
        check(!a.enabled && a.command("/fakestar2")==null && a.command("/party")==null);
        check(a.command("/fakestar").contains("set"));
        a.command("/FAKESTAR set 999999");
        a=new Settings(f);
        check(a.level==999999 && a.enabled);
        for(String n:new String[]{"-1","1.2","1000000","2147483648","one","5 6",""}) {
            a.command("/fakestar set "+n);
            check(a.level==999999 && a.enabled);
        }
        a.command("/fakestar disable");
        check(!new Settings(f).enabled && strip(a.command("/fakestar preview")).contains("999999✥"));
        a.command("/fakestar enable");
        check(new Settings(f).enabled);
        a.command("/fakestar reset");
        check(!new Settings(f).enabled && new Settings(f).level==0);
        a.command("/fakestar set 0");
        check(new Settings(f).enabled && new Settings(f).level==0);
        Files.delete(f); Files.delete(f.getParent());
        System.out.println("All 1,000,000 levels, display cases, commands and persistence passed.");
    }
}
