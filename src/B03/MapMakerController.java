// Menghubungkan MapBuilder, MapValidator, dan MapStorage.

public class MapMakerController {

    private MapBuilder builder;
    private MapValidator validator;
    private MapStorage storage;
    private TileFactory factory;

    public MapMakerController() {
        builder = new MapBuilder(14, 10);
        validator = new MapValidator();
        storage = new MapStorage();
        factory = new TileFactory();
    }

    public void placeTile(Position pos, char symbol) {
        builder.setCell(pos, symbol);
    }

    public GameMap createMap() {
        return builder.build();
    }

    public GameMap buildAndValidate() {
        GameMap map = createMap();

        if (validator.validateMap(map)) {
            return map;
        }

        return null;
    }

    public void saveCustomMap(String filePath) {
        GameMap map = buildAndValidate();

        if (map != null) {
            storage.saveToFile(map, filePath);
        }
    }
}