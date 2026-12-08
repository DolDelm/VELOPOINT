package velopoint.service;

import velopoint.model.*;
import velopoint.dao.DBConnection;
import java.sql.*;
import java.util.*;

public class Station {
    private final String name;
    // Map обеспечивает поиск велосипедов по ID; List сохраняет порядок для консольного меню.
    private final Map<Integer, Bicycle> byId = new LinkedHashMap<>();
    private final List<Bicycle> bicycles = new ArrayList<>();
    // Set содержит только уникальные типы велосипедов.
    private final Set<String> types = new HashSet<>();

    public Station(String name) { this.name = name; }

    public void loadBicycles() throws SQLException {
        String sql = "SELECT id, name, price_per_hour, available, gear_count FROM bicycles ORDER BY id";
        // Сначала загружаем во временную коллекцию: ошибка БД не уничтожит текущий список.
        List<Bicycle> loaded = new ArrayList<>();
        try (Connection c = DBConnection.getConnection();
             PreparedStatement st = c.prepareStatement(sql);
             ResultSet rs = st.executeQuery()) {
            while (rs.next()) {
                int id = rs.getInt("id");
                String n = rs.getString("name");
                int price = rs.getInt("price_per_hour");
                boolean free = rs.getBoolean("available");
                int gears = rs.getInt("gear_count");
                loaded.add(gears > 0 ? new MountainBike(id, n, price, free, gears)
                                     : new Bicycle(id, n, price, free));
            }
        }
        bicycles.clear();
        byId.clear();
        types.clear();
        for (Bicycle b : loaded) {
            bicycles.add(b);
            byId.put(b.getId(), b);
            types.add(b.getType());
        }
    }

    public void addBicycle(Bicycle bicycle) throws RentalException {
        if (bicycle == null) throw new RentalException("Нельзя добавить пустой велосипед.");
        if (byId.containsKey(bicycle.getId()))
            throw new RentalException("Велосипед с таким ID уже есть на станции.");
        bicycles.add(bicycle);
        byId.put(bicycle.getId(), bicycle);
        types.add(bicycle.getType());
    }

    public Bicycle findBicycle(int id) { return byId.get(id); }
    public int getBicycleCount() { return bicycles.size(); }
    public Bicycle getBicycleAt(int index) {
        return index < 0 || index >= bicycles.size() ? null : bicycles.get(index);
    }
    public Set<String> getTypes() { return Collections.unmodifiableSet(types); }
    public String getName() { return name; }
}
