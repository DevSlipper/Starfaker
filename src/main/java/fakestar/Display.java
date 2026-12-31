package fakestar;

import java.util.regex.Matcher;
import java.util.regex.Pattern;

final class Display {
    private static final Pattern CODE = Pattern.compile("(?i)§[0-9a-fk-or]");
    private static final String NUMBER = "(?:[0-9]{1,6}|[0-9]{1,3},[0-9]{3})";
    private static final String STAR = NUMBER + "[✫✪⚝✥★☆]";
    private static final String BADGE = "(?:\\[" + STAR + "\\]|" + STAR + ")";
    private static final String TAGS = "(?:\\[[A-Za-z0-9_+ -]{1,24}\\]\\s*){0,4}";
    private static final Pattern SIDE = Pattern.compile("(?i)^\\s*(?:Bed ?Wars )?Level:\\s*(" + BADGE + "|"+NUMBER+")(?:\\s*:\\s*-?\\d+)?\\s*$");
    private static final Pattern TITLE = Pattern.compile("(?i)^\\s*BED ?WARS(?:\\s+.*)?$");
    final String user;
    private final Pattern before, after, profile;
    private final String badge, shortBadge;
    private String lastRaw, lastResult;
    private boolean lastSide;

    Display(String user, int level) {
        this.user = user;
        String name = Pattern.quote(user) + "(?![a-zA-Z0-9_])";
        String prefix = "(?i)^\\s*(?:(?:ALL|TEAM|SHOUT|SPECTATOR)\\s+)?" + TAGS;
        before = Pattern.compile(prefix + "(" + BADGE + ")\\s*" + TAGS + name);
        after = Pattern.compile(prefix + name + "\\s+" + TAGS + "(" + BADGE + ")(?=\\s|$|:)");
        profile = Pattern.compile(prefix + name + "(?:'s|’s|\\s*[-|])\\s+Bed ?Wars Level:\\s*(" + BADGE + ")\\s*$");
        badge = Prestige.format(level,true);
        shortBadge = Prestige.format(level,false);
    }

    static boolean bedWars(String title) {
        return title != null && TITLE.matcher(CODE.matcher(title).replaceAll("")).matches();
    }

    static boolean candidate(String s, boolean sidebar) {
        if (s == null || s.length() > 4096) return false;
        if (sidebar && s.indexOf(':') >= 0) return true;
        for (int i=0; i<s.length(); i++) if ("✫✪⚝✥★☆".indexOf(s.charAt(i))>=0) return true;
        return false;
    }

    String change(String raw, boolean sidebar) {
        if (sidebar == lastSide && raw.equals(lastRaw)) return lastResult;
        lastRaw = raw;
        lastSide = sidebar;
        return lastResult = replace(raw,sidebar);
    }

    private String replace(String raw, boolean sidebar) {
        String plain = CODE.matcher(raw).replaceAll("");
        Matcher m = SIDE.matcher(plain);
        if (!sidebar || !m.matches()) {
            m = before.matcher(plain);
            if (!m.find()) {
                m = after.matcher(plain);
                if (!m.find()) {
                    m = profile.matcher(plain);
                    if (!m.find()) return raw;
                }
            }
        }
        int start = -1, end = 0;
        StringBuilder style = new StringBuilder("§r");
        for (int i=0, visible=0; i<raw.length(); i++) {
            if (raw.charAt(i)=='§' && i+1<raw.length()) {
                char code = Character.toLowerCase(raw.charAt(i+1));
                if ("0123456789abcdefklmnor".indexOf(code)>=0) {
                    if ("klmno".indexOf(code)<0) style.setLength(0);
                    style.append('§').append(code);
                    i++;
                    continue;
                }
            }
            if (visible == m.start(1)) start = i;
            if (++visible == m.end(1)) { end=i+1; break; }
        }
        if (start<0 || end<=start) return raw;
        return raw.substring(0,start) + (m.group(1).startsWith("[") ? badge : shortBadge)
                + style + raw.substring(end);
    }
}
