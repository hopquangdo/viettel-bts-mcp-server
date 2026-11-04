package vn.edu.huce.iic.bts_ops_platform.mcp.common.tool;

import static org.junit.jupiter.api.Assertions.assertTrue;

import java.io.IOException;
import java.nio.file.Files;
import java.nio.file.Path;
import java.util.HashSet;
import java.util.List;
import java.util.Set;
import java.util.regex.Matcher;
import java.util.regex.Pattern;
import java.util.stream.Stream;
import org.junit.jupiter.api.Test;

/** Mỗi tool phải có đủ "Dùng khi", "Trả về", "Không dùng khi"; tên tool nhắc trong "Không dùng khi" phải tồn tại. */
class ToolDescriptionTest {

    private static final Pattern TOOL =
            Pattern.compile("@Tool\\(name = \"(\\w+)\", description = \"\"\"(.*?)\"\"\"", Pattern.DOTALL);
    private static final Pattern NAME = Pattern.compile("\\b([a-z]+_[a-z_]+)\\b");

    @Test
    void everyToolDescriptionFollowsTheTemplate() throws IOException {
        Path root = Path.of("src/main/java");
        Set<String> names = new HashSet<>();
        List<String[]> tools = new java.util.ArrayList<>();
        try (Stream<Path> files = Files.walk(root)) {
            for (Path file : files.filter(p -> p.toString().endsWith("Tools.java")).toList()) {
                Matcher m = TOOL.matcher(Files.readString(file));
                while (m.find()) {
                    names.add(m.group(1));
                    tools.add(new String[] {m.group(1), m.group(2)});
                }
            }
        }
        for (String[] tool : tools) {
            for (String part : List.of("Dùng khi:", "Trả về:", "Không dùng khi:")) {
                assertTrue(tool[1].contains(part), tool[0] + " thiếu \"" + part + "\"");
            }
            for (String line : tool[1].split("\n")) {
                if (!line.strip().startsWith("Không dùng khi")) {
                    continue;
                }
                Matcher refs = NAME.matcher(line);
                while (refs.find()) {
                    String ref = refs.group(1);
                    assertTrue(names.contains(ref) || !Character.isLowerCase(ref.charAt(0)) || isParam(ref),
                            tool[0] + " nhắc tool không tồn tại: " + ref);
                }
            }
        }
    }

    private static boolean isParam(String token) {
        return token.startsWith("so_") || token.startsWith("loai");
    }
}
