import java.io.IOException;
import java.nio.ByteBuffer;
import java.nio.ByteOrder;
import java.nio.charset.StandardCharsets;
import java.nio.file.Files;
import java.nio.file.Path;
import java.util.HashSet;
import java.util.Locale;
import java.util.Set;
import java.util.zip.ZipEntry;
import java.util.zip.ZipFile;

public final class VerifyJavaApk {
    private VerifyJavaApk() {}

    public static void main(String[] args) throws IOException {
        if (args.length < 1 || args.length > 2) {
            System.err.println("Usage: java tools/VerifyJavaApk.java <apk> [r8-mapping.txt]");
            System.exit(2);
        }
        Path apk = Path.of(args[0]);
        Audit audit = inspect(apk);
        MappingCounts mapping = args.length == 2
                ? inspectMapping(Path.of(args[1]), audit.classNames) : new MappingCounts(0, 0);
        System.out.printf(Locale.ROOT,
                "%s%nDEX files: %d%nKotlin classes: %d%nKotlinx classes: %d%n"
                        + "Kotlin references: %d%nKotlin metadata files: %d%n"
                        + "Kotlin entries in R8 mapping: %d%nMapped Kotlin classes still in DEX: %d%n",
                apk, audit.dexFiles, audit.kotlinClasses, audit.kotlinxClasses,
                audit.kotlinTypes, audit.kotlinResources, mapping.entries(), mapping.retained());
        if (audit.dexFiles == 0) throw new IOException("The APK contains no DEX files.");
        if (audit.kotlinTypes > 0 || audit.kotlinResources > 0 || mapping.entries() > 0) {
            System.err.println("Kotlin is still present in this APK or its R8 mapping.");
            System.exit(1);
        }
    }

    private static Audit inspect(Path apk) throws IOException {
        Audit audit = new Audit();
        try (ZipFile zip = new ZipFile(apk.toFile())) {
            var entries = zip.entries();
            while (entries.hasMoreElements()) {
                ZipEntry entry = entries.nextElement();
                String name = entry.getName();
                if (name.endsWith(".kotlin_module") || name.endsWith(".kotlin_builtins")) {
                    audit.kotlinResources++;
                }
                if (!name.matches("classes[0-9]*\\.dex")) continue;
                try (var input = zip.getInputStream(entry)) {
                    inspectDex(input.readAllBytes(), audit);
                }
            }
        }
        return audit;
    }

    private static void inspectDex(byte[] contents, Audit audit) throws IOException {
        if (contents.length < 112 || contents[0] != 'd' || contents[1] != 'e' || contents[2] != 'x') {
            throw new IOException("Invalid DEX header.");
        }
        audit.dexFiles++;
        ByteBuffer dex = ByteBuffer.wrap(contents).order(ByteOrder.LITTLE_ENDIAN);
        int stringIds = dex.getInt(60);
        int typeCount = dex.getInt(64);
        int typeIds = dex.getInt(68);
        int classCount = dex.getInt(96);
        int classDefs = dex.getInt(100);

        for (int type = 0; type < typeCount; type++) {
            String descriptor = typeName(contents, dex, stringIds, typeIds, type);
            int element = 0;
            while (element < descriptor.length() && descriptor.charAt(element) == '[') element++;
            if (descriptor.startsWith("Lkotlin/", element) || descriptor.startsWith("Lkotlinx/", element)) {
                audit.kotlinTypes++;
            }
        }
        for (int index = 0; index < classCount; index++) {
            int type = dex.getInt(classDefs + index * 32);
            String descriptor = typeName(contents, dex, stringIds, typeIds, type);
            audit.classNames.add(descriptor);
            if (descriptor.startsWith("Lkotlin/")) audit.kotlinClasses++;
            if (descriptor.startsWith("Lkotlinx/")) audit.kotlinxClasses++;
        }
    }

    private static String typeName(byte[] contents, ByteBuffer dex, int strings, int types, int index) {
        int stringIndex = dex.getInt(types + index * 4);
        int start = dex.getInt(strings + stringIndex * 4);
        while ((contents[start++] & 0x80) != 0) {
            // Skip the ULEB128 UTF-16 length at the start of the DEX string.
        }
        int end = start;
        while (contents[end] != 0) end++;
        return new String(contents, start, end - start, StandardCharsets.US_ASCII);
    }

    private static MappingCounts inspectMapping(Path mapping, Set<String> classNames) throws IOException {
        try (var lines = Files.lines(mapping)) {
            var mappings = lines.filter(line -> line.startsWith("kotlin.") || line.startsWith("kotlinx."))
                    .filter(line -> line.endsWith(":") && line.contains(" -> ")).toList();
            long retained = mappings.stream()
                    .map(line -> line.substring(line.indexOf(" -> ") + 4, line.length() - 1))
                    .map(name -> "L" + name.replace('.', '/') + ";")
                    .filter(classNames::contains)
                    .distinct()
                    .count();
            return new MappingCounts(mappings.size(), retained);
        }
    }

    private record MappingCounts(long entries, long retained) {}

    private static final class Audit {
        final Set<String> classNames = new HashSet<>();
        int dexFiles;
        int kotlinClasses;
        int kotlinxClasses;
        int kotlinTypes;
        int kotlinResources;
    }
}
