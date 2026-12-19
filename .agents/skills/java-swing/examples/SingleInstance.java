package example.swing;

import java.io.BufferedReader;
import java.io.IOException;
import java.io.InputStreamReader;
import java.io.PrintWriter;
import java.net.InetAddress;
import java.net.InetSocketAddress;
import java.net.ServerSocket;
import java.net.Socket;
import java.nio.channels.FileChannel;
import java.nio.channels.OverlappingFileLockException;
import java.nio.charset.StandardCharsets;
import java.nio.file.Files;
import java.nio.file.Path;
import java.nio.file.StandardOpenOption;
import java.security.SecureRandom;
import java.time.Duration;
import java.util.ArrayList;
import java.util.HexFormat;
import java.util.List;
import java.util.function.Consumer;

/**
 * One window for the whole app: a second launch (double-clicked file, "Open with", a file
 * manager starting one process per selected file) hands its files to the running one and exits.
 *
 * <p>Built from three parts, each needed:
 * <ul>
 *   <li>A file lock decides who becomes the window. Without it, several launches started at the
 *       same moment all find nobody listening and all open windows.
 *   <li>A socket on the loopback address carries the files. Its port and a random secret are
 *       in a file only this user can read; a request without the secret is ignored.
 *   <li>Launches that lose the lock retry handing over until the winner listens.
 * </ul>
 *
 * <pre>{@code
 * public static void main(String[] args) throws Exception {
 *     List<Path> files = Arrays.stream(args).map(Path::of).toList();
 *     SingleInstance si = SingleInstance.openOrListen(appHome, files,
 *             paths -> SwingUtilities.invokeLater(() -> window().open(paths)), Duration.ofSeconds(20));
 *     if (si == null) {
 *         System.exit(0); // the running window took the files
 *     }
 *     Runtime.getRuntime().addShutdownHook(new Thread(si::close));
 *     SwingUtilities.invokeLater(() -> createWindow(files));
 * }
 * }</pre>
 */
public final class SingleInstance implements AutoCloseable {
    private static final String MAGIC = "open/1";

    private final ServerSocket server;
    private final FileChannel lock;
    private final Path info;

    private SingleInstance(ServerSocket server, FileChannel lock, Path info) {
        this.server = server;
        this.lock = lock;
        this.info = info;
    }

    /**
     * Hands {@code paths} to a running instance and returns null, or, if none is running,
     * becomes the instance and returns it. {@code onOpen} is called on a background thread.
     */
    public static SingleInstance openOrListen(Path home, List<Path> paths, Consumer<List<Path>> onOpen,
            Duration wait) throws IOException {
        Files.createDirectories(home);
        Path info = home.resolve("instance");
        long end = System.nanoTime() + wait.toNanos();
        while (true) {
            if (forward(info, paths)) {
                return null;
            }
            FileChannel ch = FileChannel.open(home.resolve("instance.lock"),
                    StandardOpenOption.CREATE, StandardOpenOption.WRITE);
            boolean mine;
            try {
                mine = ch.tryLock() != null;
            } catch (OverlappingFileLockException e) {
                mine = false;
            }
            if (mine) {
                return listen(info, ch, onOpen);
            }
            ch.close();
            if (System.nanoTime() > end) {
                throw new IOException("another instance holds the lock but doesn't answer");
            }
            try {
                Thread.sleep(50); // the winner is starting to listen
            } catch (InterruptedException e) {
                Thread.currentThread().interrupt();
                throw new IOException(e);
            }
        }
    }

    private static boolean forward(Path info, List<Path> paths) {
        List<String> lines;
        try {
            lines = Files.readAllLines(info, StandardCharsets.UTF_8);
        } catch (IOException e) {
            return false;
        }
        if (lines.size() < 2) {
            return false;
        }
        try (Socket s = new Socket()) {
            s.connect(new InetSocketAddress(InetAddress.getLoopbackAddress(), Integer.parseInt(lines.get(0))), 1000);
            s.setSoTimeout(5000);
            PrintWriter out = new PrintWriter(s.getOutputStream(), false, StandardCharsets.UTF_8);
            out.println(MAGIC);
            out.println(lines.get(1));
            for (Path p : paths) {
                out.println(p.toAbsolutePath().normalize());
            }
            out.println();
            out.flush();
            String reply = new BufferedReader(new InputStreamReader(s.getInputStream(), StandardCharsets.UTF_8)).readLine();
            return "ok".equals(reply);
        } catch (IOException | NumberFormatException e) {
            return false; // a stale file from an instance that crashed
        }
    }

    private static SingleInstance listen(Path info, FileChannel lock, Consumer<List<Path>> onOpen) throws IOException {
        ServerSocket server = new ServerSocket(0, 50, InetAddress.getLoopbackAddress());
        byte[] b = new byte[16];
        new SecureRandom().nextBytes(b);
        String secret = HexFormat.of().formatHex(b);
        Path tmp = info.resolveSibling("instance.tmp");
        Files.writeString(tmp, server.getLocalPort() + "\n" + secret + "\n", StandardCharsets.UTF_8);
        restrictToOwner(tmp);
        Files.move(tmp, info, java.nio.file.StandardCopyOption.REPLACE_EXISTING,
                java.nio.file.StandardCopyOption.ATOMIC_MOVE);
        SingleInstance si = new SingleInstance(server, lock, info);
        Thread t = new Thread(() -> serve(server, secret, onOpen), "single-instance");
        t.setDaemon(true);
        t.start();
        return si;
    }

    private static void restrictToOwner(Path p) {
        try {
            Files.setPosixFilePermissions(p, java.nio.file.attribute.PosixFilePermissions.fromString("rw-------"));
        } catch (UnsupportedOperationException | IOException e) {
            // Windows: the user's profile folder is already private
        }
    }

    private static void serve(ServerSocket server, String secret, Consumer<List<Path>> onOpen) {
        while (!server.isClosed()) {
            try (Socket s = server.accept()) {
                s.setSoTimeout(5000);
                BufferedReader in = new BufferedReader(new InputStreamReader(s.getInputStream(), StandardCharsets.UTF_8));
                if (!MAGIC.equals(in.readLine()) || !secret.equals(in.readLine())) {
                    continue;
                }
                List<Path> paths = new ArrayList<>();
                for (String line; (line = in.readLine()) != null && !line.isEmpty(); ) {
                    paths.add(Path.of(line));
                }
                PrintWriter out = new PrintWriter(s.getOutputStream(), true, StandardCharsets.UTF_8);
                out.println("ok");
                onOpen.accept(paths);
            } catch (IOException | RuntimeException e) {
                // one bad request doesn't stop the listener
            }
        }
    }

    @Override
    public void close() {
        try {
            server.close();
            Files.deleteIfExists(info);
            lock.close();
        } catch (IOException e) {
            // exiting anyway
        }
    }
}
