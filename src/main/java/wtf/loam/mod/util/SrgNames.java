package wtf.loam.mod.util;

import java.io.IOException;
import java.io.UncheckedIOException;
import java.nio.charset.StandardCharsets;
import java.nio.file.Files;
import java.nio.file.Paths;
import java.util.HashMap;
import java.util.Map;
import java.util.regex.Matcher;
import java.util.regex.Pattern;

/**
 * The hooks name Minecraft members by their SRG names (func_..., field_...), which are the names in the real game.
 * In the development client the members have MCP names instead, so runClient passes the folder of the MCP tables in
 * the "loam.dev.mcp" property and the names are translated here. In the real game {@link #map} returns its argument.
 */
public final class SrgNames {
    private static final Pattern SRG_NAME = Pattern.compile("(?:func|field)_\\d+_[A-Za-z]+_?");
    private static final Map<String, String> NAMES = load(System.getProperty("loam.dev.mcp"));

    private SrgNames() {
    }

    public static String map(String text) {
        if (NAMES.isEmpty()) {
            return text;
        }

        Matcher matcher = SRG_NAME.matcher(text);
        StringBuffer result = new StringBuffer();
        while (matcher.find()) {
            String name = NAMES.getOrDefault(matcher.group(), matcher.group());
            matcher.appendReplacement(result, Matcher.quoteReplacement(name));
        }

        return matcher.appendTail(result).toString();
    }

    private static Map<String, String> load(String folder) {
        Map<String, String> names = new HashMap<>();
        if (folder == null) {
            return names;
        }

        try {
            for (String file : new String[]{"methods.csv", "fields.csv"}) {
                for (String line : Files.readAllLines(Paths.get(folder, file), StandardCharsets.UTF_8)) {
                    String[] columns = line.split(",", 3);
                    names.put(columns[0], columns[1]);
                }
            }
        } catch (IOException e) {
            throw new UncheckedIOException(e);
        }

        return names;
    }
}
