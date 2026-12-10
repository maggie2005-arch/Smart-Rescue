package scers.data;

import java.io.BufferedReader;
import java.io.BufferedWriter;
import java.io.IOException;
import java.nio.charset.StandardCharsets;
import java.nio.file.Files;
import java.nio.file.Path;
import java.nio.file.StandardCopyOption;
import java.util.ArrayList;
import java.util.LinkedHashMap;
import java.util.List;
import java.util.Map;
import java.util.function.Predicate;

import scers.common.CsvUtil;
import scers.common.DataAccessException;

/**
 * Base class for every repository. Reading, writing, searching and ID
 * generation are written once here; each subclass only says how to turn
 * one of its objects into CSV fields and back.
 *
 * @param <T> the type of record stored
 */
public abstract class Repository<T> {

    private final Path file;
    private final Map<String, T> items = new LinkedHashMap<>();

    protected Repository(Path file) {
        this.file = file;
    }

    /** Reads every record from the file. A missing file simply means no records yet. */
    public void load() throws DataAccessException {
        items.clear();
        if (!Files.exists(file)) {
            return;
        }
        int lineNumber = 1;
        try (BufferedReader reader = Files.newBufferedReader(file, StandardCharsets.UTF_8)) {
            reader.readLine(); // skip the header row
            String line;
            while ((line = reader.readLine()) != null) {
                lineNumber++;
                if (line.isBlank()) {
                    continue;
                }
                T item = fromFields(CsvUtil.parseLine(line));
                items.put(idOf(item), item);
            }
        } catch (IOException e) {
            throw new DataAccessException("Could not read " + file.getFileName() + ".", e);
        } catch (RuntimeException e) {
            throw new DataAccessException("Bad data in " + file.getFileName() + " on line " + lineNumber
                    + ": " + e.getMessage(), e);
        } catch (DataAccessException e) {
            throw new DataAccessException(file.getFileName() + " line " + lineNumber + ": " + e.getMessage(), e);
        }
    }

    /** Adds or updates a record and writes the whole file. */
    public void save(T item) throws DataAccessException {
        items.put(idOf(item), item);
        writeAll();
    }

    public T findById(String id) {
        return items.get(id);
    }

    public List<T> findAll() {
        return new ArrayList<>(items.values());
    }

    public List<T> search(Predicate<? super T> condition) {
        List<T> results = new ArrayList<>();
        for (T item : items.values()) {
            if (condition.test(item)) {
                results.add(item);
            }
        }
        return results;
    }

    /** One more than the highest number used in IDs with this prefix, for example 4 after INC-0003. */
    public int nextNumber(String prefix) {
        int highest = 0;
        for (String id : items.keySet()) {
            if (id.startsWith(prefix)) {
                try {
                    highest = Math.max(highest, Integer.parseInt(id.substring(prefix.length())));
                } catch (NumberFormatException e) {
                    // An ID that does not end in a number is ignored for numbering.
                }
            }
        }
        return highest + 1;
    }

    public String nextId(String prefix, int digits) {
        return prefix + String.format("%0" + digits + "d", nextNumber(prefix));
    }

    /**
     * Writes to a temporary file first and then replaces the real file,
     * so a failure part-way through never leaves a half-written data file.
     */
    private void writeAll() throws DataAccessException {
        try {
            Path folder = file.toAbsolutePath().getParent();
            Files.createDirectories(folder);
            Path temp = folder.resolve(file.getFileName() + ".tmp");
            try (BufferedWriter writer = Files.newBufferedWriter(temp, StandardCharsets.UTF_8)) {
                writer.write(CsvUtil.toLine(header()));
                writer.newLine();
                for (T item : items.values()) {
                    writer.write(CsvUtil.toLine(toFields(item)));
                    writer.newLine();
                }
            }
            Files.move(temp, file, StandardCopyOption.REPLACE_EXISTING);
        } catch (IOException e) {
            throw new DataAccessException("Could not save " + file.getFileName() + ".", e);
        }
    }

    protected static void requireFields(String[] fields, int count) throws DataAccessException {
        if (fields.length < count) {
            throw new DataAccessException("expected " + count + " fields but found " + fields.length + ".");
        }
    }

    protected static String join(List<String> values) {
        return String.join(";", values);
    }

    protected static List<String> split(String value) {
        List<String> parts = new ArrayList<>();
        for (String part : value.split(";")) {
            if (!part.isBlank()) {
                parts.add(part.trim());
            }
        }
        return parts;
    }

    protected abstract String idOf(T item);

    protected abstract String[] header();

    protected abstract String[] toFields(T item);

    protected abstract T fromFields(String[] fields) throws DataAccessException;
}
