package com.ewoudje.washwater.early;

import cpw.mods.jarhandling.JarContents;
import cpw.mods.modlauncher.api.IEnvironment;
import cpw.mods.modlauncher.api.LambdaExceptionUtils;
import net.neoforged.fml.loading.FMLPaths;
import net.neoforged.fml.loading.targets.CommonLaunchHandler;
import net.neoforged.jarjar.metadata.ContainedJarMetadata;
import net.neoforged.jarjar.metadata.MetadataIOHandler;
import net.neoforged.jarjar.selection.util.Constants;
import org.apache.logging.log4j.LogManager;
import org.apache.logging.log4j.Logger;

import java.io.IOException;
import java.net.URI;
import java.nio.file.Files;
import java.nio.file.Path;
import java.nio.file.Paths;
import java.util.Collection;
import java.util.Optional;
import java.util.Set;
import java.util.function.Function;
import java.util.stream.Collectors;
import java.util.stream.Stream;

public class InJarFileDiscoverer<T> {
    private static final Logger LOGGER = LogManager.getLogger();
    private final String file;
    private final Function<Path, T> read;

    public InJarFileDiscoverer(String iFile, Function<Path, T> iRead) {
        this.file = iFile;
        this.read = iRead;
    }

    public Set<T> read(IEnvironment environment) {
        return Stream.concat(
                        findInMods(environment),
                        findInClasspath()
                )
                .collect(Collectors.toUnmodifiableSet());
    }

    private Stream<T> findInClasspath() {
        return CommonLaunchHandler.getGroupedModFolders().values().stream()
                .flatMap(p -> findInPaths(p).stream());
    }

    private Stream<T> findInMods(IEnvironment environment) {
        var gameDir = environment.getProperty(IEnvironment.Keys.GAMEDIR.get()).orElseThrow();
        final Path modsDir = gameDir.resolve(FMLPaths.MODSDIR.relative()).toAbsolutePath().normalize();
        if (!Files.exists(modsDir)) {
            return Stream.empty();
        }

        try (var walk = Files.walk(modsDir, 1)) {
            // Collect to list first, and then parallel stream it.
            // Before JDK 19, Files.walk streams are not parallelized efficiently for small numbers of elements.
            // See https://bugs.openjdk.org/browse/JDK-8280915.
            return walk.toList().parallelStream()
                    .flatMap(p -> findJarFile(p));

        } catch (IOException | IllegalStateException ioe) {
            LOGGER.error("Error during early discovery", ioe);
        }

        return Stream.empty();
    }

    private Stream<T> findJarFile(Path path) {
        if (!Files.isRegularFile(path)) return Stream.empty();
        if (!path.toString().endsWith(".jar")) return Stream.empty();
        if (LambdaExceptionUtils.uncheck(() -> Files.size(path)) == 0) return Stream.empty();

        return findInPaths(Set.of(path)).stream();
    }

    private Set<T> findInPaths(Collection<Path> paths) {
        LOGGER.debug("Looking into {}", paths);
        try (var contents = JarContents.of(paths)) {
            var inJar = contents.findFile(file).stream().map(Paths::get).map(this.read);
            var jjMeta = contents.findFile(Constants.CONTAINED_JARS_METADATA_PATH);
            return jjMeta.map(uri -> Stream.concat(inJar, jarJar(contents, uri)))
                    .orElse(inJar)
                    .collect(Collectors.toUnmodifiableSet()); // We collect to prevent from lazly doing the work
        } catch (IOException e) {
            LOGGER.error("Could not close JarContents {}", paths, e);
            return Set.of();
        }
    }

    private Stream<T> jarJar(JarContents contents, URI jjMeta) {
        try {
            var metadata = MetadataIOHandler.fromStream(Files.newInputStream(Paths.get(jjMeta)));
            if (metadata.isEmpty()) {
                LOGGER.error("Could not parse JarJar metadata {}", jjMeta);
                return Stream.empty();
            }

            return metadata.get().jars().stream()
                    .map(ContainedJarMetadata::path)
                    .map(contents::findFile)
                    .flatMap(Optional::stream)
                    .map(Paths::get)
                    .flatMap(p -> findInPaths(Set.of(p)).stream());
        } catch (IOException e) {
            LOGGER.error("Could not read JarJar metadata {}", jjMeta, e);
            return Stream.empty();
        }
    }
}
