package juuxel.advent2026;

import juuxel.advent.Loader;
import org.intellij.lang.annotations.Language;
import org.jetbrains.annotations.Contract;
import org.jetbrains.annotations.Nullable;

import java.lang.classfile.ClassFile;
import java.lang.classfile.CodeBuilder;
import java.lang.classfile.Opcode;
import java.lang.constant.ClassDesc;
import java.lang.constant.ConstantDescs;
import java.lang.constant.MethodTypeDesc;
import java.lang.invoke.MethodHandles;
import java.lang.invoke.MethodType;
import java.util.concurrent.atomic.AtomicInteger;
import java.util.regex.Pattern;
import java.util.stream.LongStream;
import java.util.stream.Stream;

public final class Day11 {
    private static final AtomicInteger COUNTER = new AtomicInteger();
    @Language("RegExp")
    private static final String PLUS_REGEX = "^acc = acc \\+ (-?[0-9]+)(?: if acc ([<>]) (-?[0-9]+))?$";
    @Language("RegExp")
    private static final String MINUS_REGEX = "^acc = (-?[0-9]+) - acc(?: if acc ([<>]) (-?[0-9]+))?$";

    static void main() throws Exception {
        part1(Loader.lines(2026, 11));
        part2(Loader.lines(2026, 11));
    }

    public static void part1(Stream<String> lines) throws Exception {
        var insns = lines.map(Day11::parse).toList();

        var bytes = ClassFile.of().build(
            ClassDesc.of("juuxel.advent2026.Day11$Program" + COUNTER.getAndIncrement()),
            builder -> builder
                .withFlags(ClassFile.ACC_PUBLIC | ClassFile.ACC_SUPER | ClassFile.ACC_FINAL)
                .withMethod(
                    "solve",
                    MethodTypeDesc.of(
                        ConstantDescs.CD_long,
                        ConstantDescs.CD_long
                    ),
                    ClassFile.ACC_STATIC | ClassFile.ACC_PUBLIC,
                    m -> m.withCode(code -> {
                        for (Instruction insn : insns) {
                            if (insn.guard() != null) {
                                code.lload(0);
                                code.ldc(insn.guard().value());
                                code.lcmp();
                                code.ifThen(insn.guard().opcode(), insn::toCode);
                            } else {
                                insn.toCode(code);
                            }
                        }

                        code.lload(0);
                        code.lreturn();
                    })
            )
        );

        var lookup = MethodHandles.lookup();
        var targetLookup = lookup.defineHiddenClass(bytes, true);
        var handle = targetLookup.findStatic(targetLookup.lookupClass(), "solve", MethodType.methodType(long.class, long.class));

        try {
            long value = (long) handle.invoke(2026L);
            IO.println(value);
        } catch (Throwable t) {
            throw new Exception(t);
        }
    }

    public static void part2(Stream<String> lines) {
        var insns = lines.map(Day11::parse).toList();

        // lol this oom's
        long part2 = insns.reversed()
            .stream()
            .reduce(
                LongStream.of(2026),
                (inputs, insn) -> inputs.flatMap(insn::backwardsSolve).parallel(),
                LongStream::concat
            )
            .distinct()
            .count();

        IO.println(part2);
    }

    private static Instruction parse(String line) {
        var plusPattern = Pattern.compile(PLUS_REGEX);
        var minusPattern = Pattern.compile(MINUS_REGEX);

        var matcher = plusPattern.matcher(line);

        if (matcher.matches()) {
            long value = Long.parseLong(matcher.group(1));
            var guard = parseGuard(matcher.group(2), matcher.group(3));
            return new Instruction.Add(value, guard);
        } else {
            matcher = minusPattern.matcher(line);
            if (!matcher.matches()) throw new IllegalArgumentException();

            long value = Long.parseLong(matcher.group(1));
            var guard = parseGuard(matcher.group(2), matcher.group(3));
            return new Instruction.InvertAdd(value, guard);
        }
    }

    private static Guard parseGuard(@Nullable String op, @Nullable String value) {
        return switch (op) {
            case "<" -> new Guard.Lt(Long.parseLong(value));
            case ">" -> new Guard.Gt(Long.parseLong(value));
            case null -> null;
            default -> throw new IllegalArgumentException();
        };
    }

    private sealed interface Guard {
        long value();
        Opcode opcode();

        @Contract(pure = true)
        boolean passes(long acc);

        record Lt(long value) implements Guard {
            @Override
            public Opcode opcode() {
                return Opcode.IFLT;
            }

            @Override
            public boolean passes(long acc) {
                return acc < value;
            }
        }

        record Gt(long value) implements Guard {
            @Override
            public Opcode opcode() {
                return Opcode.IFGT;
            }

            @Override
            public boolean passes(long acc) {
                return acc > value;
            }
        }
    }

    private sealed interface Instruction {
        @Contract(pure = true)
        @Nullable Guard guard();

        void toCode(CodeBuilder builder);

        LongStream backwardsSolve(long toAcc);

        record Add(long value, @Nullable Guard guard) implements Instruction {
            @Override
            public void toCode(CodeBuilder builder) {
                builder.ldc(value);
                builder.lload(0);
                builder.ladd();
                builder.lstore(0);
            }

            @Override
            public LongStream backwardsSolve(long toAcc) {
                long acc = toAcc - value;
                if (guard == null) return LongStream.of(acc);

                LongStream out = LongStream.empty();

                if (guard.passes(acc)) out = LongStream.of(acc);
                if (!guard.passes(toAcc)) out = LongStream.concat(out, LongStream.of(toAcc));

                return out;
            }
        }

        record InvertAdd(long value, @Nullable Guard guard) implements Instruction {
            @Override
            public void toCode(CodeBuilder builder) {
                builder.ldc(value);
                builder.lload(0);
                builder.lsub();
                builder.lstore(0);
            }

            @Override
            public LongStream backwardsSolve(long toAcc) {
                long acc = value - toAcc;
                if (guard == null) return LongStream.of(acc);

                LongStream out = LongStream.empty();

                if (guard.passes(acc)) out = LongStream.of(acc);
                if (!guard.passes(toAcc)) out = LongStream.concat(out, LongStream.of(toAcc));

                return out;
            }
        }
    }
}
