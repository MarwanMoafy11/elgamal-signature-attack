import java.io.*;
import java.math.BigInteger;
import java.net.*;
import java.util.Random;


public class Oscar {

    private static final String BOB_HOST   = "localhost";
    private static final int    BOB_PORT   = 9999;  // connects to Bob
    private static final int    ALICE_PORT = 8888;  // listens for Alice

    public static void main(String[] args) {
        System.out.println("===========================================");
        System.out.println("  OSCAR - Existential Forgery Attack");
        System.out.println("===========================================\n");

        
        System.out.println("[1] Connecting to Bob to intercept public key...");
        BigInteger p, alpha, beta;

        try (Socket bobSocket = new Socket(BOB_HOST, BOB_PORT);
             ObjectOutputStream outToBob = new ObjectOutputStream(bobSocket.getOutputStream());
             ObjectInputStream  inFromBob = new ObjectInputStream(bobSocket.getInputStream())) {

            p     = (BigInteger) inFromBob.readObject();
            alpha = (BigInteger) inFromBob.readObject();
            beta  = (BigInteger) inFromBob.readObject();

           
            try {
                inFromBob.readObject(); // x
                inFromBob.readObject(); // r
                inFromBob.readObject(); // s
            } catch (Exception ignored) {}

        } catch (IOException | ClassNotFoundException e) {
            System.err.println("Could not connect to Bob: " + e.getMessage());
            return;
        }

        System.out.println("    Intercepted public key from Bob:");
        System.out.println("    p     = " + p);
        System.out.println("    alpha = " + alpha);
        System.out.println("    beta  = " + beta + "\n");

        BigInteger pMinus1 = p.subtract(BigInteger.ONE);

        // Choose i and j where gcd(j, p-1) = 1 ────────
        Random rnd = new Random();
        BigInteger i = ElGamalUtils.randomInRange(BigInteger.TWO, pMinus1.subtract(BigInteger.ONE), rnd);

        BigInteger j;
        do {
            j = ElGamalUtils.randomInRange(BigInteger.TWO, pMinus1.subtract(BigInteger.ONE), rnd);
        } while (!ElGamalUtils.gcd(j, pMinus1).equals(BigInteger.ONE));

        System.out.println("[2] Selecting integers i and j (gcd(j, p-1) = 1):");
        System.out.println("    i = " + i);
        System.out.println("    j = " + j);
        System.out.println("    gcd(j, p-1) = " + ElGamalUtils.gcd(j, pMinus1) + "\n");

        
        //   r = alpha^i * beta^j  mod p
        BigInteger alphaI = ElGamalUtils.squareAndMultiply(alpha, i, p);
        BigInteger betaJ  = ElGamalUtils.squareAndMultiply(beta,  j, p);
        BigInteger r      = alphaI.multiply(betaJ).mod(p);

        //   s = -r * j^(-1)  mod (p-1)
        BigInteger jInverse = ElGamalUtils.modInverseExtended(j, pMinus1);
        BigInteger s        = r.negate().multiply(jInverse).mod(pMinus1);

        System.out.println("[3] Computing forged signature (r, s):");
        System.out.println("    alpha^i mod p = " + alphaI);
        System.out.println("    beta^j  mod p = " + betaJ);
        System.out.println("    r = alpha^i * beta^j mod p = " + r);
        System.out.println("    j^(-1) mod (p-1) = " + jInverse);
        System.out.println("    s = -r * j^(-1) mod (p-1) = " + s + "\n");

        //  x = s * i mod (p-1) ──
        BigInteger x = s.multiply(i).mod(pMinus1);
        System.out.println("[4] Computing forged message x = s * i mod (p-1):");
        System.out.println("    x = " + x + "\n");

        System.out.println("[5] Verification preview (what Alice will compute):");
        BigInteger betaR  = ElGamalUtils.squareAndMultiply(beta, r, p);
        BigInteger rS     = ElGamalUtils.squareAndMultiply(r, s, p);
        BigInteger t      = betaR.multiply(rS).mod(p);
        BigInteger alphaX = ElGamalUtils.squareAndMultiply(alpha, x, p);
        System.out.println("    t = beta^r * r^s mod p = " + t);
        System.out.println("    alpha^x mod p          = " + alphaX);
        System.out.println("    t == alpha^x? " + t.equals(alphaX) + "\n");

        System.out.println("[6] Starting man-in-the-middle server on port " + ALICE_PORT +
                " (Alice must connect here)...");

        try (ServerSocket aliceServer = new ServerSocket(ALICE_PORT)) {
            System.out.println("    Waiting for Alice...\n");

            try (Socket aliceSocket = aliceServer.accept();
                 ObjectOutputStream outToAlice = new ObjectOutputStream(aliceSocket.getOutputStream());
                 ObjectInputStream  inFromAlice = new ObjectInputStream(aliceSocket.getInputStream())) {

                System.out.println("    Alice connected!\n");

                outToAlice.writeObject(p);
                outToAlice.writeObject(alpha);
                outToAlice.writeObject(beta);
                outToAlice.flush();

                // Send  (x, r, s)
                outToAlice.writeObject(x);
                outToAlice.writeObject(r);
                outToAlice.writeObject(s);
                outToAlice.flush();

                System.out.println("[6] Forged message sent to Alice:");
                System.out.println("    x = " + x);
                System.out.println("    r = " + r);
                System.out.println("    s = " + s);

                System.out.println("\n==========================================");
                System.out.println("  Existential Forgery Attack complete!");
                System.out.println("  Alice will accept the forged signature.");
                System.out.println("==========================================");
            }

        } catch (IOException e) {
            System.err.println("Error: " + e.getMessage());
            e.printStackTrace();
        }
    }
}
