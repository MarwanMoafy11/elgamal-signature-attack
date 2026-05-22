import java.io.*;
import java.math.BigInteger;
import java.net.*;

public class Alice {

    private static final String HOST       = "localhost";
    private static final int    BOB_PORT   = 9999;  // normal scenario
    private static final int    OSCAR_PORT = 8888;  // attack scenario

    public static void main(String[] args) {
        // Usage: java Alice        → connects to Bob   (port 9999)
        //        java Alice oscar  → connects to Oscar (port 8888)
        boolean attackMode = args.length > 0 && args[0].equalsIgnoreCase("oscar");
        int    port   = attackMode ? OSCAR_PORT : BOB_PORT;
        String target = attackMode ? "Oscar (MITM)" : "Bob";

        System.out.println("===========================================");
        System.out.println("  ALICE (Verifier) - ElGamal Signature Client");
        if (attackMode) System.out.println("  [ATTACK MODE -- connecting to Oscar]");
        System.out.println("===========================================\n");

        System.out.println("Connecting to " + target + " at " + HOST + ":" + port + "...\n");

        try (Socket socket = new Socket(HOST, port);
             ObjectOutputStream out = new ObjectOutputStream(socket.getOutputStream());
             ObjectInputStream  in  = new ObjectInputStream(socket.getInputStream())) {

            System.out.println("Connected to " + target + "!\n");

            //  public key (p, alpha, beta) ──────
            System.out.println("[1] Receiving public key from Bob...");
            BigInteger p     = (BigInteger) in.readObject();
            BigInteger alpha = (BigInteger) in.readObject();
            BigInteger beta  = (BigInteger) in.readObject();
            System.out.println("    p     = " + p);
            System.out.println("    alpha = " + alpha);
            System.out.println("    beta  = " + beta + "\n");

            //  Receive signed message (x, r, s) ─────────
            System.out.println("[2] Receiving signed message (x, (r, s)) from Bob...");
            BigInteger x = (BigInteger) in.readObject();
            BigInteger r = (BigInteger) in.readObject();
            BigInteger s = (BigInteger) in.readObject();
            System.out.println("    x = " + x);
            System.out.println("    r = " + r);
            System.out.println("    s = " + s + "\n");

            // r is in valid range {1, ..., p-1} ─
            System.out.println("[3] Checking r in range {1, ..., p-1}:");
            if (r.compareTo(BigInteger.ONE) < 0 || r.compareTo(p.subtract(BigInteger.ONE)) > 0) {
                System.out.println("    INVALID: r is out of range. Signature REJECTED.");
                return;
            }
            System.out.println("    r = " + r + " [VALID range]\n");

            //  t = beta^r * r^s mod p 
            BigInteger betaR = ElGamalUtils.squareAndMultiply(beta, r, p);
            BigInteger rS    = ElGamalUtils.squareAndMultiply(r, s, p);
            BigInteger t     = betaR.multiply(rS).mod(p);
            System.out.println("[4] Computing t = beta^r * r^s mod p:");
            System.out.println("    beta^r mod p = " + betaR);
            System.out.println("    r^s mod p    = " + rS);
            System.out.println("    t            = " + t + "\n");

            // Compute alpha^x mod p 
            BigInteger alphaX = ElGamalUtils.squareAndMultiply(alpha, x, p);
            System.out.println("[5] Computing alpha^x mod p:");
            System.out.println("    alpha^x mod p = " + alphaX + "\n");

            //  t == alpha^x mod p ────────────────
            System.out.println("[6] Verification: t == alpha^x mod p ?");
            System.out.println("    t        = " + t);
            System.out.println("    alpha^x  = " + alphaX);

            System.out.println("\n==========================================");
            if (t.equals(alphaX)) {
                System.out.println("  SIGNATURE VALID! Message is authentic.");
            } else {
                System.out.println("  SIGNATURE INVALID! Message rejected.");
            }
            System.out.println("==========================================");

        } catch (ConnectException e) {
            System.err.println("Could not connect to " + target + ". Make sure it is running first.");
        } catch (IOException | ClassNotFoundException e) {
            System.err.println("Error: " + e.getMessage());
            e.printStackTrace();
        }
    }
}
