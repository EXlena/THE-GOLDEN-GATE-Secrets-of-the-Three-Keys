package com.goldengate.logic;

import com.goldengate.exception.MapLoadException;

import java.io.BufferedReader;
import java.io.IOException;
import java.io.InputStream;
import java.io.InputStreamReader;
import java.nio.charset.StandardCharsets;
import java.nio.file.Files;
import java.nio.file.Path;
import java.util.ArrayList;
import java.util.List;

/** Membaca berkas peta teks dari classpath atau dari disk. */
public final class MapLoader {

    public static final String DEFAULT_RESOURCE = "/maps/dungeon.map";

    private MapLoader() {
    }

    public static List<String> loadResource(String resource) throws MapLoadException {
        try (InputStream in = MapLoader.class.getResourceAsStream(resource)) {
            if (in == null) {
                throw new MapLoadException("Berkas peta tidak ditemukan: " + resource);
            }
            return readAll(new BufferedReader(new InputStreamReader(in, StandardCharsets.UTF_8)));
        } catch (IOException e) {
            throw new MapLoadException("Gagal membaca peta " + resource, e);
        }
    }

    public static List<String> loadFile(Path path) throws MapLoadException {
        try (BufferedReader r = Files.newBufferedReader(path, StandardCharsets.UTF_8)) {
            return readAll(r);
        } catch (IOException e) {
            throw new MapLoadException("Gagal membaca peta " + path, e);
        }
    }

    private static List<String> readAll(BufferedReader r) throws IOException {
        List<String> lines = new ArrayList<>();
        String l;
        while ((l = r.readLine()) != null) {
            lines.add(l);
        }
        return lines;
    }
}
