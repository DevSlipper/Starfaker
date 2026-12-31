package fakestar;

import java.util.regex.Matcher;
import java.util.regex.Pattern;

final class Sidebar {
    // Ignore formatting, invisible separators and nonprinting team entry markers
    // for matching only. Keep original offsets for the actual replacement.
    private static final Pattern TITLE = Pattern.compile("(?i)^.*?\\bbed\\s*wars\\b.*$");
    private static final String NUM = "(?:[0-9]{1,3},[0-9]{3}|[0-9]{1,6})";
    private static final String VALUE = NUM + "\\s*[✫✪⚝✥★☆✩✯✰✧✦✵✶✷✸✹✺✻✼❂⚡]?";
    private static final Pattern LEVEL = Pattern.compile("(?i)^\\s*(?:your\\s+)?(?:bed\\s*wars\\s+)?(?:level|stars?)\\s*[:：]\\s*(\\[\\s*"+VALUE+"\\s*\\]|"+VALUE+")\\s*$");

    static String clean(String raw, int[] offsets) {
        StringBuilder result = new StringBuilder();
        for (int i=0; i<raw.length(); i++) {
            char c=raw.charAt(i);
            if (c=='§' && i+1<raw.length()) { i++; continue; }
            int type=Character.getType(c);
            if (type==Character.FORMAT || type==Character.PRIVATE_USE || type==Character.SURROGATE ||
                type==Character.CONTROL || c=='\uFE0F' || c=='\uFE0E' || c=='\u2800') continue;
            if (offsets!=null) offsets[result.length()]=i;
            result.append(Character.isSpaceChar(c)?' ':c);
        }
        return result.toString();
    }

    static boolean bedWars(String title) {
        return title!=null && TITLE.matcher(clean(title,null)).matches();
    }

    static String replace(String raw, int level) {
        int[] index=new int[raw.length()];
        String text=clean(raw,index);
        Matcher match=LEVEL.matcher(text);
        if (!match.matches()) return raw;
        int end=match.end(1);
        while (text.charAt(end-1)==' ') end--;
        int stop=index[end-1]+1;
        String badge=Prestige.format(level,text.charAt(match.start(1))=='[');
        return raw.substring(0,index[match.start(1)])+badge+"§r"+raw.substring(stop);
    }
}
