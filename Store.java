import java.io.*;
import java.nio.file.*;
import java.util.*;

class Store {
    private final Path folder;
    private final String[] names = {"persons.dat","gifts.dat","records.dat"};
    private final List<Map<Integer,Object>> tables = new ArrayList<>();

    Store(Path folder) throws Exception {
        this.folder = Files.createDirectories(folder);
        for (String name : names) {
            Path file = folder.resolve(name);
            Map<Integer,Object> rows = new LinkedHashMap<>();
            if (Files.exists(file)) {
                try (var input = new ObjectInputStream(Files.newInputStream(file))) {
                    input.setObjectInputFilter(ObjectInputFilter.Config.createFilter(
                        "maxdepth=12;maxrefs=1000000;Person;Gift;GiftRecord;Date;Direction;java.lang.*;java.util.*;!*"));
                    var saved = (Map<?,?>) input.readObject();
                    saved.forEach((id,item) -> rows.put((Integer)id,item));
                }
            }
            tables.add(rows);
        }
    }

    Collection<Object> all(int tab) { return tables.get(tab).values(); }
    Object find(int tab, int id) { return tables.get(tab).get(id); }
    int next(int tab) {
        return tables.get(tab).keySet().stream().mapToInt(i -> i).max().orElse(0)+1;
    }

    // Null means delete. Protect the two foreign keys before changing data.
    void save(int tab, int id, Object item) throws IOException {
        if (item == null && tab < 2) {
            for (Object row : all(2)) {
                GiftRecord r = (GiftRecord) row;
                if ((tab == 0 ? r.personId() : r.giftId()) == id)
                    throw new IllegalArgumentException("This item is used in Gift Record #" + r.getId());
            }
        }
        if (item instanceof GiftRecord r &&
            (find(0,r.personId()) == null || find(1,r.giftId()) == null))
            throw new IllegalArgumentException("Select an existing person and gift.");

        // Commit memory only after the replacement file is ready.
        var copy = new LinkedHashMap<>(tables.get(tab));
        if (item == null) copy.remove(id);
        else copy.put(id,item);
        Path temp = Files.createTempFile(folder,"save",".tmp");
        try {
            try (var output = new ObjectOutputStream(Files.newOutputStream(temp))) {
                output.writeObject(copy);
            }
            Files.move(temp,folder.resolve(names[tab]),StandardCopyOption.REPLACE_EXISTING);
            tables.set(tab,copy);
        } finally {
            Files.deleteIfExists(temp);
        }
    }
}
