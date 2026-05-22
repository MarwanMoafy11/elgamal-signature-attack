# ElGamal Digital Signature & Existential Forgery Attack

Java implementation of the ElGamal Digital Signature scheme with a demonstration of an existential forgery attack using socket communication.

## Features

- ElGamal signature generation
- Signature verification
- Public/private key generation
- Modular arithmetic utilities
- Square-and-multiply modular exponentiation
- Extended Euclidean modular inverse
- Socket-based communication
- Existential forgery attack simulation
- Man-in-the-middle attack demonstration

## Technologies Used

- Java
- BigInteger
- Java Sockets
- Cryptography

## Files

- `Bob.java` → signer/server
- `Alice.java` → verifier/client
- `Oscar.java` → attacker performing existential forgery
- `ElGamalUtils.java` → cryptographic utility functions

## How It Works

### Normal Scenario
1. Bob generates ElGamal keys.
2. Bob signs a message.
3. Alice receives and verifies the signature.

### Attack Scenario
1. Oscar intercepts Bob's public key.
2. Oscar generates a forged message and signature.
3. Alice accepts the forged signature as valid.

## Cryptographic Concepts Used

- ElGamal Digital Signatures
- Modular exponentiation
- Extended Euclidean Algorithm
- Public key cryptography
- Existential forgery attacks
- Man-in-the-middle attacks

## How to Run

Compile:

```bash
javac *.java
```

### Normal Signature Verification

Run Bob first:

```bash
java Bob
```

Then run Alice:

```bash
java Alice
```

### Existential Forgery Attack

Run Bob first:

```bash
java Bob
```

Run Oscar:

```bash
java Oscar
```

Run Alice in attack mode:

```bash
java Alice oscar
```

## Future Improvements

- GUI implementation
- Secure authenticated communication
- SHA-256 integration
- Stronger attack detection mechanisms

## Author

- Marwan Moafy
