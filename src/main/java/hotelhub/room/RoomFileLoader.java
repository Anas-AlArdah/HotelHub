package hotelhub.room;

import hotelhub.error.RoomLoadException;
import hotelhub.repository.RoomRepository;
import java.io.BufferedReader;
import java.io.IOException;
import java.io.InputStream;
import java.io.InputStreamReader;
import java.nio.charset.StandardCharsets;
import java.nio.file.Files;
import java.nio.file.Path;
import java.util.LinkedHashMap;
import java.util.Map;

public final class RoomFileLoader {
    private final Map<String, RoomCreator> creators;
    private final RoomRepository rooms;

    public RoomFileLoader(Map<String, RoomCreator> creators, RoomRepository rooms) {
        this.creators = Map.copyOf(creators);
        this.rooms = rooms;
    }

    public void load(Path file) {
        try {
            load(Files.newInputStream(file));
        } catch (IOException exception) {
            throw new RoomLoadException("Could not read room file " + file + ".", exception);
        }
    }

    public void load(InputStream input) {
        if (input == null) {
            throw new RoomLoadException("The rooms.txt resource could not be found.");
        }
        Map<Integer, Room> loaded = new LinkedHashMap<>();
        try (BufferedReader reader = new BufferedReader(new InputStreamReader(input, StandardCharsets.UTF_8))) {
            int lineNumber = 0;
            String line;
            while ((line = reader.readLine()) != null) {
                lineNumber++;
                line = line.strip();
                if (!line.isEmpty() && !line.startsWith("#")) {
                    Room room = parseRoom(line, lineNumber);
                    if (loaded.putIfAbsent(room.number(), room) != null || rooms.find(room.number()).isPresent()) {
                        throw new RoomLoadException("Room file line " + lineNumber
                                + " has duplicate room number " + room.number() + ".");
                    }
                }
            }
        } catch (IOException exception) {
            throw new RoomLoadException("Could not read room data.", exception);
        }
        loaded.values().forEach(rooms::save);
    }

    private Room parseRoom(String line, int lineNumber) {
        String[] fields = line.split(";", -1);
        String location = "Room file line " + lineNumber + ": ";
        if (fields.length < 2 || fields.length > 3) {
            throw new RoomLoadException(location + "use TYPE;NUMBER[;STATUS].");
        }
        RoomCreator creator = creators.get(fields[0].strip());
        if (creator == null) {
            throw new RoomLoadException(location + "unknown room type " + fields[0].strip() + ".");
        }
        try {
            int number = Integer.parseInt(fields[1].strip());
            RoomStatus status = fields.length == 3 ? RoomStatus.valueOf(fields[2].strip()) : RoomStatus.AVAILABLE;
            return creator.create(number, status);
        } catch (IllegalArgumentException exception) {
            throw new RoomLoadException(location + "invalid room number or status.", exception);
        }
    }
}
