import java.math.BigInteger;
import java.util.Random;

public class ElGamalUtils {


    public static BigInteger squareAndMultiply(BigInteger base, BigInteger exp, BigInteger mod) {
        BigInteger result = BigInteger.ONE;
        base = base.mod(mod);

        for (int i = exp.bitLength() - 1; i >= 0; i--) {
            result = result.multiply(result).mod(mod); // Square
            if (exp.testBit(i)) {
                result = result.multiply(base).mod(mod); // Multiply
            }
        }
        return result;
    }


    public static BigInteger modInverse(BigInteger a, BigInteger p) {
        return squareAndMultiply(a, p.subtract(BigInteger.TWO), p);
    }

    public static BigInteger modInverseExtended(BigInteger a, BigInteger n) {
        // Extended Euclidean Algorithm
        BigInteger old_r = a, r = n;
        BigInteger old_s = BigInteger.ONE, s = BigInteger.ZERO;

        while (!r.equals(BigInteger.ZERO)) {
            BigInteger quotient = old_r.divide(r);
            BigInteger temp;

            temp = r;
            r = old_r.subtract(quotient.multiply(r));
            old_r = temp;

            temp = s;
            s = old_s.subtract(quotient.multiply(s));
            old_s = temp;
        }

        if (old_r.compareTo(BigInteger.ONE) != 0) {
            throw new ArithmeticException("Inverse does not exist: gcd(" + a + ", " + n + ") = " + old_r);
        }

        
        return old_s.mod(n);
    }

   
    public static BigInteger gcd(BigInteger a, BigInteger b) {
        while (!b.equals(BigInteger.ZERO)) {
            BigInteger temp = b;
            b = a.mod(b);
            a = temp;
        }
        return a;
    }

    
    public static BigInteger randomInRange(BigInteger min, BigInteger max, Random rnd) {
        BigInteger range = max.subtract(min).add(BigInteger.ONE);
        BigInteger result;
        do {
            result = new BigInteger(range.bitLength(), rnd);
        } while (result.compareTo(range) >= 0);
        return result.add(min);
    }
}
