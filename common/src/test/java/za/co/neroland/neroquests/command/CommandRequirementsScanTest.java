package za.co.neroland.neroquests.command;

import static org.junit.jupiter.api.Assertions.assertTrue;

import java.io.IOException;
import java.nio.charset.StandardCharsets;
import java.nio.file.Files;
import java.nio.file.Path;
import java.util.ArrayList;
import java.util.List;
import java.util.Set;
import java.util.regex.Matcher;
import java.util.regex.Pattern;
import java.util.stream.Stream;

import org.junit.jupiter.api.Test;

/**
 * A source scan of every command tree. Minecraft 26.4 (and Fabric API's check on it) accepts only a plain
 * permission check in {@code requires(...)}: a lambda, a method reference or a composed predicate crashes world
 * creation. So every {@code .requires(...)} argument must be one of the permission helpers or a direct
 * {@code Commands.hasPermission(...)}; any other condition belongs in the command's execution
 * ({@code QuestCommands.guard}). Disabled Stonecutter blocks (other Minecraft lines) are block comments and skipped.
 */
class CommandRequirementsScanTest {

    private static final Pattern REQUIRES = Pattern.compile("\\.requires\\(");
    private static final Pattern BLOCK_COMMENT = Pattern.compile("/\\*.*?\\*/", Pattern.DOTALL);
    private static final Set<String> ALLOWED = Set.of("gamemasters()", "admins()", "owners()");

    @Test
    void everyRequirementIsAPlainPermissionCheck() throws IOException {
        String configured = System.getProperty("neroquests.commonResources");
        Path resources = configured != null ? Path.of(configured) : Path.of("../../../common/src/main/resources");
        Path repo = resources.toAbsolutePath().normalize().getParent().getParent().getParent().getParent();
        List<Path> roots = new ArrayList<>();
        for (String module : List.of("common", "fabric", "neoforge", "forge")) {
            Path root = repo.resolve(module).resolve("src/main/java");
            if (Files.isDirectory(root)) {
                roots.add(root);
            }
        }
        List<Path> sources = new ArrayList<>();
        for (Path root : roots) {
            try (Stream<Path> files = Files.walk(root)) {
                files.filter(path -> path.toString().endsWith(".java")).forEach(sources::add);
            }
        }
        assertTrue(sources.size() > 50, "sources found under " + repo);

        List<String> offenders = new ArrayList<>();
        int checked = 0;
        for (Path file : sources) {
            String source = BLOCK_COMMENT.matcher(Files.readString(file, StandardCharsets.UTF_8)).replaceAll("");
            Matcher matcher = REQUIRES.matcher(source);
            while (matcher.find()) {
                String argument = argumentAt(source, matcher.end()).strip();
                if (argument.isEmpty()) {
                    continue; // a record accessor such as definition.requires(), not a command node
                }
                checked++;
                boolean allowed = ALLOWED.contains(argument)
                        || (argument.startsWith("Commands.hasPermission(") && !argument.contains("->")
                                && !argument.contains("::"));
                if (!allowed) {
                    offenders.add(repo.relativize(file) + ": .requires(" + argument + ")");
                }
            }
        }
        assertTrue(checked > 0, "no command requirements found");
        assertTrue(offenders.isEmpty(), "requirements Minecraft 26.4 rejects: " + offenders);
    }

    /** The text between the opening parenthesis just before {@code start} and its matching close. */
    private static String argumentAt(String source, int start) {
        int depth = 1;
        for (int i = start; i < source.length(); i++) {
            char c = source.charAt(i);
            if (c == '(') {
                depth++;
            } else if (c == ')' && --depth == 0) {
                return source.substring(start, i);
            }
        }
        return source.substring(start);
    }
}
