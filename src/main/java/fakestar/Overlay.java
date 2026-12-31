package fakestar;

import java.util.regex.*;

final class Overlay {
    private static final String VALUE="(?:[0-9]{1,3},[0-9]{3}|[0-9]{1,6})\\s*[✫✪⚝✥★☆✩✯✰✧✦✵✶✷✸✹✺✻✼❂]";
    private static final Pattern BADGE=Pattern.compile("(?<![0-9,])(?:\\[\\s*"+VALUE+"\\s*\\]|"+VALUE+")");
    private static final Pattern NUMBER=Pattern.compile("\\[([0-9]{1,6})\\]");
    private static final Pattern STYLE=Pattern.compile("(?i)§([0-9a-fk-or])");

    static int hotbar(int real, int selected, boolean active, boolean visibility) {
        return active ? (visibility ? Math.max(1,selected) : selected) : real;
    }

    static boolean sameId(String a,String b) {
        return a!=null && b!=null && !a.isEmpty() && a.replace("-","").equalsIgnoreCase(b.replace("-",""));
    }

    // Called only after confirming the tab entry belongs to the session profile.
    static String tab(String raw,int level) {
        if (raw==null || raw.isEmpty() || raw.length()>1024) return raw;
        int[] offsets=new int[raw.length()];
        String plain=Sidebar.clean(raw,offsets);
        Matcher m=BADGE.matcher(plain);
        if (!m.find()) {
            // Numeric brackets can be a network level. Never overwrite them.
            if (NUMBER.matcher(plain).find()) return raw;
            return Prestige.format(level,true)+"§r "+raw;
        }
        int start=offsets[m.start()], end=offsets[m.end()-1]+1;
        String value=Prestige.format(level,m.group().startsWith("["));
        StringBuilder restore=new StringBuilder("§r");
        Matcher code=STYLE.matcher(raw).region(0,end);
        while(code.find()) {
            if ("klmno".indexOf(Character.toLowerCase(code.group(1).charAt(0)))<0) restore.setLength(0);
            restore.append(code.group());
        }
        return raw.substring(0,start)+value+restore+raw.substring(end);
    }
}
