package com.ewoudje.washwater.early;

import cpw.mods.modlauncher.api.IEnvironment;
import cpw.mods.modlauncher.api.ITransformer;
import cpw.mods.modlauncher.api.ITransformerVotingContext;
import cpw.mods.modlauncher.api.TargetType;
import cpw.mods.modlauncher.api.TransformerVoteResult;
import org.apache.logging.log4j.LogManager;
import org.apache.logging.log4j.Logger;
import org.jetbrains.annotations.NotNull;
import org.objectweb.asm.Opcodes;
import org.objectweb.asm.Type;
import org.objectweb.asm.tree.ClassNode;
import org.objectweb.asm.tree.InsnList;
import org.objectweb.asm.tree.JumpInsnNode;
import org.objectweb.asm.tree.MethodInsnNode;
import org.objectweb.asm.tree.MethodNode;
import org.objectweb.asm.tree.analysis.Analyzer;
import org.objectweb.asm.tree.analysis.AnalyzerException;
import org.objectweb.asm.tree.analysis.BasicValue;
import org.objectweb.asm.tree.analysis.Frame;

import java.io.IOException;
import java.nio.file.Files;
import java.util.ArrayList;
import java.util.Collection;
import java.util.Set;
import java.util.stream.Collectors;

/**
 * Transforms BlockState == with WWBlockState.equals.
 */
public class RCTransformer implements ITransformer<ClassNode> {
    private static final String BLOCKSTATE = "net/minecraft/world/level/block/state/BlockState";
    private static final Logger LOGGER = LogManager.getLogger();
    private final InJarFileDiscoverer<Set<Target<ClassNode>>> fileDiscoverer = new InJarFileDiscoverer<>(
            "ww_eqfix.txt",
            p -> {
                try {
                    return Files.readAllLines(p).stream()
                            .filter(s -> !s.isEmpty() && !s.startsWith("#"))
                            .map(Target::targetClass)
                            .collect(Collectors.toUnmodifiableSet());
                } catch (IOException e) {
                    LOGGER.error("Failed to read lines of file {}", p, e);
                    return Set.of();
                }
            }
    );
    private final Analyzer<BasicValue> analyzer = new Analyzer<>(new SimpleInterpreter());
    private Set<Target<ClassNode>> targets = Set.of();

    public void loadTargets(IEnvironment environment) {
        targets = fileDiscoverer.read(environment).stream().flatMap(Collection::stream).collect(Collectors.toUnmodifiableSet());
        targets.forEach(t -> LOGGER.debug("Found BlockState RC Target: {}", t.className()));
    }

    @Override
    public @NotNull ClassNode transform(ClassNode input, ITransformerVotingContext context) {
        input.methods.forEach(m -> {
            try {
                processMethod(input.name, m);
            } catch (AnalyzerException e) {
                LOGGER.error("Failed to analyze class {}", input.name, e);
            }
        });

        return input;
    }

    public void processMethod(String owner, MethodNode node) throws AnalyzerException {
        var frames = analyzer.analyze(owner, node);
        var toReplace = new ArrayList<>();

        for (int i = 0; i < node.instructions.size(); i++) {
            var inst = node.instructions.get(i);
            if (inst.getOpcode() == Opcodes.IF_ACMPEQ || inst.getOpcode() == Opcodes.IF_ACMPNE) {
                var frame = frames[i];
                if (frame == null) continue;

                if (isBlockStateEQ(frame))
                    toReplace.add(inst);
            }
        }

        toReplace.forEach(i -> replaceInstruction(node.instructions, (JumpInsnNode) i));
        if (!toReplace.isEmpty())
            LOGGER.debug("Fixed {} ==/!= in method {} of class {}", toReplace.size(), node.name, owner);
    }

    private void replaceInstruction(InsnList instructions, JumpInsnNode i) {
        instructions.insertBefore(i, callEquals());
        instructions.insertBefore(i, newJump(i));
        instructions.remove(i);
    }

    private MethodInsnNode callEquals() {
        return new MethodInsnNode(
                Opcodes.INVOKESTATIC,
                "com/ewoudje/washwater/util/WWBlockState",
                "equals",
                "(L" + BLOCKSTATE + ";L" + BLOCKSTATE + ";)Z"
        );
    }

    private JumpInsnNode newJump(JumpInsnNode i) {
        return new JumpInsnNode(
                (i.getOpcode() == Opcodes.IF_ACMPEQ)
                        ? Opcodes.IFNE
                        : Opcodes.IFEQ,
                i.label
        );
    }


    private boolean isBlockStateEQ(Frame<BasicValue> frame) {
        int stackSize = frame.getStackSize();
        return isBlockState(frame.getStack(stackSize - 1).getType())
                || isBlockState(frame.getStack(stackSize - 2).getType());
    }

    private boolean isBlockState(Type type) {
        return type.getInternalName().equals(BLOCKSTATE);
    }

    @Override
    public @NotNull TransformerVoteResult castVote(ITransformerVotingContext context) {
        return TransformerVoteResult.YES;
    }

    @Override
    public @NotNull Set<Target<ClassNode>> targets() {
        return targets;
    }

    @Override
    public @NotNull TargetType<ClassNode> getTargetType() {
        return TargetType.CLASS;
    }
}
