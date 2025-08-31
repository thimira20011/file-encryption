import javax.crypto.Cipher;
import javax.crypto.KeyGenerator;
import javax.crypto.SecretKey;
import javax.crypto.spec.SecretKeySpec;
import java.io.FileInputStream;
import java.io.FileOutputStream;
import java.io.InputStream;
import java.io.OutputStream;
import java.nio.charset.StandardCharsets;
import java.security.SecureRandom;
import java.util.Base64;

public class FileEncryptor {

    private static final String ALGORITHM = "AES";
    private static final int KEY_SIZE = 128; // 128, 192, or 256 bits

    private SecretKey secretKey;

    public FileEncryptor() throws Exception {
        // For demonstration, a key is hardcoded.
        // In a real app, generate a key from a secure source like a password.
        byte[] keyBytes = "ThisIsASecretKey".getBytes(StandardCharsets.UTF_8);
        this.secretKey = new SecretKeySpec(keyBytes, ALGORITHM);
    }

    public void encrypt(String inputFile, String outputFile) throws Exception {
        processFile(Cipher.ENCRYPT_MODE, inputFile, outputFile);
    }

    public void decrypt(String inputFile, String outputFile) throws Exception {
        processFile(Cipher.DECRYPT_MODE, inputFile, outputFile);
    }

    private void processFile(int cipherMode, String inputFile, String outputFile) throws Exception {
        Cipher cipher = Cipher.getInstance(ALGORITHM);
        cipher.init(cipherMode, secretKey);

        try (InputStream in = new FileInputStream(inputFile);
             OutputStream out = new FileOutputStream(outputFile)) {

            byte[] buffer = new byte[8192]; // 8 KB buffer
            int bytesRead;

            while ((bytesRead = in.read(buffer)) != -1) {
                byte[] outputBytes = cipher.update(buffer, 0, bytesRead);
                if (outputBytes != null) {
                    out.write(outputBytes);
                }
            }

            byte[] finalOutputBytes = cipher.doFinal();
            if (finalOutputBytes != null) {
                out.write(finalOutputBytes);
            }
        }
    }

    public static void main(String[] args) {
        try {
            FileEncryptor encryptor = new FileEncryptor();
            String originalFile = "test.txt";
            String encryptedFile = "test.enc";
            String decryptedFile = "test_dec.txt";

            // Create a dummy file for demonstration
            try (OutputStream os = new FileOutputStream(originalFile)) {
                os.write("This is a secret message.".getBytes());
            }

            System.out.println("Encrypting file...");
            encryptor.encrypt(originalFile, encryptedFile);
            System.out.println("File encrypted to " + encryptedFile);

            System.out.println("Decrypting file...");
            encryptor.decrypt(encryptedFile, decryptedFile);
            System.out.println("File decrypted to " + decryptedFile);

        } catch (Exception e) {
            e.printStackTrace();
        }
    }
}
