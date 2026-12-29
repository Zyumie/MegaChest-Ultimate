import java.io.*;
import java.nio.file.*;
import java.util.*;
import java.util.jar.JarFile;
import java.util.spi.ToolProvider;

/** Usage : java tools/ExtractApi.java <HytaleServer.jar>  ->  api-report.txt (signatures uniquement). */
public class ExtractApi {
    static final List<String> WANTED = List.of(
        "JavaPlugin", "JavaPluginInit", "PluginBase",
        "ItemContainerBlock", "ItemContainer", "SimpleItemContainer", "ItemStack",
        "InteractiveCustomUIPage", "CustomUIPage", "UICommandBuilder", "UIEventBuilder", "EventData",
        "PageManager", "Player", "InventoryComponent", "Inventory",
        "OpenCustomUIInteraction", "OpenContainerInteraction", "ContainerBlockWindow", "ContainerWindow",
        "BlockModule", "ItemGridSlot", "BreakBlockEvent", "UseBlockEvent");

    public static void main(String[] args) throws Exception {
        if (args.length != 1 || !Files.isRegularFile(Path.of(args[0]))) {
            System.err.println("Usage : java tools/ExtractApi.java <HytaleServer.jar>");
            System.exit(1);
        }
        ToolProvider javap = ToolProvider.findFirst("javap").orElseThrow(
            () -> new IllegalStateException("javap introuvable : lance avec un JDK (pas un JRE)."));
        List<String> classes = new ArrayList<>();
        Set<String> found = new HashSet<>();
        String version;
        try (JarFile jar = new JarFile(args[0])) {
            version = jar.getManifest() == null ? "?" : jar.getManifest().getMainAttributes().entrySet().toString();
            jar.stream().map(e -> e.getName()).filter(n -> n.endsWith(".class")).forEach(n -> {
                String fqcn = n.substring(0, n.length() - 6).replace('/', '.');
                String simple = fqcn.substring(fqcn.lastIndexOf('.') + 1);
                String outer = simple.split("\\$")[0];
                if (WANTED.contains(outer)) { classes.add(fqcn); found.add(outer); }
            });
        }
        Collections.sort(classes);
        try (PrintWriter out = new PrintWriter("api-report.txt", "UTF-8")) {
            out.println("Manifest : " + version);
            out.println("Introuvables : " + WANTED.stream().filter(w -> !found.contains(w)).toList());
            for (String c : classes) {
                out.println("\n===== " + c);
                javap.run(out, out, "-protected", "-classpath", args[0], c);
            }
        }
        System.out.println("api-report.txt écrit (" + classes.size() + " classes).");
    }
}
