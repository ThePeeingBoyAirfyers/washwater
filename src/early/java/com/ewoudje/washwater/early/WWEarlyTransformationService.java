package com.ewoudje.washwater.early;

import cpw.mods.modlauncher.api.IEnvironment;
import cpw.mods.modlauncher.api.ITransformationService;
import cpw.mods.modlauncher.api.ITransformer;
import cpw.mods.modlauncher.api.IncompatibleEnvironmentException;
import org.jetbrains.annotations.NotNull;

import java.util.List;
import java.util.Set;

public class WWEarlyTransformationService implements ITransformationService {
    private final RCTransformer rcTransformer = new RCTransformer();
    private final List<ITransformer<?>> transformers = List.of(rcTransformer);


    @Override
    public @NotNull String name() {
        return "WWTransformations";
    }

    @Override
    public void initialize(IEnvironment environment) {
        rcTransformer.loadTargets(environment);
    }

    @Override
    public void onLoad(IEnvironment env, Set<String> otherServices) throws IncompatibleEnvironmentException {

    }

    @Override
    public @NotNull List<? extends cpw.mods.modlauncher.api.ITransformer<?>> transformers() {
        return transformers;
    }
}
