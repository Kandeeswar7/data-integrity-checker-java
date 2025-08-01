package com.example.checker.service;

import org.bouncycastle.jcajce.provider.digest.*;
import org.springframework.stereotype.Service;
import org.springframework.web.multipart.MultipartFile;

import java.io.*;
import java.nio.file.*;
import java.security.MessageDigest;
import java.util.*;

@Service
public class HashService {

    private final String HASH_DIR = "hashes";

    public String computeHash(InputStream is, String algo) throws Exception {
        MessageDigest digest;
        if (algo.equals("sha3_512")) {
            digest = new SHA3.Digest512();
        } else if (algo.equals("blake2b")) {
            digest = new Blake2b.Blake2b512();
        } else {
            throw new IllegalArgumentException("Unsupported Algorithm: " + algo);
        }

        byte[] buffer = new byte[8192];
        int read;
        while ((read = is.read(buffer)) != -1) {
            digest.update(buffer, 0, read);
        }
        byte[] hashBytes = digest.digest();

        StringBuilder sb = new StringBuilder();
        for (byte b : hashBytes)
            sb.append(String.format("%02x", b));
        return sb.toString();
    }

    public void saveHash(MultipartFile file, String algo) throws Exception {
        String fileName = file.getOriginalFilename();
        String baseName = fileName.substring(0, fileName.lastIndexOf('.'));
        File dir = new File(HASH_DIR, baseName);
        dir.mkdirs();

        int next = Objects.requireNonNull(dir.list()).length + 1;
        File outFile = new File(dir, next + ".txt");

        String hash = computeHash(file.getInputStream(), algo);
        try (FileWriter writer = new FileWriter(outFile)) {
            writer.write(algo + ":" + hash);
        }
    }

    public boolean verifyFile(MultipartFile file) throws Exception {
        String fileName = file.getOriginalFilename();
        String baseName = fileName.substring(0, fileName.lastIndexOf('.'));
        File dir = new File(HASH_DIR, baseName);

        if (!dir.exists() || dir.list().length == 0) {
            return false;
        }

        File latest = Arrays.stream(Objects.requireNonNull(dir.listFiles()))
                .max(Comparator.comparingInt(f -> Integer.parseInt(f.getName().replace(".txt", ""))))
                .orElseThrow();

        try (BufferedReader reader = new BufferedReader(new FileReader(latest))) {
            String[] parts = reader.readLine().split(":");
            String algo = parts[0];
            String savedHash = parts[1];
            String currentHash = computeHash(file.getInputStream(), algo);
            return savedHash.equals(currentHash);
        }
    }
}