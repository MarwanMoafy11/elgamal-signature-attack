import java.io.*;
import java.math.BigInteger;
import java.net.*;
import java.util.Random;
import java.util.Scanner;

public class Bob {

    private static final int PORT = 9999;

    public static void main(String[] args) {
        System.out.println("===========================================");
        System.out.println("  BOB (Signer) - ElGamal Signature Server");
        System.out.println("===========================================\n");

        Scanner scanner = new Scanner(System.in);

        // Input large prime p
        System.out.print("[1] Enter large prime p: ");
        BigInteger p = scanner.nextBigInteger();

        if (!p.isProbablePrime(100)) {
            System.err.println("ERROR: p is not prime! Exiting.");
            scanner.close();
            return;
        }
        System.out.println("    p = " + p + " [PRIME: verified]\n");

        //  Input primitive root alpha
        System.out.print("[2] Enter primitive root alpha: ");
        BigInteger alpha = scanner.nextBigInteger();

        if (alpha.compareTo(BigInteger.TWO) < 0 || alpha.compareTo(p.subtract(BigInteger.ONE)) > 0) {
            System.err.println("ERROR: alpha must be in range {2, ..., p-1}! Exiting.");
            scanner.close();
            return;
        }
        System.out.println("    alpha = " + alpha + " [VALID: 2 <= alpha <= p-1]\n");

        // Input private key d
        System.out.print("[3] Enter private key d (kPrB): ");
        BigInteger d = scanner.nextBigInteger();

        if (d.compareTo(BigInteger.TWO) < 0 || d.compareTo(p.subtract(BigInteger.TWO)) > 0) {
            System.err.println("ERROR: d must be in range {2, ..., p-2}! Exiting.");
            scanner.close();
            return;
        }
        System.out.println("    d = " + d + "\n");

        // beta = alpha^d mod p
        BigInteger beta = ElGamalUtils.squareAndMultiply(alpha, d, p);
        System.out.println("[4] Computing public key beta = alpha^d mod p:");
        System.out.println("    beta = " + beta + "\n");

        // x
        System.out.print("[5] Enter the message x to sign (integer): ");
        BigInteger x = scanner.nextBigInteger();
        scanner.close();

        BigInteger pMinus1 = p.subtract(BigInteger.ONE); // p-1 (group order)

        //  Choose ephemeral key kE with gcd(kE, p-1)=1 
        Random rnd = new Random();
        BigInteger kE;
        do {
            kE = ElGamalUtils.randomInRange(BigInteger.TWO, pMinus1.subtract(BigInteger.ONE), rnd);
        } while (!ElGamalUtils.gcd(kE, pMinus1).equals(BigInteger.ONE));

        System.out.println("[6] Choosing ephemeral key kE with gcd(kE, p-1) = 1:");
        System.out.println("    kE = " + kE);
        System.out.println("    gcd(kE, p-1) = " + ElGamalUtils.gcd(kE, pMinus1) + "\n");

        // Compute r = alpha^kE mod p 
        BigInteger r = ElGamalUtils.squareAndMultiply(alpha, kE, p);
        System.out.println("[7] Computing r = alpha^kE mod p:");
        System.out.println("    r = " + r + "\n");

        //  s = (x - d*r) * kE^(-1) mod (p-1) 
        BigInteger kEInverse = ElGamalUtils.modInverseExtended(kE, pMinus1);
        BigInteger s = x.subtract(d.multiply(r)).multiply(kEInverse).mod(pMinus1);
        System.out.println("[8] Computing s = (x - d*r) * kE^(-1) mod (p-1):");
        System.out.println("    kE^(-1) mod (p-1) = " + kEInverse);
        System.out.println("    s = " + s + "\n");

        //  Start server and send (p, alpha, beta) then (x, r, s) 
        System.out.println("[9] Starting server on port " + PORT + "...");
        try (ServerSocket serverSocket = new ServerSocket(PORT)) {
            System.out.println("    Waiting for Alice to connect...\n");

            try (Socket socket = serverSocket.accept();
                 ObjectOutputStream out = new ObjectOutputStream(socket.getOutputStream());
                 ObjectInputStream  in  = new ObjectInputStream(socket.getInputStream())) {

                System.out.println("    Alice connected!\n");

                // Send public key (p, alpha, beta)
                System.out.println("[9a] Sending public key (p, alpha, beta) to Alice...");
                out.writeObject(p);
                out.writeObject(alpha);
                out.writeObject(beta);
                out.flush();
                System.out.println("     Public key sent.\n");

                // Send signed message (x, (r, s))
                System.out.println("[9b] Sending signed message (x, (r, s)) to Alice...");
                out.writeObject(x);
                out.writeObject(r);
                out.writeObject(s);
                out.flush();
                System.out.println("     x = " + x);
                System.out.println("     r = " + r);
                System.out.println("     s = " + s);

                System.out.println("\n==========================================");
                System.out.println("  Signed message sent to Alice!");
                System.out.println("==========================================");
            }

        } catch (IOException e) {
            System.err.println("Error: " + e.getMessage());
            e.printStackTrace();
        }
    }
}
