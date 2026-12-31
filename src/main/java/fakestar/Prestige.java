package fakestar;

// Palette data adapted from @breezil/hypixel-api 1.2.0 (MIT, see Breezil-LICENSE.txt).
// Each entry lists the glyph followed by colors for opening bracket, digits, glyph and closing bracket.
final class Prestige {
    private static final String[] TABLE = {
        "✫7777", // 1
        "✫ffffff", // 100
        "✫666666", // 200
        "✫bbbbbb", // 300
        "✫222222", // 400
        "✫333333", // 500
        "✫444444", // 600
        "✫dddddd", // 700
        "✫999999", // 800
        "✫555555", // 900
        "✫c6eabd5", // 1000
        "✪7ffff77", // 1100
        "✪7eeee67", // 1200
        "✪7bbbb37", // 1300
        "✪7aaaa27", // 1400
        "✪7333397", // 1500
        "✪7cccc47", // 1600
        "✪7dddd57", // 1700
        "✪7999917", // 1800
        "✪7555587", // 1900
        "✪87ff778", // 2000
        "⚝77ee666", // 2100
        "⚝66ffb33", // 2200
        "⚝55dd6ee", // 2300
        "⚝bbff778", // 2400
        "⚝77aa222", // 2500
        "⚝44ccdd5", // 2600
        "⚝eeff888", // 2700
        "⚝aa2266e", // 2800
        "⚝bb33991", // 2900
        "⚝ee66cc4", // 3000
        "✥993366e", // 3100
        "✥c4774cc", // 3200
        "✥999dcc4", // 3300
        "✥2add552", // 3400
        "✥cc442aa", // 3500
        "✥aaab991", // 3600
        "✥44ccb33", // 3700
        "✥11955d1", // 3800
        "✥ccaa399", // 3900
        "✥55cc66e", // 4000
        "✥ee6cdd5", // 4100
        "✥193bf77", // 4200
        "✥0588550", // 4300
        "✥22ae65d", // 4400
        "✥ffbb333", // 4500
        "✥3bee6d5", // 4600
        "✥f4cc919", // 4700
        "✥55c66b3", // 4800
        "✥2afffa2", // 4900
        "✥4459910", // 5000
        "✥4cc6ef4", // 5100
        "✥193bfe1", // 5200
        "✥5defed5", // 5300
        "✥3a282a3", // 5400
        "✥2aefbd5", // 5500
        "✥4cefec4", // 5600
        "✥4623958", // 5700
        "✥5c6fb39", // 5800
        "✥7087ff7", // 5900
        "✥cffffcf", // 6000
        "✥6efffb3", // 6100
        "✥efe66fe", // 6200
        "✥aeeeea2", // 6300
        "✥bbcccaa", // 6400
        "✥33aafa3", // 6500
        "✥9ddddb9", // 6600
        "✥5ddddf5", // 6700
        "✥066eeff", // 6800
        "✥aaaa228", // 6900
        "✥3bbbbf3", // 7000
        "✥4c6ec6e", // 7100
        "✥2af2af8", // 7200
        "✥233bba2", // 7300
        "✥88888d8", // 7400
        "✥6622fff", // 7500
        "✥fff77c8", // 7600
        "✥dcccc6d", // 7700
        "✥87fffe8", // 7800
        "✥6f262f6", // 7900
        "✥2aaac42", // 8000
        "✥87fb391", // 8100
        "✥fffffaf", // 8200
        "✥8844cc8", // 8300
        "✥fdddaaf", // 8400
        "✥36666e3", // 8500
        "✥dffffed", // 8600
        "✥8666668", // 8700
        "✥444ccff", // 8800
        "✥9bbb339", // 8900
        "✥ddddd58", // 9000
        "✥0c66cc4", // 9100
        "✥2dddda2", // 9200
        "✥f8888ff", // 9300
        "✥e648888", // 9400
        "✥008877f", // 9500
        "✥eee00e0", // 9600
        "✥dddeebe", // 9700
        "✥0888880", // 9800
        "✥87fffef", // 9900
        "✥9bffffc4", // 10000
    };

    static String format(int level, boolean brackets) {
        if (level < 0 || level > 999999) throw new IllegalArgumentException("Invalid star level");
        String row = TABLE[Math.min(level / 100, TABLE.length - 1)];
        String digits = Integer.toString(level);
        StringBuilder b = new StringBuilder();
        if (brackets) b.append('§').append(row.charAt(1)).append('[');
        for (int i = 0; i < digits.length(); i++) {
            b.append('§').append(row.charAt(Math.min(i + 2, row.length() - 3))).append(digits.charAt(i));
        }
        b.append('§').append(row.charAt(row.length() - 2)).append(row.charAt(0));
        if (brackets) b.append('§').append(row.charAt(row.length() - 1)).append(']');
        return b.toString();
    }
}
