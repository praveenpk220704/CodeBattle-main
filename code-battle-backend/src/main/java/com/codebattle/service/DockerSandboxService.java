package com.codebattle.service;

import com.codebattle.dto.ExecutionResult;
import org.springframework.stereotype.Service;

import java.io.*;
import java.nio.file.Files;
import java.nio.file.Path;
import java.nio.file.Paths;
import java.util.UUID;
import java.util.concurrent.TimeUnit;

@Service
public class DockerSandboxService {

    // Use the system temp directory — works on both Windows and Linux
    private static final String SANDBOX_DIR = System.getProperty("java.io.tmpdir") + File.separator + "codebattle-sandbox";

    // Increased timeout for Java which needs JVM cold start (~3-4s)
    private static final int TIMEOUT_SECONDS = 15;

    public DockerSandboxService() {
        File dir = new File(SANDBOX_DIR);
        if (!dir.exists()) {
            dir.mkdirs();
        }
    }

    public ExecutionResult executeCode(String language, String code, String input) {
        String executionId = UUID.randomUUID().toString();
        Path dirPath = Paths.get(SANDBOX_DIR, executionId);

        try {
            Files.createDirectories(dirPath);

            String fileName = getFileName(language);
            Path codePath = dirPath.resolve(fileName);

            if (language.equalsIgnoreCase("sql")) {
                Files.writeString(dirPath.resolve("query.sql"), code);
                String pyWrapper = "import sqlite3, sys\n" +
                                   "conn = sqlite3.connect(':memory:')\n" +
                                   "cursor = conn.cursor()\n" +
                                   "schema = sys.stdin.read()\n" +
                                   "cursor.executescript(schema)\n" +
                                   "with open('query.sql', 'r') as f:\n" +
                                   "    query = f.read()\n" +
                                   "try:\n" +
                                   "    cursor.execute(query)\n" +
                                   "    if cursor.description:\n" +
                                   "        columns = [desc[0] for desc in cursor.description]\n" +
                                   "        print(','.join(columns))\n" +
                                   "        for row in cursor.fetchall():\n" +
                                   "            print(','.join(map(str, row)))\n" +
                                   "except Exception as e:\n" +
                                   "    print(str(e), file=sys.stderr)\n";
                Files.writeString(codePath, pyWrapper);
            } else {
                Files.writeString(codePath, code);
            }

            String inputData = input == null ? "" : input;

            long startTime = System.currentTimeMillis();

            // For Java, compile first as a separate step
            if (language.equalsIgnoreCase("java")) {
                // --- Compile step ---
                ProcessBuilder compilePb = buildCompileProcess(dirPath, fileName);
                if (compilePb != null) {
                    compilePb.directory(dirPath.toFile());
                    compilePb.redirectErrorStream(false);
                    Process compileProcess = compilePb.start();
                    // Feed empty input to avoid blocking
                    try (OutputStream os = compileProcess.getOutputStream()) { os.close(); }
                    boolean compiled = compileProcess.waitFor(15, TimeUnit.SECONDS);
                    if (!compiled) {
                        compileProcess.destroyForcibly();
                        cleanup(dirPath);
                        return ExecutionResult.builder()
                                .isTimeout(true)
                                .executionTimeMs(15000)
                                .build();
                    }
                    String compileError = readStream(compileProcess.getInputStream()) + readStream(compileProcess.getErrorStream());
                    if (compileProcess.exitValue() != 0) {
                        cleanup(dirPath);
                        return ExecutionResult.builder()
                                .output("")
                                .error(compileError.trim())
                                .isCompileError(true)
                                .executionTimeMs(System.currentTimeMillis() - startTime)
                                .build();
                    }
                }
            }

            // --- Run step ---
            ProcessBuilder runPb = buildRunProcess(language, dirPath, fileName);
            runPb.directory(dirPath.toFile());
            runPb.redirectErrorStream(false);
            Process runProcess = runPb.start();

            // Write input to process stdin in a background thread to avoid blocking
            Thread inputWriter = new Thread(() -> {
                try (OutputStream os = runProcess.getOutputStream()) {
                    os.write(inputData.getBytes());
                    os.flush();
                } catch (IOException ignored) {}
            });
            inputWriter.start();

            // Read stdout and stderr concurrently to avoid deadlock
            final StringBuilder outBuf = new StringBuilder();
            final StringBuilder errBuf = new StringBuilder();
            Thread outReader = new Thread(() -> {
                try { outBuf.append(readStream(runProcess.getInputStream())); } catch (IOException ignored) {}
            });
            Thread errReader = new Thread(() -> {
                try { errBuf.append(readStream(runProcess.getErrorStream())); } catch (IOException ignored) {}
            });
            outReader.start();
            errReader.start();

            boolean finished = runProcess.waitFor(TIMEOUT_SECONDS, TimeUnit.SECONDS);
            long executionTime = System.currentTimeMillis() - startTime;

            outReader.join(2000);
            errReader.join(2000);

            if (!finished) {
                runProcess.destroyForcibly();
                cleanup(dirPath);
                return ExecutionResult.builder()
                        .isTimeout(true)
                        .executionTimeMs(TIMEOUT_SECONDS * 1000L)
                        .build();
            }

            String output = outBuf.toString();
            String error = errBuf.toString();
            boolean isError = runProcess.exitValue() != 0;

            boolean isCompileError = false;
            boolean isRuntimeError = false;
            if (isError) {
                if (language.equalsIgnoreCase("java") && error.contains("error:")) {
                    isCompileError = true;
                } else {
                    isRuntimeError = true;
                }
            }

            cleanup(dirPath);

            return ExecutionResult.builder()
                    .output(output.trim())
                    .error(error.trim())
                    .executionTimeMs(executionTime)
                    .isCompileError(isCompileError)
                    .isRuntimeError(isRuntimeError)
                    .build();

        } catch (Exception e) {
            e.printStackTrace();
            cleanup(dirPath);
            return ExecutionResult.builder()
                    .error("Internal Server Error: " + e.getMessage())
                    .isRuntimeError(true)
                    .build();
        }
    }

    private String getFileName(String language) {
        return switch (language.toLowerCase()) {
            case "java" -> "Solution.java";
            case "python" -> "solution.py";
            case "javascript" -> "solution.js";
            case "sql" -> "execute.py";
            default -> "solution.txt";
        };
    }

    /**
     * Builds a compile-only ProcessBuilder for languages that need it.
     * Returns null if no separate compile step is needed.
     */
    private ProcessBuilder buildCompileProcess(Path dirPath, String fileName) {
        boolean isWin = System.getProperty("os.name").toLowerCase().contains("win");
        if (isWin) {
            return new ProcessBuilder("cmd.exe", "/c", "javac " + fileName);
        } else {
            return new ProcessBuilder("sh", "-c", "javac " + fileName);
        }
    }

    /**
     * Builds a run ProcessBuilder. Stdin is fed programmatically, NOT via shell redirection.
     */
    private ProcessBuilder buildRunProcess(String language, Path dirPath, String fileName) {
        boolean isWin = System.getProperty("os.name").toLowerCase().contains("win");

        return switch (language.toLowerCase()) {
            case "java" -> isWin
                    ? new ProcessBuilder("cmd.exe", "/c", "java -cp \"" + dirPath.toAbsolutePath() + "\" Solution")
                    : new ProcessBuilder("java", "-cp", dirPath.toAbsolutePath().toString(), "Solution");
            case "python" -> isWin
                    ? new ProcessBuilder("cmd.exe", "/c", "python \"" + dirPath.resolve(fileName).toAbsolutePath() + "\"")
                    : new ProcessBuilder("python3", dirPath.resolve(fileName).toAbsolutePath().toString());
            case "javascript" -> isWin
                    ? new ProcessBuilder("cmd.exe", "/c", "node \"" + dirPath.resolve(fileName).toAbsolutePath() + "\"")
                    : new ProcessBuilder("node", dirPath.resolve(fileName).toAbsolutePath().toString());
            case "sql" -> isWin
                    ? new ProcessBuilder("cmd.exe", "/c", "python \"" + dirPath.resolve(fileName).toAbsolutePath() + "\"")
                    : new ProcessBuilder("python3", dirPath.resolve(fileName).toAbsolutePath().toString());
            default -> throw new IllegalArgumentException("Unsupported language: " + language);
        };
    }

    private void cleanup(Path dirPath) {
        try {
            if (Files.exists(dirPath)) {
                Files.walk(dirPath)
                        .sorted(java.util.Comparator.reverseOrder())
                        .map(Path::toFile)
                        .forEach(File::delete);
            }
        } catch (IOException e) {
            e.printStackTrace();
        }
    }

    private String readStream(InputStream is) throws IOException {
        BufferedReader reader = new BufferedReader(new InputStreamReader(is));
        StringBuilder sb = new StringBuilder();
        String line;
        while ((line = reader.readLine()) != null) {
            sb.append(line).append("\n");
        }
        return sb.toString();
    }
}
