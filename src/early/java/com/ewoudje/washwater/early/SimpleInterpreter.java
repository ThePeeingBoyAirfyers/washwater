package com.ewoudje.washwater.early;

import org.objectweb.asm.Type;
import org.objectweb.asm.tree.analysis.BasicInterpreter;
import org.objectweb.asm.tree.analysis.BasicValue;

public class SimpleInterpreter extends BasicInterpreter {

    public SimpleInterpreter() {
        super(/* latest api = */ ASM9);
        if (getClass() != SimpleInterpreter.class) {
            throw new IllegalStateException();
        }
    }

    @Override
    public BasicValue newValue(Type type) {
        if (type == null) {
            return BasicValue.UNINITIALIZED_VALUE;
        }
        return switch (type.getSort()) {
            case Type.VOID -> null;
            case Type.BOOLEAN, Type.CHAR, Type.BYTE, Type.SHORT, Type.INT -> BasicValue.INT_VALUE;
            case Type.FLOAT -> BasicValue.FLOAT_VALUE;
            case Type.LONG -> BasicValue.LONG_VALUE;
            case Type.DOUBLE -> BasicValue.DOUBLE_VALUE;
            case Type.ARRAY, Type.OBJECT -> new BasicValue(type);
            default -> throw new AssertionError();
        };
    }
}
