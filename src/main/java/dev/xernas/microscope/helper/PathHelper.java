package dev.xernas.microscope.helper;

import java.io.FileNotFoundException;
import java.io.IOException;
import java.io.InputStream;
import java.net.URI;
import java.net.URISyntaxException;
import java.net.URL;
import java.nio.charset.Charset;
import java.nio.file.*;
import java.util.ArrayList;
import java.util.Collections;
import java.util.List;

public class PathHelper {

    private static final List<FileSystem> CREATED_FILE_SYSTEMS = new ArrayList<>();

    public static String getStringOf(Path path) throws IOException {
        return getStringOf(path, Charset.defaultCharset());
    }

    public static String getStringOf(Path path, Charset encoding) throws IOException {
        return new String(getBytesOf(path), encoding);
    }

    public static byte[] getBytesOf(Path path) throws IOException {
        return getStream(path).readAllBytes();
    }

    public static InputStream getStream(Path path) throws IOException {
        return Files.newInputStream(path, StandardOpenOption.READ);
    }

    public static List<Path> list(Path path) throws IOException {
        List<Path> paths = new ArrayList<>();
        try (DirectoryStream<Path> stream = Files.newDirectoryStream(path)) {
            for (Path entry : stream) {
                paths.add(entry);
            }
        }
        return paths;
    }

    public static Path getResourcePath(String path) throws FileNotFoundException, URISyntaxException {
        return getResourcePath(getContextClassLoader(), path);
    }

    public static Path getResourcePath(ClassLoader loader, String path) throws FileNotFoundException, URISyntaxException {
        URL resource = loader.getResource(path);
        if (resource == null) {
            throw new FileNotFoundException("'" + path + "' wasn't found");
        }
        URI resourceUri = resource.toURI();
        if (resourceUri.getScheme().equals("jar")) {
            FileSystem fileSystem;
            try {
                fileSystem = FileSystems.newFileSystem(resourceUri, Collections.emptyMap());
                CREATED_FILE_SYSTEMS.add(fileSystem);
            } catch (FileSystemAlreadyExistsException | IOException e) {
                fileSystem = FileSystems.getFileSystem(resourceUri);
            }
            if (fileSystem == null) throw new FileNotFoundException("File system for '" + path + "' couldn't be created");
            return fileSystem.getPath(path);
        }
        return Paths.get(resourceUri);
    }

    public static void clear() throws IOException {
        for (FileSystem fs : CREATED_FILE_SYSTEMS) {
            fs.close();
        }
        CREATED_FILE_SYSTEMS.clear();
    }

    private static ClassLoader getContextClassLoader() {
        return Thread.currentThread().getContextClassLoader();
    }

}
