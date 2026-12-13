package es.pyronixstudio.natures_betrayal.common.util;

public final class MathUtil {

    public static long sqrt(long value) {
        if (value < 0)
            throw new IllegalArgumentException("Negative value");

        long result = 0;
        long bit = 1L << 62;

        while (bit > value)
            bit >>>= 2;

        while (bit != 0) {
            if (value >= result + bit) {
                value -= result + bit;
                result = (result >>> 1) + bit;
            } else {
                result >>>= 1;
            }

            bit >>>= 2;
        }

        return result;
    }
}
