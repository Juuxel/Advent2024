package juuxel.advent.gui;

import juuxel.advent.Loader;
import org.apache.commons.io.output.TeeOutputStream;
import org.apache.commons.io.output.WriterOutputStream;

import javax.swing.*;
import java.awt.BorderLayout;
import java.awt.GridLayout;
import java.io.IOException;
import java.io.InputStream;
import java.io.OutputStream;
import java.io.PrintStream;
import java.io.Writer;
import java.nio.charset.StandardCharsets;
import java.nio.file.Files;
import java.nio.file.Path;
import java.text.DecimalFormat;
import java.text.NumberFormat;
import java.time.LocalDate;
import java.time.Month;
import java.util.ArrayList;
import java.util.Arrays;
import java.util.Comparator;
import java.util.List;
import java.util.concurrent.Executor;
import java.util.concurrent.Executors;
import java.util.function.Supplier;
import java.util.regex.Pattern;
import java.util.stream.Stream;

public final class AdventGui {
    private static final Executor EXECUTOR = Executors.newSingleThreadExecutor(r -> new Thread(r, "Advent"));
    private static final NumberFormat TIME_FORMAT = new DecimalFormat("#######.###");
    private static final int CURRENT_YEAR;
    private static final int CURRENT_DAY;
    private static final String FSHARP_DIR_PROPERTY = "advent.fsharpDir";
    private static final String DISABLE_FSHARP = "advent.disableFsharp";

    static {
        LocalDate today = LocalDate.now();
        int currentDayUnclamped = today.getMonth() == Month.DECEMBER ? today.getDayOfMonth() : 1;
        CURRENT_YEAR = today.getYear();
        CURRENT_DAY = Math.min(currentDayUnclamped, 25);
    }

    private static List<Year> getYears() {
        return List.of(
            Advent2026Solutions.YEAR,
            Advent2025Solutions.YEAR,
            Advent2024Solutions.YEAR
        );
    }

    public static void main(String[] args) {
        SwingUtilities.invokeLater(() -> {
            try {
                UIManager.setLookAndFeel(UIManager.getSystemLookAndFeelClassName());
            } catch (Exception e) {
                e.printStackTrace();
            }

            JPanel panel = new JPanel(new BorderLayout());

            List<Year> years = getYears();
            JTabbedPane tabs = new JTabbedPane();
            List<JList<Solution>> solutionLists = new ArrayList<>();

            for (var year : years) {
                List<Solution> solutionEntries = new ArrayList<>(year.solutions);

                if (!Boolean.getBoolean(DISABLE_FSHARP)) {
                    try {
                        solutionEntries.addAll(year.findFsharpSolutions());
                        solutionEntries.sort(Comparator.comparingInt(Solution::day));
                    } catch (IOException e) {
                        e.printStackTrace();
                    }
                }

                JList<Solution> solutions = new JList<>(solutionEntries.toArray(new Solution[0]));
                solutionLists.add(solutions);
                solutions.setSelectedIndex(0);

                if (year.number == CURRENT_YEAR) {
                    for (Solution solution : year.solutions) {
                        if (solution.day() == CURRENT_DAY) {
                            solutions.setSelectedValue(solution, true);
                            break;
                        }
                    }
                }

                tabs.add(String.valueOf(year.number), new JScrollPane(solutions));
            }

            JButton run = new JButton("Run");
            JButton load = new JButton("Load input");
            JButton loadToday = new JButton("Today's input");
            JTextArea input = new JTextArea();
            JTextArea output = new JTextArea();
            JPanel inputArea = new JPanel(new BorderLayout());
            JPanel inputButtons = new JPanel(new GridLayout(1, 0));
            JScrollPane inputScroll = new JScrollPane(input);
            JScrollPane outputScroll = new JScrollPane(output);
            JSplitPane sideSplit = new JSplitPane(JSplitPane.VERTICAL_SPLIT, tabs, inputArea);
            JSplitPane mainSplit = new JSplitPane(JSplitPane.HORIZONTAL_SPLIT, sideSplit, outputScroll);
            JFrame frame = new JFrame("Advent of Code");

            @FunctionalInterface
            interface DataConsumer {
                void accept(int year, int day);
            }

            DataConsumer setData = (year, day) -> {
                try {
                    InputStream in = Loader.stream(year, day);

                    if (in == null) {
                        JOptionPane.showMessageDialog(load, "It's not " + day + " December yet!", "Could not find data", JOptionPane.ERROR_MESSAGE);
                        return;
                    }

                    try (in) {
                        input.setText(new String(in.readAllBytes(), StandardCharsets.UTF_8));
                    }
                } catch (IOException ex) {
                    ex.printStackTrace();
                }
            };

            output.setEditable(false);
            sideSplit.setDividerLocation(0.5);

            inputButtons.add(load);
            inputButtons.add(loadToday);
            inputArea.add(inputScroll, BorderLayout.CENTER);
            inputArea.add(inputButtons, BorderLayout.SOUTH);
            inputArea.setBorder(BorderFactory.createTitledBorder("Input"));
            outputScroll.setBorder(BorderFactory.createTitledBorder("Output"));

            run.addActionListener(e -> {
                var solution = solutionLists.get(tabs.getSelectedIndex()).getSelectedValue();
                EXECUTOR.execute(timed(input.getText(), solution));
            });

            load.addActionListener(e -> {
                JDialog dialog = new JDialog(frame, "Choose a day", true);
                JPanel dialogPanel = new JPanel(new BorderLayout());
                JLabel currentDayLabel = new JLabel(CURRENT_DAY + " December");
                JSlider slider = new JSlider(1, 25, CURRENT_DAY);
                JButton done = new JButton("Done");
                boolean[] accepted = {false};

                currentDayLabel.setHorizontalAlignment(SwingConstants.CENTER);
                slider.setMajorTickSpacing(7);
                slider.setMinorTickSpacing(1);
                slider.setPaintLabels(true);
                slider.setPaintTicks(true);
                slider.addChangeListener(f -> currentDayLabel.setText(slider.getValue() + " December"));

                dialogPanel.add(currentDayLabel, BorderLayout.NORTH);
                dialogPanel.add(slider, BorderLayout.CENTER);
                dialogPanel.add(done, BorderLayout.SOUTH);

                done.addActionListener(f -> {
                    accepted[0] = true;
                    dialog.dispose();
                });

                dialog.setContentPane(dialogPanel);
                dialog.setDefaultCloseOperation(WindowConstants.DISPOSE_ON_CLOSE);
                dialog.setSize(200, 130);
                dialog.setVisible(true);

                if (!accepted[0]) return;
                int day = slider.getValue();
                setData.accept(CURRENT_YEAR, day); // add year option
            });

            loadToday.addActionListener(e -> {
                Year year = years.get(tabs.getSelectedIndex());
                Solution solution = solutionLists.get(tabs.getSelectedIndex()).getSelectedValue();
                setData.accept(year.number, solution.day());
            });

            Writer outputWriter = new TextAreaWriter(output);
            System.setOut(new PrintStream(attachWriter(System.out, outputWriter)));
            System.setErr(new PrintStream(attachWriter(System.err, outputWriter)));

            panel.add(mainSplit, BorderLayout.CENTER);
            panel.add(run, BorderLayout.SOUTH);

            frame.setSize(640, 480);
            frame.setContentPane(panel);
            frame.setDefaultCloseOperation(WindowConstants.EXIT_ON_CLOSE);
            frame.setVisible(true);
        });
    }

    private static OutputStream attachWriter(OutputStream out, Writer writer) {
        return new TeeOutputStream(out, WriterOutputStream.builder().setWriter(writer).getUnchecked());
    }

    private static Runnable timed(String input, Solution solution) {
        return () -> {
            try {
                long start = System.nanoTime();

                solution.task().run(input);

                long end = System.nanoTime();
                long duration = end - start;
                double durationMs = (double) duration / 1_000_000.0;
                String durationMessage = ">>> Completed '" + solution.name() + "' in " + duration + " ns = " + TIME_FORMAT.format(durationMs) + " ms";

                if (durationMs >= 1000) {
                    double durationS = durationMs / 1000.0;
                    durationMessage += " = " + TIME_FORMAT.format(durationS) + " s";
                }

                System.out.println(durationMessage);
                System.out.println();
            } catch (Exception e) {
                System.err.println(">>> '" + solution.name() + "' errored!");
                e.printStackTrace();
                System.err.println();
            } finally {
                System.out.flush();
                System.err.flush();
            }
        };
    }

    public record Year(int number, String fsharpPrefix, List<Solution> solutions) {
        public Year(int number, String fsharpPrefix, Solution... solutions) {
            this(number, fsharpPrefix, List.of(solutions));
        }

        public List<Solution> findFsharpSolutions() throws IOException {
            Path fsharpDir = Path.of(System.getProperty(FSHARP_DIR_PROPERTY, "fsharp"));
            Path yearDir = fsharpPrefix == null ? fsharpDir : fsharpDir.resolve(fsharpPrefix);

            if (Files.exists(yearDir)) {
                var dirPattern = Pattern.compile("^Day([0-9]+)$");
                List<Solution> fsSolutions = new ArrayList<>();

                try (var files = Files.list(yearDir)) {
                    files.forEach(file -> {
                        if (!Files.isDirectory(file)) return;

                        var matcher = dirPattern.matcher(file.getFileName().toString());
                        if (!matcher.matches()) return;

                        int year = Integer.parseInt(matcher.group(1));
                        var name = "Day %d (F#)".formatted(year);
                        fsSolutions.add(Solution.ofFsharp(name, year, file));
                    });
                }

                return fsSolutions;
            }

            return List.of();
        }
    }

    public record Solution(String name, int day, ThrowingMain task) {
        @Override
        public String toString() {
            return name;
        }

        static Solution ofFsharp(String name, int day, Path programDir) {
            return new Solution(
                name,
                day,
                ofExternal(() -> new ProcessBuilder("dotnet", "run").directory(programDir.toFile()))
            );
        }
    }

    @FunctionalInterface
    public interface ThrowingMain {
        void run(String data) throws Exception;
    }

    @FunctionalInterface
    public interface ThrowingMainWithLineStream {
        void run(Stream<String> lines) throws Exception;
    }

    @FunctionalInterface
    public interface ThrowingMainWithArgs {
        void run(String[] args) throws Exception;
    }

    @FunctionalInterface
    public interface ThrowingMainWithLineList {
        void run(List<String> args) throws Exception;
    }

    public static ThrowingMain linesToArgs(ThrowingMainWithArgs main) {
        return data -> main.run(data.lines().toArray(String[]::new));
    }

    public static ThrowingMain lines(ThrowingMainWithLineStream main) {
        return data -> main.run(data.lines());
    }

    public static ThrowingMain linesToList(ThrowingMainWithLineList main) {
        return data -> main.run(data.lines().toList());
    }

    public static ThrowingMain ofExternal(Supplier<ProcessBuilder> processFactory) {
        return _ -> {
            var builder = processFactory.get();
            var dir = builder.directory();
            var proc = builder.start();

            System.out.printf("Running external solution in %s%n", dir);
            Thread.ofVirtual().start(() -> {
                try {
                    proc.getInputStream().transferTo(System.out);
                } catch (IOException _) {
                }
            });
            Thread.ofVirtual().start(() -> {
                try {
                    proc.getErrorStream().transferTo(System.err);
                } catch (IOException _) {
                }
            });
            proc.waitFor();
        };
    }

    private static final class TextAreaWriter extends Writer {
        private final JTextArea area;

        TextAreaWriter(JTextArea area) {
            this.area = area;
        }

        @Override
        public void write(char[] cbuf, int off, int len) {
            if (SwingUtilities.isEventDispatchThread()) {
                synchronized (area) {
                    area.append(new String(Arrays.copyOfRange(cbuf, off, off + len)));
                }
            } else {
                char[] clone = cbuf.clone();
                SwingUtilities.invokeLater(() -> write(clone, off, len));
            }
        }

        @Override
        public void flush() {
        }

        @Override
        public void close() {
        }
    }
}
