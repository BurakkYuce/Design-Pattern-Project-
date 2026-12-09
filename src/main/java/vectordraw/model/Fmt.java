package vectordraw.model;

import java.util.Locale;

/** Small number-formatting helper shared by toString() and the exporters. */
public final class Fmt {
    private Fmt() { }

    /** Formats a double without a trailing ".0" (10.0 -> "10", 2.5 -> "2.5"). */
    public static String num(double v) {
        if (v == Math.rint(v) && !Double.isInfinite(v)) {
            return Long.toString((long) v);
        }
        return String.format(Locale.ROOT, "%.2f", v).replaceAll("0+$", "").replaceAll("\\.$", "");
    }
}
