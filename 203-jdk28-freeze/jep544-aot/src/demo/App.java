package demo;

import java.util.*;
import java.util.stream.*;
import java.time.*;
import java.util.regex.*;

public class App {
    record Order(String id, String customer, double amount, LocalDate date, List<String> tags) {}

    public static void main(String[] args) {
        long t0 = System.nanoTime();
        int rounds = args.length > 0 ? Integer.parseInt(args[0]) : 200;
        Random rnd = new Random(42);
        Pattern p = Pattern.compile("([A-Z]{3})-(\\d{4})");
        double total = 0;
        long first = -1;
        for (int r = 0; r < rounds; r++) {
            List<Order> orders = IntStream.range(0, 2_000)
                .mapToObj(i -> new Order("ORD-" + (1000 + rnd.nextInt(9000)),
                        "C" + rnd.nextInt(300), rnd.nextDouble() * 500,
                        LocalDate.of(2026, 1 + rnd.nextInt(12), 1 + rnd.nextInt(28)),
                        List.of("t" + rnd.nextInt(5), "t" + rnd.nextInt(5))))
                .toList();
            Map<String, DoubleSummaryStatistics> byCustomer = orders.stream()
                .filter(o -> p.matcher(o.id()).matches())
                .collect(Collectors.groupingBy(Order::customer, TreeMap::new,
                        Collectors.summarizingDouble(Order::amount)));
            Map<Month, Long> byMonth = orders.stream()
                .collect(Collectors.groupingBy(o -> o.date().getMonth(), () -> new EnumMap<>(Month.class), Collectors.counting()));
            String report = byCustomer.entrySet().stream().limit(5)
                .map(e -> String.format("%s=%.2f", e.getKey(), e.getValue().getSum()))
                .collect(Collectors.joining(","));
            total += byCustomer.values().stream().mapToDouble(DoubleSummaryStatistics::getSum).sum() + byMonth.size() + report.length();
            if (first < 0) first = System.nanoTime() - t0;
        }
        long all = System.nanoTime() - t0;
        System.out.printf("first_round_ms=%.1f all_rounds_ms=%.1f checksum=%.0f%n", first / 1e6, all / 1e6, total);
    }
}
