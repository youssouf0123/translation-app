package com.translation.app;

import com.fasterxml.jackson.databind.JsonNode;
import com.fasterxml.jackson.databind.ObjectMapper;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.stereotype.Service;

import java.io.BufferedReader;
import java.io.InputStreamReader;
import java.nio.charset.StandardCharsets;

@Service
public class PythonTranslationService implements TranslationService {
    private static final Logger logger = LoggerFactory.getLogger(PythonTranslationService.class);
    private static final ObjectMapper mapper = new ObjectMapper();

    private final String pythonBin;
    private final String scriptPath;

    public PythonTranslationService() {
        // Find a Python that has transformers installed
        this.pythonBin = findPython();
        this.scriptPath = extractScript();
        logger.info("Using Python: {}, Script: {}", pythonBin, scriptPath);
    }

    private String findPython() {
        String[] candidates = {"python3.11", "python3"};
        for (String cmd : candidates) {
            try {
                ProcessBuilder pb = new ProcessBuilder(cmd, "-c",
                        "from transformers import pipeline; print('OK')");
                pb.redirectErrorStream(true);
                Process p = pb.start();
                p.waitFor();
                if (p.exitValue() == 0) {
                    return cmd;
                }
            } catch (Exception e) {
                // try next
            }
        }
        return "python3";
    }

    private String extractScript() {
        // Use the script from the scripts directory
        // When running from Maven, resources are in target/classes
        String resourcePath = "/scripts/translate.py";
        try {
            var resource = getClass().getResource(resourcePath);
            if (resource != null) {
                // Extract to a temp file so Python can run it
                var tempFile = java.nio.file.Files.createTempFile("translate", ".py");
                try (var is = resource.openStream()) {
                    java.nio.file.Files.copy(is, tempFile,
                            java.nio.file.StandardCopyOption.REPLACE_EXISTING);
                }
                tempFile.toFile().setExecutable(true);
                return tempFile.toAbsolutePath().toString();
            }
        } catch (Exception e) {
            logger.warn("Failed to extract script from resources: {}", e.getMessage());
        }

        // Fallback: look in the project directory
        String projectPath = System.getProperty("user.dir");
        String scriptPath = projectPath + "/src/main/resources/scripts/translate.py";
        if (java.nio.file.Files.exists(java.nio.file.Path.of(scriptPath))) {
            return scriptPath;
        }

        logger.error("Could not find translate.py script");
        return scriptPath;
    }

    @Override
    public String translateEnglishToFrench(String text) {
        return callPython("en-fr", text);
    }

    @Override
    public String translateFrenchToEnglish(String text) {
        return callPython("fr-en", text);
    }

    private String callPython(String direction, String text) {
        if (text == null || text.trim().isEmpty()) {
            return "";
        }
        try {
            logger.info("Translating {}: {}", direction, text);
            ProcessBuilder pb = new ProcessBuilder(
                    pythonBin, scriptPath, direction, text
            );
            pb.redirectErrorStream(false);
            Process p = pb.start();

            String output;
            try (BufferedReader reader = new BufferedReader(
                    new InputStreamReader(p.getInputStream(), StandardCharsets.UTF_8))) {
                output = reader.readLine();
            }

            int exitCode = p.waitFor();
            if (exitCode != 0 || output == null) {
                // Read stderr for error message
                String error;
                try (BufferedReader errReader = new BufferedReader(
                        new InputStreamReader(p.getErrorStream(), StandardCharsets.UTF_8))) {
                    error = errReader.readLine();
                }
                logger.error("Translation failed: {}", error);
                return "Error translating text";
            }

            JsonNode node = mapper.readTree(output);
            String translated = node.get("translated").asText();
            logger.info("Translation result: {}", translated);
            return translated;

        } catch (Exception e) {
            logger.error("Translation error: {}", e.getMessage());
            return "Error translating text";
        }
    }
}